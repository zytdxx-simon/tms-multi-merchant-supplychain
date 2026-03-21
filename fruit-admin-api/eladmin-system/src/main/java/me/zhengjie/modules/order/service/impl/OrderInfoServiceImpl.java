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
package me.zhengjie.modules.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import me.zhengjie.db.dao.*;
import me.zhengjie.db.dto.OrderGoodsDto;
import me.zhengjie.db.dto.OrderInfoQueryDto;
import me.zhengjie.db.dto.OrderInfoWithGoodsInfoDto;
import me.zhengjie.db.entity.*;
import me.zhengjie.enums.GoodsTypeEnum;
import me.zhengjie.enums.OrderInfoStatusEnum;
import me.zhengjie.enums.StatusEnum;
import me.zhengjie.enums.TallySheetStatusEnum;
import me.zhengjie.exception.BadRequestException;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.order.domain.OrderInfo;
import me.zhengjie.modules.order.repository.OrderInfoRepository;
import me.zhengjie.modules.order.request.AccordRefundRequest;
import me.zhengjie.modules.order.request.CorrectTallySheetRequest;
import me.zhengjie.modules.order.service.OrderInfoService;
import me.zhengjie.modules.order.service.TallySheetService;
import me.zhengjie.modules.order.service.dto.OrderInfoDto;
import me.zhengjie.modules.order.service.dto.OrderInfoQueryCriteria;
import me.zhengjie.modules.order.service.mapstruct.OrderInfoMapper;
import me.zhengjie.platform.PayFactory;
import me.zhengjie.platform.constant.PayConstant;
import me.zhengjie.platform.request.RefundRequest;
import me.zhengjie.platform.response.PayResponse;
import me.zhengjie.utils.FileUtil;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.StringUtils;
import me.zhengjie.utils.ValidationUtil;
import me.zhengjie.utils.enums.PayTypeEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author surjur
* @date 2021-12-09
**/
@Service
@RequiredArgsConstructor
public class OrderInfoServiceImpl implements OrderInfoService {

    private final OrderInfoRepository orderInfoRepository;
    private final OrderInfoMapper orderInfoMapper;


    @Value("${spring.profiles.active}")
    private String env;


    /**
     * 退款回调地址
     */
    @Value("${wx.pay.refund-notify-url}")
    private String refundNotifyUrl;


    @Resource
    private OrderInfoDao orderInfoDao;

    @Resource
    private OrderGoodsDao orderGoodsDao;

    @Resource
    private PayFactory payFactory;

    @Resource
    private OrderAfterSaleDao orderAfterSaleDao;

    @Resource
    private StoreInfoDao storeInfoDao;

    @Resource
    private ActivityGoodsInfoDao activityGoodsInfoDao;

    @Resource
    private AreaGoodsInfoDao areaGoodsInfoDao;

    @Resource
    private me.zhengjie.db.mapper.OrderInfoMapper orderInfoMapperCommon;

    @Resource
    private TallySheetDao tallySheetDao;

    @Resource
    private TallySheetService tallySheetService;

    @Resource
    private GoodsInfoDao goodsInfoDao;

    @Override
    public Map<String,Object> queryAll(OrderInfoQueryCriteria criteria, Pageable pageable){
        //先查询出订单
        if (ObjectUtil.isNotNull(criteria.getCreateTime()) &&  criteria.getCreateTime().size() > 0) {
            criteria.setCreateTimeStart(criteria.getCreateTime().get(0)).setCreateTimeEnd(criteria.getCreateTime().get(1));
        }
        Page<OrderInfoWithGoodsInfoDto> list = orderInfoMapperCommon.list(
                new Page<>(Convert.toLong(pageable.getPageNumber() + 1), Convert.toLong(pageable.getPageSize())),
                BeanUtil.toBean(criteria, OrderInfoQueryDto.class)
        );
        //再循环查询订单商品详情
        List<OrderInfoWithGoodsInfoDto> orderInfoWithGoodsInfoDtoList = new ArrayList<>();
        list.getRecords().forEach(order -> {
            List<OrderGoodsDto> orderGoodsDtoList = new ArrayList<>();
            List<OrderGoodsEntity> orderGoodsEntityList = orderGoodsDao.lambdaQuery()
                    .eq(OrderGoodsEntity::getOrderNo, order.getOrderNo())
                    .list();
            orderGoodsEntityList.forEach(orderGoodsEntity -> {
                orderGoodsDtoList.add(BeanUtil.toBean(orderGoodsEntity, OrderGoodsDto.class));
            });
            OrderInfoWithGoodsInfoDto orderInfoWithGoodsInfoDto = BeanUtil.toBean(order, OrderInfoWithGoodsInfoDto.class);
            orderInfoWithGoodsInfoDto.setGoodsInfoList(orderGoodsDtoList);
            orderInfoWithGoodsInfoDtoList.add(orderInfoWithGoodsInfoDto);
        });

        return PageUtil.toPage(orderInfoWithGoodsInfoDtoList, orderInfoMapperCommon.countOrder(BeanUtil.toBean(criteria, OrderInfoQueryDto.class)));
    }

    @Override
    public List<OrderInfoWithGoodsInfoDto> queryAll(OrderInfoQueryCriteria criteria){
        //先查询出订单
        if (ObjectUtil.isNotNull(criteria.getCreateTime()) &&  criteria.getCreateTime().size() > 0) {
            criteria.setCreateTimeStart(criteria.getCreateTime().get(0)).setCreateTimeEnd(criteria.getCreateTime().get(1));
        }
        Page<OrderInfoWithGoodsInfoDto> list = orderInfoMapperCommon.list(
                new Page<>(1L, 1000000L),
                BeanUtil.toBean(criteria, OrderInfoQueryDto.class)
        );

        return list.getRecords();
    }

    @Override
    public OrderInfoWithGoodsInfoDto findById(Integer orderInfoId) {
        //查询订单信息
        OrderInfoWithGoodsInfoDto detail = orderInfoMapperCommon.detail(orderInfoId);
        //查询商品详情
        List<OrderGoodsDto> orderGoodsDtoList = new ArrayList<>();
        List<OrderGoodsEntity> orderGoodsEntityList = orderGoodsDao.lambdaQuery()
                .eq(OrderGoodsEntity::getOrderNo, detail.getOrderNo())
                .list();
        orderGoodsEntityList.forEach(orderGoodsEntity -> {
            orderGoodsDtoList.add(BeanUtil.toBean(orderGoodsEntity, OrderGoodsDto.class));
        });
        detail.setGoodsInfoList(orderGoodsDtoList);
        //查询理货单
        if (StrUtil.isNotEmpty(detail.getTallySheetCode())) {
            TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                    .eq(TallySheetEntity::getTallySheetCode, detail.getTallySheetCode())
                    .one();
            detail.setDeliveryName(tallySheetEntity.getDeliveryName());
            detail.setDeliveryPhone(tallySheetEntity.getDeliveryPhone());
            detail.setAllocateDriverTime(tallySheetEntity.getAllocateDriverTime());
        }

        return detail;
    }

    @Override
    public OrderInfoWithGoodsInfoDto findByCode(String orderInfoCode) {
        //查询订单信息
        OrderInfoWithGoodsInfoDto detail = orderInfoMapperCommon.detailByCode(orderInfoCode);
        //查询商品详情
        List<OrderGoodsDto> orderGoodsDtoList = new ArrayList<>();
        List<OrderGoodsEntity> orderGoodsEntityList = orderGoodsDao.lambdaQuery()
                .eq(OrderGoodsEntity::getOrderNo, detail.getOrderNo())
                .list();
        orderGoodsEntityList.forEach(orderGoodsEntity -> {
            orderGoodsDtoList.add(BeanUtil.toBean(orderGoodsEntity, OrderGoodsDto.class));
        });
        detail.setGoodsInfoList(orderGoodsDtoList);
        //查询理货单
        if (StrUtil.isNotEmpty(detail.getTallySheetCode())) {
            TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                    .eq(TallySheetEntity::getTallySheetCode, detail.getTallySheetCode())
                    .one();
            detail.setDeliveryName(tallySheetEntity.getDeliveryName());
            detail.setDeliveryPhone(tallySheetEntity.getDeliveryPhone());
            detail.setAllocateDriverTime(tallySheetEntity.getAllocateDriverTime());
        }

        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfoDto create(OrderInfo resources) {
        if(orderInfoRepository.findByOrderNo(resources.getOrderNo()) != null){
            throw new EntityExistException(OrderInfo.class,"order_no",resources.getOrderNo());
        }
        return orderInfoMapper.toDto(orderInfoRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(OrderInfo resources) {
        OrderInfo orderInfo = orderInfoRepository.findById(resources.getOrderInfoId()).orElseGet(OrderInfo::new);
        ValidationUtil.isNull( orderInfo.getOrderInfoId(),"OrderInfo","id",resources.getOrderInfoId());
        OrderInfo orderInfo1 = null;
        orderInfo1 = orderInfoRepository.findByOrderNo(resources.getOrderNo());
        if(orderInfo1 != null && !orderInfo1.getOrderInfoId().equals(orderInfo.getOrderInfoId())){
            throw new EntityExistException(OrderInfo.class,"order_no",resources.getOrderNo());
        }
        orderInfo.copy(resources);
        orderInfoRepository.save(orderInfo);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer orderInfoId : ids) {
            orderInfoRepository.deleteById(orderInfoId);
        }
    }

    @Override
    public void download(List<OrderInfoWithGoodsInfoDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OrderInfoWithGoodsInfoDto orderInfo : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("订单编号", orderInfo.getOrderNo());
            map.put("下单时间", orderInfo.getCreateTime());
            map.put("门店名称", orderInfo.getStoreInfoName());
            map.put("联系人", orderInfo.getContactName());
            map.put("联系方式", orderInfo.getContactPhone());
            map.put("预估商品应付", orderInfo.getRealPayAmount());
            OrderInfoStatusEnum orderInfoStatusEnum = OrderInfoStatusEnum.getByValue(orderInfo.getStatus());
            map.put("订单状态", orderInfoStatusEnum.getStatusChinese());
            map.put("客户备注", orderInfo.getRemark());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response, "订单列表 " + DateUtil.now());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void goodsStockFreeAndSaleSub(String orderNo) {
        //商品释放库存和扣减销量
        List<ActivityGoodsInfoEntity> activityGoodsInfoEntityList = new ArrayList<>();
        List<AreaGoodsInfoEntity> areaGoodsInfoEntityList = new ArrayList<>();
        List<OrderGoodsEntity> orderGoodsList = orderGoodsDao.lambdaQuery()
                .eq(OrderGoodsEntity::getOrderNo, orderNo)
                .list();
        orderGoodsList.forEach(orderGoods -> {
            String goodsInfoCode;
            if (GoodsTypeEnum.ACTIVITY.getValue().equals(orderGoods.getGoodsType())) {
                ActivityGoodsInfoEntity activityGoodsInfo = activityGoodsInfoDao.lambdaQuery()
                        .eq(ActivityGoodsInfoEntity::getActivityGoodsInfoCode, orderGoods.getGoodsInfoCode()).one();
                activityGoodsInfo.setStock(activityGoodsInfo.getStock() + orderGoods.getGoodsNum())
                        .setActualSales((activityGoodsInfo.getActualSales() - orderGoods.getGoodsNum())<=0?0:(activityGoodsInfo.getActualSales() - orderGoods.getGoodsNum()));
                if (activityGoodsInfo.getSales() > 0) {
                    activityGoodsInfo.setSales((activityGoodsInfo.getSales() - orderGoods.getGoodsNum())<=0?0:(activityGoodsInfo.getSales() - orderGoods.getGoodsNum()));
                }
                activityGoodsInfoEntityList.add(activityGoodsInfo);
                goodsInfoCode = activityGoodsInfo.getGoodsInfoCode();
            } else {
                AreaGoodsInfoEntity areaGoodsInfo = areaGoodsInfoDao.lambdaQuery()
                        .eq(AreaGoodsInfoEntity::getAreaGoodsInfoCode, orderGoods.getGoodsInfoCode()).one();
                areaGoodsInfo.setStock(areaGoodsInfo.getStock() + orderGoods.getGoodsNum())
                        .setActualSales((areaGoodsInfo.getActualSales() - orderGoods.getGoodsNum())<=0?0:(areaGoodsInfo.getActualSales() - orderGoods.getGoodsNum()));
                if (areaGoodsInfo.getSales() > 0) {
                    areaGoodsInfo.setSales((areaGoodsInfo.getSales() - orderGoods.getGoodsNum())<=0?0:(areaGoodsInfo.getSales() - orderGoods.getGoodsNum()));
                }
                areaGoodsInfoEntityList.add(areaGoodsInfo);
                goodsInfoCode = areaGoodsInfo.getGoodsInfoCode();
            }
            //商品模板表加库存 减销量
            GoodsInfoEntity goodsInfoEntity = goodsInfoDao.lambdaQuery()
                    .eq(GoodsInfoEntity::getGoodsInfoCode, goodsInfoCode)
                    .last("for update")
                    .one();
            goodsInfoEntity.setStock(goodsInfoEntity.getStock() + orderGoods.getGoodsNum())
                    .setActualSales((goodsInfoEntity.getActualSales() - orderGoods.getGoodsNum())<=0?0:(goodsInfoEntity.getActualSales() - orderGoods.getGoodsNum()))
                    .setUpdateTime(new Date());
            if (goodsInfoEntity.getSales() >= 0) {
                goodsInfoEntity.setSales((goodsInfoEntity.getSales() - orderGoods.getGoodsNum())<=0?0:(goodsInfoEntity.getSales() - orderGoods.getGoodsNum()));
            }
            goodsInfoDao.updateById(goodsInfoEntity);
        });
        if (activityGoodsInfoEntityList.size() > 0) {
            activityGoodsInfoDao.updateBatchById(activityGoodsInfoEntityList);
        }
        if (areaGoodsInfoEntityList.size() > 0) {
            areaGoodsInfoDao.updateBatchById(areaGoodsInfoEntityList);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void accordRefund(AccordRefundRequest accordRefundRequest) {
        //查询订单
        OrderInfoEntity orderInfoEntity = orderInfoDao.lambdaQuery()
                .eq(OrderInfoEntity::getOrderNo, accordRefundRequest.getOrderNo())
                .one();
        if (orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.TO_PAY_FREIGHT.getValue()) || orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.CANCEL.getValue()) ) {
            //如果是待支付，或者已取消，则不能售后退款
            throw new BadRequestException("订单状态不对, 不能进行售后退款");
        }
        //BigDecimal orderTotalAmout=orderInfoEntity.getOrderAmount() ;
        BigDecimal orderTotalAmout=orderInfoEntity.getNeedForePayAmount(); // 拿需要预付的总金额，即是订单的总金额来计算。
        //查询理货单 如果理货单不是待审查状态，就不能进行售后退款
        //不用检查理货单状态
        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, orderInfoEntity.getTallySheetCode())
                .one();
        /*if (!tallySheetEntity.getStatus().equals(TallySheetStatusEnum.TO_REVIEW.getValue())) {
            throw new BadRequestException("理货单状态不是待审查, 不能进行售后退款");
        }*/


        //查询订单商品
        OrderGoodsEntity orderGoodsEntity = orderGoodsDao.lambdaQuery()
                .eq(OrderGoodsEntity::getOrderGoodsId, accordRefundRequest.getOrderGoodsId())
                .one();
        if (orderGoodsEntity.getStatus().equals(StatusEnum.FREEZE.getValue())) {
            throw new BadRequestException("订单商品状态不对，不能退进行售后退款");
        }

        //生成售后单
        OrderAfterSaleEntity orderAfterSaleEntity = BeanUtil.toBean(orderGoodsEntity, OrderAfterSaleEntity.class);
        //商品预估售价
        BigDecimal forecastSale = orderAfterSaleEntity.getSalePrice()
                .multiply(orderAfterSaleEntity.getForecastWeight());
        //预估退款金额
        BigDecimal forecastRefundMoney = forecastSale.multiply(Convert.toBigDecimal(accordRefundRequest.getRefundNum()));
        orderAfterSaleEntity.setOrderAfterSaleCode(StringUtils.generateDataUniqueCode())
                .setOrderNo(orderInfoEntity.getOrderNo())
                .setForecastRefundMoney(forecastRefundMoney)
                .setForecastSale(forecastSale)
                .setForecastRealPayAmount(orderGoodsEntity.getForecastRealPayAmount())
                .setType(accordRefundRequest.getType())
                .setRefundNum(accordRefundRequest.getRefundNum())
                .setRefundReason(accordRefundRequest.getRefundReason())
                .setRefundImgs(accordRefundRequest.getRefundImgs())
                .setStatus(StatusEnum.FREEZE.getValue())
                .setRefundTime(new Date())
                .setCreateTime(new Date());
        //查询门店信息
        StoreInfoEntity storeInfoEntity = storeInfoDao.lambdaQuery()
                .eq(StoreInfoEntity::getStoreInfoCode, orderInfoEntity.getStoreInfoCode())
                .one();
        orderAfterSaleEntity.setPhone(storeInfoEntity.getContactPhone());

        //订正订单
        //少掉的优惠金额 = 优惠金额 / 商品数量 * 退款商品数量
        BigDecimal subDiscountAmount = orderGoodsEntity.getForecastDiscountAmount()
                .divide(Convert.toBigDecimal(orderGoodsEntity.getGoodsNum()))
                .multiply(Convert.toBigDecimal(accordRefundRequest.getRefundNum()));
        //少掉的预估订单总金额
        BigDecimal subTotalAmount;
        if (orderGoodsEntity.getGoodsType().equals("area")) {
            subTotalAmount = forecastRefundMoney;
        } else {
            subTotalAmount = subDiscountAmount.add(forecastRefundMoney);
        }

        orderInfoEntity.setOrderAmount(orderInfoEntity.getOrderAmount().subtract(subTotalAmount))
                .setRealPayAmount(orderInfoEntity.getRealPayAmount().subtract(forecastRefundMoney))
                .setDiscountAmount(orderInfoEntity.getDiscountAmount().subtract(subDiscountAmount))
                .setUpdateTime(new Date());

        //订正订单商品
        orderGoodsEntity.setForecastTotalAmount(orderGoodsEntity.getForecastTotalAmount().subtract(subTotalAmount))
                .setForecastRealPayAmount(orderGoodsEntity.getForecastRealPayAmount().subtract(forecastRefundMoney))
                .setForecastDiscountAmount(orderGoodsEntity.getForecastDiscountAmount().subtract(subDiscountAmount))
                .setGoodsNum(orderGoodsEntity.getGoodsNum() - accordRefundRequest.getRefundNum())
                .setUpdateTime(new Date());
        //根据是秒杀商品还是普通商品判断，预估订单总金额的扣减是不一样的
        //如果执行这段，相当于 setOrderAmount 执行了两边，减了两次退款的金额。
       /* if (orderGoodsEntity.getGoodsType().equals("area")) {
            orderInfoEntity.setOrderAmount(orderInfoEntity.getOrderAmount().subtract(forecastRefundMoney));
        } else {
            //如果是秒杀商品 那就是要扣减少掉的优惠金额和预估退款金额
            BigDecimal tmpRefund = subDiscountAmount.add(forecastRefundMoney);
            orderInfoEntity.setOrderAmount(orderInfoEntity.getOrderAmount().subtract(tmpRefund));
        }*/

        //判断这个商品是否退完了
        if (orderGoodsEntity.getGoodsNum() == 0) {
            orderGoodsEntity.setStatus(StatusEnum.FREEZE.getValue());
        }

        //判断下该订单的商品除了当前这个，是否都已经退款了
        Integer noRefundCount = orderGoodsDao.lambdaQuery()
                .eq(OrderGoodsEntity::getOrderNo, orderInfoEntity.getOrderNo())
                .ne(OrderGoodsEntity::getGoodsInfoCode, orderGoodsEntity.getGoodsInfoCode())
                .ne(OrderGoodsEntity::getStatus, StatusEnum.FREEZE.getValue())
                .count();
        if (orderGoodsEntity.getStatus().equals(StatusEnum.FREEZE.getValue()) && noRefundCount == 0) {
            orderInfoEntity.setStatus(OrderInfoStatusEnum.CANCEL.getValue());
        }

        //订正理货单
        CorrectTallySheetRequest correctTallySheetRequest = new CorrectTallySheetRequest();
        correctTallySheetRequest.setTallySheetCode(orderInfoEntity.getTallySheetCode())
                .setGoodsInfoCode(orderGoodsEntity.getGoodsInfoCode())
                .setNum(-accordRefundRequest.getRefundNum())
                .setIsFinalValue(false);


        RefundRequest refundRequest = new RefundRequest();
        refundRequest.setOrderNo(orderInfoEntity.getOrderNo())
                .setOrderAmount(orderTotalAmout)
                .setAmount(subTotalAmount)
        ;
        refundRequest.setRefundNotifyUrl(refundNotifyUrl);
        if (!env.equals("prod")) {
           // refundRequest.setAmount(new BigDecimal("0.01"));
        }

        PayResponse refund = payFactory.getPayClient(PayTypeEnum.WECHAT).refund(refundRequest);
        try{
            if (!refund.getCode().equals(PayConstant.SUCCESS_NUM_VALUE)) {
                throw new BadRequestException("退款失败，请联系系统管理员~");
            }
        }
        catch (Exception e){
            throw new BadRequestException("退款失败，请联系系统管理员~");
        }
        tallySheetService.correctTallySheet(correctTallySheetRequest);

        orderAfterSaleDao.save(orderAfterSaleEntity);

        orderGoodsDao.updateById(orderGoodsEntity);

        orderInfoDao.updateById(orderInfoEntity);
    }
}