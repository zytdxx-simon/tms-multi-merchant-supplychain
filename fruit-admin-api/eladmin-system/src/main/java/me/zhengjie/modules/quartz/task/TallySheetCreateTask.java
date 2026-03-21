/*
 *  Copyright 2019-2020 Zheng Jie
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package me.zhengjie.modules.quartz.task;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.db.dao.*;
import me.zhengjie.db.entity.*;
import me.zhengjie.enums.OrderInfoStatusEnum;
import me.zhengjie.enums.TallySheetStatusEnum;
import me.zhengjie.modules.order.service.OrderInfoService;
import me.zhengjie.utils.FreightUtil;
import me.zhengjie.utils.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 每天00:00 理货单生成
 * @author Zheng Jie
 * @date 2019-01-08
 */
@Slf4j
@Component
public class TallySheetCreateTask {

    @Value("${spring.profiles.active}")
    private String active;

    @Value("${no-work-time.start-time default 14:00:00}")
    private String noWorkStartTime;

    @Value("${no-work-time.end-time}")
    private String noWorkEndTime;

    @Resource
    private OrderInfoDao orderInfoDao;

    @Resource
    private OrderGoodsDao orderGoodsDao;

    @Resource
    private TallySheetDao tallySheetDao;

    @Resource
    private TallySheetGoodsDao tallySheetGoodsDao;

    @Resource
    private StoreInfoDao storeInfoDao;

    @Resource
    private OrderInfoService orderInfoService;

    @Resource
    private FreightUtil freightUtil;

    @Transactional(rollbackFor = Exception.class)
    public void run() {
        closeToPayFreight();
        log.info("run into 生成理货单"+DateUtil.today());

        //修改为：读取昨天14:00:00到今天14:00:00的理货单
        List<OrderInfoEntity> orderInfoEntityList = orderInfoDao.lambdaQuery()
                .gt(OrderInfoEntity::getCreateTime, DateUtil.formatDate(DateUtil.yesterday()) + " 14:00:00")
                .lt(OrderInfoEntity::getCreateTime, DateUtil.today() + " 14:00:00")
                .eq(OrderInfoEntity::getStatus, OrderInfoStatusEnum.HAD_TO_PAY_FREIGHT.getValue())
                .last("for update")
                .list();
        //log.info("理货单：orderInfoEntityList="+orderInfoEntityList);
        //根据门店进行分组--这个门店是指的用户的每个门店还是一个租户（即一个给这个软件付钱的那个总客户）的门店？--
        //好像是一个用户的门店，针对一个用户的
        Map<String, List<OrderInfoEntity>> collect = orderInfoEntityList.parallelStream()
                .collect(Collectors.groupingBy(OrderInfoEntity::getStoreInfoCode));
        //log.info("理货单：collect="+collect);
        for (List<OrderInfoEntity> orderInfoEntityListGroupByStoreInfoCode : collect.values()) {
            //真实付钱的订单
            AtomicReference<OrderInfoEntity> truePayOrder = new AtomicReference<>(new OrderInfoEntity());

            //生成理货单编码
            String tallySheetCode = StringUtils.generateDataUniqueCode();
            //每一个门店生成一个理货单
            TallySheetEntity tallySheetEntity = new TallySheetEntity();
            tallySheetEntity.setTallySheetCode(tallySheetCode)
                    .setForecastTotalAmount(BigDecimal.ZERO)
                    .setForecastDiscountAmount(BigDecimal.ZERO)
                    .setForecastRealPayAmount(BigDecimal.ZERO);

            //查询门店信息
            StoreInfoEntity storeInfoEntity = storeInfoDao.lambdaQuery()
                    .eq(StoreInfoEntity::getStoreInfoCode, orderInfoEntityListGroupByStoreInfoCode.get(0).getStoreInfoCode())
                    .one();
            String deliveryAddress = storeInfoEntity.getProvince() + storeInfoEntity.getCity()
                    + storeInfoEntity.getRegion() + storeInfoEntity.getAddress();
            tallySheetEntity.setMerchantInfoCode(storeInfoEntity.getMerchantInfoCode())
                    .setStoreInfoCode(storeInfoEntity.getStoreInfoCode())
                    .setStoreName(storeInfoEntity.getStoreName())
                    .setStoreContactName(storeInfoEntity.getContactName())
                    .setStoreContactPhone(storeInfoEntity.getContactPhone())
                    .setCityCode(storeInfoEntity.getCityCode())
                    .setDeliveryAddress(deliveryAddress)
                    .setDeliveryAddressLon(storeInfoEntity.getLon())
                    .setDeliveryAddressLat(storeInfoEntity.getLat())
                    .setPayType("wechat")
                    .setDeliverMemo(storeInfoEntity.getDeliverMemo())
                    .setStatus(TallySheetStatusEnum.TO_REVIEW.getValue());
            //同家门店订单循环
            List<TallySheetGoodsEntity> tallySheetGoodsEntityList = new ArrayList<>();
            orderInfoEntityListGroupByStoreInfoCode.forEach(orderInfoEntity -> {
                //如果有真实付款，并且没有退款，那就说明是真实付款订单
                if(orderInfoEntity.getFreightAmount().compareTo(BigDecimal.ZERO) > 0
                        && orderInfoEntity.getRefundFreightAmount().compareTo(BigDecimal.ZERO) == 0) {
                    truePayOrder.set(orderInfoEntity);
                }

                //将订单置为截单
                orderInfoEntity.setTallySheetCode(tallySheetCode)
                        .setCutOffTime(new Date())
                        .setStatus(OrderInfoStatusEnum.HAD_CUT_SHEET.getValue())
                        .setUpdateTime(new Date());

                //查出订单商品
                List<OrderGoodsEntity> orderGoodsEntityList = orderGoodsDao.lambdaQuery()
                        .eq(OrderGoodsEntity::getOrderNo, orderInfoEntity.getOrderNo())
                        .last("for update")
                        .list();
                //把订单商品拷贝到理货单商品里
                orderGoodsEntityList.forEach(orderGoodsEntity -> {
                    Map<String, String> relatedOrderNo = new HashMap<>(1);
                    orderGoodsEntity.setTallySheetCode(tallySheetCode);

                    TallySheetGoodsEntity tallySheetGoodsEntity = findTallySheetGoodsEntity(tallySheetGoodsEntityList, orderGoodsEntity);
                    //如果不为空，累加 商品数量 预估总金额 预估优惠总金额 预估实付总金额
                    if (ObjectUtil.isNotNull(tallySheetGoodsEntity)) {
                        //找到当前这个理货单商品的索引位
                        int i = tallySheetGoodsEntityList.indexOf(tallySheetGoodsEntity);
                        tallySheetGoodsEntity.setGoodsNum(tallySheetGoodsEntity.getGoodsNum() + orderGoodsEntity.getGoodsNum())
                                .setForecastTotalAmount(tallySheetGoodsEntity.getForecastTotalAmount().add(orderGoodsEntity.getForecastTotalAmount()))
                                .setForecastDiscountAmount(tallySheetGoodsEntity.getForecastDiscountAmount().add(orderGoodsEntity.getForecastDiscountAmount()))
                                .setForecastRealPayAmount(tallySheetGoodsEntity.getForecastRealPayAmount().add(orderGoodsEntity.getForecastRealPayAmount()))
                                .setUpdateTime(new Date());
                        JSONArray objects = JSONUtil.parseArray(tallySheetGoodsEntity.getRelatedOrderNo());
                        relatedOrderNo.put("orderNo", orderInfoEntity.getOrderNo());
                        relatedOrderNo.put("remark", orderInfoEntity.getRemark());
                        objects.add(relatedOrderNo);
                        tallySheetGoodsEntity.setRelatedOrderNo(JSONUtil.toJsonStr(objects));
                        tallySheetGoodsEntityList.set(i, tallySheetGoodsEntity);
                    } else {
                        TallySheetGoodsEntity copyGoods = BeanUtil.copyProperties(orderGoodsEntity, TallySheetGoodsEntity.class);
                        List<Map<String, String>> relatedOrderNoMap = new ArrayList<>();
                        relatedOrderNo.put("orderNo", orderInfoEntity.getOrderNo());
                        relatedOrderNo.put("remark", orderInfoEntity.getRemark());
                        relatedOrderNoMap.add(relatedOrderNo);
                        copyGoods.setRelatedOrderNo(JSONUtil.toJsonStr(relatedOrderNoMap))
                                .setCreateTime(new Date())
                                .setTallSheetCode(tallySheetCode);
                        tallySheetGoodsEntityList.add(copyGoods);
                    }
                    //理货单累加 预估总金额 预估优惠总金额 预估实收总金额
                    tallySheetEntity.setForecastTotalAmount(tallySheetEntity.getForecastTotalAmount().add(orderGoodsEntity.getForecastTotalAmount()))
                            .setForecastDiscountAmount(tallySheetEntity.getForecastDiscountAmount().add(orderGoodsEntity.getForecastDiscountAmount()))
                            .setForecastRealPayAmount(tallySheetEntity.getForecastRealPayAmount().add(orderGoodsEntity.getForecastRealPayAmount()));
                });
                //批量更新订单商品
                orderGoodsDao.updateBatchById(orderGoodsEntityList);
            });
            //批量更新订单
            orderInfoDao.updateBatchById(orderInfoEntityList);

            //批量保存理货单商品
            tallySheetGoodsDao.saveBatch(tallySheetGoodsEntityList);

            //新增理货单
            //根据 需收总订单金额 计算运费
            BigDecimal freight = freightUtil.calculateFreight(tallySheetEntity.getForecastRealPayAmount());
            tallySheetEntity.setNeedFreightAmount(freight).setRefundFreightAmount(BigDecimal.ZERO);
            if (StrUtil.isNotEmpty(truePayOrder.get().getOrderNo())) {
                tallySheetEntity.setActualFreightAmount(truePayOrder.get().getFreightAmount())
                        .setPaidFreightOrderNo(truePayOrder.get().getOrderNo());
            } else {
                tallySheetEntity.setActualFreightAmount(BigDecimal.ZERO);
            }
            tallySheetDao.save(tallySheetEntity);
            //log.info("理货单："+tallySheetEntity);
        }
        log.info("理货单end："+DateUtil.today());
    }

    private TallySheetGoodsEntity findTallySheetGoodsEntity(List<TallySheetGoodsEntity> tallySheetGoodsEntityList, OrderGoodsEntity orderGoodsEntity) {
        Optional<TallySheetGoodsEntity> first = tallySheetGoodsEntityList.stream()
                .filter(tallySheetGoodsEntity -> tallySheetGoodsEntity.getGoodsInfoCode().equals(orderGoodsEntity.getGoodsInfoCode()))
                .findFirst();

        return first.orElse(null);
    }

    /**
     * 关闭今天未付款的订单
     * 释放库存和销量扣减
     */
    @Transactional(rollbackFor = Exception.class)
    void closeToPayFreight() {
        List<OrderInfoEntity> orderList = orderInfoDao.lambdaQuery()
                .gt(OrderInfoEntity::getCreateTime, DateUtil.today())
                .eq(OrderInfoEntity::getStatus, OrderInfoStatusEnum.TO_PAY_FREIGHT.getValue())
                .last("for update")
                .list();
        if (orderList.size() > 0) {
            orderList.forEach(order -> {
                order.setStatus(OrderInfoStatusEnum.CANCEL.getValue()).setUpdateTime(new Date());
                orderInfoDao.updateById(order);
                //释放库存和销量扣减
                orderInfoService.goodsStockFreeAndSaleSub(order.getOrderNo());
            });
        }
    }
}
