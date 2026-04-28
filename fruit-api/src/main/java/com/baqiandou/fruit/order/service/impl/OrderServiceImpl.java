package com.baqiandou.fruit.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baqiandou.fruit.common.db.dao.*;
import com.baqiandou.fruit.common.db.entity.*;
import com.baqiandou.fruit.common.db.mapper.GoodsInfoMapper;
import com.baqiandou.fruit.common.db.mapper.OrderInfoMapper;
import com.baqiandou.fruit.common.enumm.Channel;
import com.baqiandou.fruit.common.enumm.IsDeleteEnum;
import com.baqiandou.fruit.common.enumm.PayTypeEnum;
import com.baqiandou.fruit.common.enumm.StatusEnum;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.platform.PayFactory;
import com.baqiandou.fruit.common.platform.constant.PayConstant;
import com.baqiandou.fruit.common.platform.request.RefundRequest;
import com.baqiandou.fruit.common.platform.request.UnifiedTradeRequest;
import com.baqiandou.fruit.common.platform.response.PayResponse;
import com.baqiandou.fruit.common.util.ShiroUtil;
import com.baqiandou.fruit.common.util.StringUtil;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.goods.dto.ShoppingCartGoodsDTO;
import com.baqiandou.fruit.goods.dto.ShoppingCartRefreshActivityGoodsDTO;
import com.baqiandou.fruit.goods.dto.ShoppingCartRefreshAreaGoodsDTO;
import com.baqiandou.fruit.goods.dto.ShoppingCartRefreshGoodsDetailDTO;
import com.baqiandou.fruit.goods.enums.GoodsTypeEnum;
import com.baqiandou.fruit.goods.param.DelGoodsParam;
import com.baqiandou.fruit.goods.service.ShoppingCartService;
import com.baqiandou.fruit.order.dto.*;
import com.baqiandou.fruit.order.enums.FreightTemplateConditionEnum;
import com.baqiandou.fruit.order.enums.OrderInfoStatusEnum;
import com.baqiandou.fruit.order.enums.TallySheetStatusEnum;
import com.baqiandou.fruit.order.param.*;
import com.baqiandou.fruit.order.service.OrderService;
import com.baqiandou.fruit.user.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 分类实现
 * @author surjur
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    @Value("${work-time.start-time}")
    private String workStartTime;

    @Value("${work-time.end-time}")
    private String workEndTime;

    @Value("${no-work-time.start-time default 14:00:00}")
    private String noWorkStartTime;

    @Value("${no-work-time.end-time}")
    private String noWorkEndTime;

    @Value("${pay-rate}")
    private String payrate;

    @Resource
    private OrderInfoDao orderInfoDao;

    @Resource
    private OrderInfoMapper orderInfoMapper;

    @Resource
    private TallySheetDao tallySheetDao;

    @Resource
    private StoreInfoDao storeInfoDao;

    @Resource
    private GoodsInfoMapper goodsInfoMapper;

    @Resource
    private OrderGoodsDao orderGoodsDao;

    @Resource
    private AreaGoodsInfoDao areaGoodsInfoDao;

    @Resource
    private ActivityGoodsInfoDao activityGoodsInfoDao;

    @Resource
    private FreightTemplateDao freightTemplateDao;

    @Resource
    private ShoppingCartService shoppingCartService;

    @Resource
    private PayFactory payFactory;

    @Resource
    private GoodsInfoDao goodsInfoDao;

    @Autowired
    private com.baqiandou.fruit.common.platform.weixin.WxPayV3ShoppingOrderService wxPayV3ShoppingOrderService;

    @Override
    public OrderConfirmDTO confirm(OrderConfirmParam orderConfirmParam) {
        //前置检查
        OrderPreCheckDTO orderPreCheckDTO = orderPreCheck(orderConfirmParam.getStoreInfoCode());
        if (ObjectUtil.isNotNull(orderPreCheckDTO)) {
            return BeanUtil.copyProperties(orderPreCheckDTO, OrderConfirmDTO.class);
        }

        //订单商品检查
        OrderGoodsCheckDTO orderGoodsCheckDTO = orderGoodsCheck(BeanUtil.toBean(orderConfirmParam, OrderGoodsCheckParam.class));

        OrderConfirmDTO orderConfirmDTO = BeanUtil.toBean(orderGoodsCheckDTO, OrderConfirmDTO.class);
        if (orderGoodsCheckDTO.getDialogList().size() <= 0) {
            orderConfirmDTO.setOrderGoodsList(orderGoodsCheckDTO.getOrderGoodsList());
            //该门店已支付的订单金额
            BigDecimal realPayAmount = orderInfoMapper.sumTodayOrderTotalRealPayAmount(orderConfirmParam.getStoreInfoCode());

            BigDecimal totalOrderAmount;
            BigDecimal freight = BigDecimal.ZERO;
            //今天已支付的订单金额和今天需要支付的订单金额总货款所需的运费
            //如果今天还没有下过单
            //TODO 修改这块预付的逻辑
            if (realPayAmount.compareTo(BigDecimal.ZERO) == 0) {
                totalOrderAmount = orderGoodsCheckDTO.getOrderForecastRealPayAmount();
                //赋值需要退的运费
                orderConfirmDTO.setTotalOrderAmount(orderGoodsCheckDTO.getOrderForecastRealPayAmount())
                        .setNeedRefundFreight(BigDecimal.ZERO);
                freight = calculateFreight(totalOrderAmount);
            } else {
                //之前支付的订单总金额 + 当前的订单总金额
                totalOrderAmount = realPayAmount.add(orderGoodsCheckDTO.getOrderForecastRealPayAmount());
                //该门店已支付的运费金额
                BigDecimal hadPayFreight = orderInfoMapper.sumTodayOrderTotalFreight(orderConfirmParam.getStoreInfoCode());
                BigDecimal againFreight = calculateFreight(totalOrderAmount);
                orderConfirmDTO.setNeedRefundFreight(hadPayFreight.subtract(againFreight));
            }
            orderConfirmDTO.setTotalOrderAmount(totalOrderAmount)
                    .setFreightAmount(freight);
        } else {
            orderConfirmDTO.setDialogList(orderGoodsCheckDTO.getDialogList());
        }

        return orderConfirmDTO;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public OrderCreateDTO create(OrderCreateParam orderCreateParam) {
        //前置检查
        OrderPreCheckDTO orderPreCheckDTO = orderPreCheck(orderCreateParam.getStoreInfoCode());
        if (ObjectUtil.isNotNull(orderPreCheckDTO)) {
            return BeanUtil.copyProperties(orderPreCheckDTO, OrderCreateDTO.class);
        }

        //订单商品检查
        OrderGoodsCheckDTO orderGoodsCheckDTO = orderGoodsCheck(BeanUtil.toBean(orderCreateParam, OrderGoodsCheckParam.class));

        OrderCreateDTO orderCreateDTO = new OrderCreateDTO();
        //如果有报错信息，就不用往下走了
        if (orderGoodsCheckDTO.getDialogList().size() > 0) {
            orderCreateDTO.setDialogList(orderGoodsCheckDTO.getDialogList());

            return orderCreateDTO;
        }
        //如果商品列表为空，报错
        if (orderGoodsCheckDTO.getOrderGoodsList().size() <= 0) {
            throw new BizException("没有商品，无法下单");
        }

        //生成订单相关数据
        OrderDataSaveDTO orderDataSaveDTO = orderDataSave(orderCreateParam, orderGoodsCheckDTO);
        orderCreateDTO.setOrderNo(orderDataSaveDTO.getOrderNo()).setStatus(orderDataSaveDTO.getStatus());

        //购物车删减下单的商品
        List<String> goodsInfoCodeList = new ArrayList<>();
        orderCreateParam.getShoppingCartGoodsList().forEach(goods -> {
            goodsInfoCodeList.add(goods.getGoodsInfoCode());
        });
        DelGoodsParam delGoodsParam = new DelGoodsParam();
        delGoodsParam.setStoreInfoCode(orderCreateParam.getStoreInfoCode())
                .setGoodsInfoCode(StrUtil.join(",", goodsInfoCodeList))
                .setEffective(true);
        shoppingCartService.delGoods(delGoodsParam);

        return orderCreateDTO;
    }

    @Override
    public PayFreightDTO payFreight(PayFreightParam payFreightParam) {
        UserDTO userDTO = ShiroUtil.getUser();
        PayFreightDTO payFreightDTO = new PayFreightDTO();

        OrderInfoEntity orderInfoEntity = orderInfoDao.lambdaQuery()
                .eq(OrderInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .eq(OrderInfoEntity::getOrderNo, payFreightParam.getOrderNo())
                .one();
        if (ObjectUtil.isNull(orderInfoEntity)) {
            throw new BizException("该订单不存在");
        }
        log.info("orderInfoEntity.getStatus()="+orderInfoEntity.getStatus());
        log.info("orderInfoEntity="+orderInfoEntity);
        if (!orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.TO_PAY_FREIGHT.getValue())) {
            throw new BizException("订单状态不正确");
        }

        //检查是否有其他订单已付款，如果有的话，该笔订单就不用付款，直接完成
        //已支付的预付实际总金额
        //去掉下面的逻辑，按照实际支付的金额算
       /* BigDecimal realPayAmount = orderInfoMapper.sumTodayOrderTotalRealPayAmount(orderInfoEntity.getStoreInfoCode());
        if (realPayAmount.compareTo(BigDecimal.ZERO) > 0) {
            orderInfoEntity.setStatus(OrderInfoStatusEnum.HAD_TO_PAY_FREIGHT.getValue())
                    .setUpdateTime(new Date());
            orderInfoDao.updateById(orderInfoEntity);
            payFreightDTO.setOrderNo(orderInfoEntity.getOrderNo()).setStatus(orderInfoEntity.getStatus());

            return payFreightDTO;
        }*/

        UnifiedTradeRequest unifiedTradeRequest = new UnifiedTradeRequest();

        // 查询订单商品名称，填入description字段（微信2025新要求：必须填写真实商品描述）
        List<OrderGoodsEntity> orderGoodsList = orderGoodsDao.lambdaQuery()
                .eq(OrderGoodsEntity::getOrderNo, orderInfoEntity.getOrderNo())
                .list();
        String goodsDescription = "订单商品";
        if (orderGoodsList != null && !orderGoodsList.isEmpty()) {
            goodsDescription = orderGoodsList.stream()
                    .map(g -> g.getGoodsName())
                    .filter(name -> name != null && !name.isEmpty())
                    .distinct()
                    .collect(java.util.stream.Collectors.joining("、"));
            if (goodsDescription.length() > 120) {
                goodsDescription = goodsDescription.substring(0, 120) + "等";
            }
            if (goodsDescription.isEmpty()) {
                goodsDescription = "订单商品";
            }
        }
        log.info("统一下单description={}", goodsDescription);

        // 注意：发货信息上报已移除，因为：
        // 1. B2B支付没有传统的支付回调，无法在支付成功时自动上报
        // 2. 发货信息应该在"实际发货后"才上报，而不是在"支付发起时"
        // 3. 如需上报发货信息，应在后台管理系统发货时调用 wxPayV3ShoppingOrderService.uploadShippingInfo()

        // 统一使用B2B支付
        log.info("========== 【订单支付】 ==========");
        log.info("订单号: {}", orderInfoEntity.getOrderNo());
        log.info("用户编码: {}", userDTO.getUserInfoCode());
        log.info("支付类型: ⭐ B2B支付");

        unifiedTradeRequest.setOrderNo(orderInfoEntity.getOrderNo())
                //.setAmount(orderInfoEntity.getNeedFreightAmount())
                .setAmount(orderInfoEntity.getNeedForePayAmount())
                .setBody(goodsDescription)
                .setPlatform(Channel.WECHAT_MINI_PROGRAM.getValue())
                .setClientIp(payFreightParam.getClientIp())
                .setThirdAccountId(userDTO.getThirdAccountUid())
                .setIsB2bOrder(true);
        
        log.info("【支付请求参数】");
        log.info("订单号: {}", unifiedTradeRequest.getOrderNo());
        log.info("支付金额: {} 元", unifiedTradeRequest.getAmount());
        log.info("商品描述: {}", unifiedTradeRequest.getBody());
        log.info("平台: {}", unifiedTradeRequest.getPlatform());
        log.info("客户端IP: {}", unifiedTradeRequest.getClientIp());
        log.info("用户OpenId: {}", unifiedTradeRequest.getThirdAccountId());
        log.info("B2B标识: {}", unifiedTradeRequest.getIsB2bOrder());
        
        long payStartTime = System.currentTimeMillis();
        PayResponse payResponse = payFactory.getPayClient(PayTypeEnum.WECHAT).unifiedTrade(unifiedTradeRequest);
        long payEndTime = System.currentTimeMillis();
        
        log.info("【支付响应结果】");
        log.info("支付耗时: {} ms", payEndTime - payStartTime);
        log.info("返回码: {}", payResponse.getCode());
        log.info("返回消息: {}", payResponse.getMsg());
        log.info("子返回码: {}", payResponse.getSubCode());
        log.info("子返回消息: {}", payResponse.getSubMsg());
        log.info("是否为B2B订单: {}", payResponse.getIsB2bOrder());
        
        if (!payResponse.getCode().equals(PayConstant.SUCCESS_NUM_VALUE)) {
            log.error("❌ 支付失败");
            log.error("错误码: {}", payResponse.getCode());
            log.error("错误信息: {}", payResponse.getMsg());
            log.error("子错误码: {}", payResponse.getSubCode());
            log.error("子错误信息: {}", payResponse.getSubMsg());
            throw new BizException("支付失败，请联系客服~");
        }
        
        log.info("✅ 支付成功，准备返回支付参数");
        
        // B2B支付：返回signData、signature、paySig
        if (Boolean.TRUE.equals(payResponse.getIsB2bOrder())) {
            log.info("【B2B支付参数】");
            log.info("signData: {}", payResponse.getSignData());
            log.info("signature: {}", payResponse.getSignature());
            log.info("paySig: {}", payResponse.getPaySig());
            
            // 注意：B2B支付不在这里更新订单状态，而是由前端支付成功回调后调用后端接口更新
            payFreightDTO.setOrderNo(orderInfoEntity.getOrderNo())
                    .setStatus(orderInfoEntity.getStatus())
                    .setSignData(payResponse.getSignData())
                    .setSignature(payResponse.getSignature())
                    .setPaySig(payResponse.getPaySig())
                    .setIsB2bOrder(true);
        } else {
            // 传统JSAPI支付（兼容旧逻辑）
            payFreightDTO.setOrderNo(orderInfoEntity.getOrderNo())
                    .setStatus(orderInfoEntity.getStatus())
                    .setWxJsapiCustomSignature(payResponse.getWxJsapiCustomSignature())
                    .setIsB2bOrder(false);
        }
        
        log.info("========== 【订单支付完成】 ==========");
        return payFreightDTO;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public OrderCancelDTO cancel(OrderCancelParam orderCancelParam) {
        UserDTO userDTO = ShiroUtil.getUser();
        OrderCancelDTO orderCancelDTO = new OrderCancelDTO();
        List<String> dialogList = new ArrayList<>();
        RefundRequest refundRequest = new RefundRequest();

        OrderInfoEntity orderInfoEntity = orderInfoDao.lambdaQuery()
                .eq(OrderInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .eq(OrderInfoEntity::getOrderNo, orderCancelParam.getOrderNo())
                .last("for update")
                .one();
        if (ObjectUtil.isNull(orderInfoEntity)) {
            throw new BizException("该订单不存在");
        }
        /*if (!orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.TO_PAY_FREIGHT.getValue())
            && !orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.HAD_TO_PAY_FREIGHT.getValue())) {
            throw new BizException("该订单已取消，无需重复取消");
        }*/
        if (orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.CANCEL.getValue())) {
            throw new BizException("该订单已取消，无需重复取消");
        }

        //计算是否有其他已付款订单
        /*Integer otherPaidOrderCount = orderInfoDao.lambdaQuery()
                .eq(OrderInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .ne(OrderInfoEntity::getOrderNo, orderCancelParam.getOrderNo())
                .eq(OrderInfoEntity::getStatus, OrderInfoStatusEnum.HAD_TO_PAY_FREIGHT.getValue())
                .gt(OrderInfoEntity::getCreateTime, DateUtil.today())
                .count();
        //若存在其他已付款订单
        if (otherPaidOrderCount > 0) {
            //如果订单的运费是0元 直接取消
            //如果订单的运费不是0元，不退款，先取消，截单后再根据所有订单总金额计算运费具体是多少，给前端提示语
            orderInfoEntity.setStatus(OrderInfoStatusEnum.CANCEL.getValue()).setUpdateTime(new Date());
            if (orderInfoEntity.getFreightAmount().compareTo(BigDecimal.ZERO) > 0) {
                dialogList.add("因您有其他订单，运费会在截单后计算出该退的运费，然后原路退还~");
            }
        } else {
            //如果订单的运费是0元 直接取消
            if (orderInfoEntity.getFreightAmount().compareTo(BigDecimal.ZERO) == 0) {
                orderInfoEntity.setStatus(OrderInfoStatusEnum.CANCEL.getValue()).setUpdateTime(new Date());
                //查询今天是否有已实际支付运费并且取消了的订单, 如果有进行退款
                OrderInfoEntity paidOrder = orderInfoDao.lambdaQuery()
                        .eq(OrderInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                        .ne(OrderInfoEntity::getOrderNo, orderCancelParam.getOrderNo())
                        .eq(OrderInfoEntity::getStatus, OrderInfoStatusEnum.CANCEL.getValue())
                        .gt(OrderInfoEntity::getFreightAmount, BigDecimal.ZERO)
                        .like(OrderInfoEntity::getCreateTime, DateUtil.today())
                        .last("limit 1")
                        .one();
                if (ObjectUtil.isNotNull(paidOrder)) {
                    refundRequest.setOrderNo(paidOrder.getOrderNo())
                            //.setOrderAmount(paidOrder.getNeedFreightAmount())
                            .setOrderAmount(paidOrder.getNeedForePayAmount())
                            .setAmount(paidOrder.getFreightAmount());
                    PayResponse refund = payFactory.getPayClient(PayTypeEnum.WECHAT).refund(refundRequest);
                    //退款成功，进行数据更新
                    if (!refund.getCode().equals(PayConstant.SUCCESS_NUM_VALUE)) {
                        throw new BizException("退款失败，请联系客服~");
                    }
                }
            } else {
                //直接退款
                refundRequest.setOrderNo(orderInfoEntity.getOrderNo())
                        .setOrderAmount(orderInfoEntity.getNeedFreightAmount())
                        .setAmount(orderInfoEntity.getFreightAmount());
                PayResponse refund = payFactory.getPayClient(PayTypeEnum.WECHAT).refund(refundRequest);
                if (!refund.getCode().equals(PayConstant.SUCCESS_NUM_VALUE)) {
                    throw new BizException("退款失败，请联系客服~");
                }
            }
           }*/
        refundRequest.setOrderNo(orderInfoEntity.getOrderNo())
                //.setOrderAmount(orderInfoEntity.getNeedFreightAmount())
                .setOrderAmount(orderInfoEntity.getNeedForePayAmount())
                //.setAmount(orderInfoEntity.getFreightAmount());
                .setAmount(orderInfoEntity.getNeedForePayAmount());
        if ( orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.HAD_TO_PAY_FREIGHT.getValue())
           ||orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.HAD_CUT_SHEET.getValue())
           ||orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.TO_BE_SERVED.getValue())
        ) {
            //只有已支付，已截单，待送达的，才退运费。
            PayResponse refund = payFactory.getPayClient(PayTypeEnum.WECHAT).refund(refundRequest);
            if (!refund.getCode().equals(PayConstant.SUCCESS_NUM_VALUE)) {
                throw new BizException("退款失败，请联系客服~");
            }
        }


        orderInfoDao.updateById(orderInfoEntity);

        //商品库存释放和销量扣减
        goodsStockFreeAndSaleSub(orderInfoEntity.getOrderNo());

        orderCancelDTO.setDialogList(dialogList);

        return orderCancelDTO;
    }

    @Override
    public GnPage<OrderInfoSimpleDTO> list(OrderListParam orderListParam) {
        UserDTO userDTO = ShiroUtil.getUser();
        GnPage<OrderInfoSimpleDTO> orderInfoDTOGnPage = new GnPage<>();
        List<OrderInfoSimpleDTO> orderInfoSimpleDTOList = new ArrayList<>();

        //查询订单
        LambdaQueryWrapper<OrderInfoEntity> query = Wrappers.lambdaQuery();
        query.eq(OrderInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .eq(OrderInfoEntity::getStoreInfoCode, orderListParam.getStoreInfoCode());
        if (orderListParam.getStatus() != null && orderListParam.getStatus() != 0) {
            query.eq(OrderInfoEntity::getStatus, orderListParam.getStatus());
        }
        query.orderByDesc(OrderInfoEntity::getCreateTime);
        Page<OrderInfoEntity> page = orderInfoDao.page(orderListParam.ofPage(), query);
        if (page.getRecords().size() > 0) {
            page.getRecords().forEach(order -> {
                OrderInfoSimpleDTO orderInfoSimpleDTO = BeanUtil.toBean(order, OrderInfoSimpleDTO.class);
                //查询订单商品
                List<OrderGoodsEntity> list = orderGoodsDao.lambdaQuery()
                        .eq(OrderGoodsEntity::getOrderNo, order.getOrderNo())
                        .list();
                //拼接商品相关信息
                OrderGoodsSimpleDTO orderGoodsSimpleDTO = new OrderGoodsSimpleDTO();
                List<String> goodsImgList = new ArrayList<>();
                //当只有一种商品的时候
                if (list.size() == 1) {
                    goodsImgList.add(list.get(0).getGoodsImg());
                    orderGoodsSimpleDTO = BeanUtil.toBean(list.get(0), OrderGoodsSimpleDTO.class);
                    orderGoodsSimpleDTO.setGoodsImgList(goodsImgList);
                } else {
                    //该值用于判断商品状态文案
                    int statusIsRefundCount = 0;
                    orderGoodsSimpleDTO.setGoodsCount(0);
                    for (OrderGoodsEntity orderGoodsEntity : list) {
                        if (list.indexOf(orderGoodsEntity) < 3) {
                            goodsImgList.add(orderGoodsEntity.getGoodsImg());
                        }
                        if (orderGoodsEntity.getStatus().equals(StatusEnum.FREEZE.getValue())) {
                            statusIsRefundCount++;
                        }
                        orderGoodsSimpleDTO.setGoodsCount(orderGoodsSimpleDTO.getGoodsCount() + orderGoodsEntity.getGoodsNum());
                    }
                    orderGoodsSimpleDTO.setGoodsImgList(goodsImgList);
                    if (statusIsRefundCount > 0) {
                        orderGoodsSimpleDTO.setGoodsStatusCopy("部分退");
                    }
                    if (statusIsRefundCount == list.size()) {
                        orderGoodsSimpleDTO.setGoodsStatusCopy("全部退");
                    }
                }
                orderInfoSimpleDTO.setOrderGoodsSimpleDTO(orderGoodsSimpleDTO);
                orderInfoSimpleDTOList.add(orderInfoSimpleDTO);
            });
        }
        orderInfoDTOGnPage.setTotal(page.getTotal()).setRows(orderInfoSimpleDTOList);

        return orderInfoDTOGnPage;
    }

    @Override
    public OrderDetailDTO detail(OrderDetailParam orderDetailParam) {
        UserDTO userDTO = ShiroUtil.getUser();
        OrderDetailDTO orderDetailDTO = new OrderDetailDTO();

        //订单信息
        OrderInfoEntity orderInfoEntity = orderInfoDao.lambdaQuery()
                .eq(OrderInfoEntity::getOrderNo, orderDetailParam.getOrderNo())
                .eq(OrderInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .one();
        if (ObjectUtil.isNull(orderInfoEntity)) {
            throw new BizException("订单不存在");
        }
        OrderInfoDTO orderInfoDTO = BeanUtil.toBean(orderInfoEntity, OrderInfoDTO.class);
        //如果订单是待支付或者已取消状态，运费需选择需付运费字段
        if (orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.TO_PAY_FREIGHT.getValue())
            || orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.CANCEL.getValue())) {
            orderInfoDTO.setFreightAmount(orderInfoEntity.getNeedFreightAmount());
        }

        //订单商品信息
        List<OrderGoodsEntity> orderGoodsEntityList = orderGoodsDao.lambdaQuery()
                .eq(OrderGoodsEntity::getOrderNo, orderInfoDTO.getOrderNo())
                .orderByDesc(OrderGoodsEntity::getCreateTime)
                .list();
        List<OrderGoodsDTO> orderGoodsDTOList = new ArrayList<>();
        orderGoodsEntityList.forEach(orderGoodsEntity -> {
            orderGoodsDTOList.add(BeanUtil.toBean(orderGoodsEntity, OrderGoodsDTO.class));
        });

        orderDetailDTO.setOrderInfo(orderInfoDTO).setOrderGoodsList(orderGoodsDTOList);

        return orderDetailDTO;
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
                        .setActualSales(activityGoodsInfo.getActualSales() - orderGoods.getGoodsNum());
                if (activityGoodsInfo.getSales() > 0) {
                    activityGoodsInfo.setSales(activityGoodsInfo.getSales() - orderGoods.getGoodsNum());
                }
                activityGoodsInfoEntityList.add(activityGoodsInfo);
                goodsInfoCode = activityGoodsInfo.getGoodsInfoCode();
            } else {
                AreaGoodsInfoEntity areaGoodsInfo = areaGoodsInfoDao.lambdaQuery()
                        .eq(AreaGoodsInfoEntity::getAreaGoodsInfoCode, orderGoods.getGoodsInfoCode()).one();
                areaGoodsInfo.setStock(areaGoodsInfo.getStock() + orderGoods.getGoodsNum())
                        .setActualSales(areaGoodsInfo.getActualSales() - orderGoods.getGoodsNum());
                if (areaGoodsInfo.getSales() > 0) {
                    areaGoodsInfo.setSales(areaGoodsInfo.getSales() - orderGoods.getGoodsNum());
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
                    .setActualSales(goodsInfoEntity.getActualSales() - orderGoods.getGoodsNum())
                    .setUpdateTime(new Date());
            if (goodsInfoEntity.getSales() >= 0) {
                goodsInfoEntity.setSales(goodsInfoEntity.getSales() - orderGoods.getGoodsNum());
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

    /**
     * 订单前置校验
     */
    private OrderPreCheckDTO orderPreCheck(String storeInfoCode) {
        UserDTO userDTO = ShiroUtil.getUser();
        OrderPreCheckDTO orderPreCheckDTO = new OrderPreCheckDTO();
        List<String> dialogList = new ArrayList<>();

        //校验下门店和商户是否匹配
        StoreInfoEntity storeInfo = storeInfoDao.lambdaQuery().eq(StoreInfoEntity::getStoreInfoCode, storeInfoCode)
                .eq(StoreInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .one();
        if (ObjectUtil.isNull(storeInfo)) {
            dialogList.add("请求非法，商户与门店不匹配");
            orderPreCheckDTO.setDialogList(dialogList);

            return orderPreCheckDTO;
        }

        //工作时间才能下单
        /*if (DateUtil.compare(DateUtil.parseDateTime(DateUtil.now()), DateUtil.parseDateTime(DateUtil.today() + " " + workStartTime)) < 0
                || DateUtil.compare(DateUtil.parseDateTime(DateUtil.now()), DateUtil.parseDateTime(DateUtil.today() + " " + workEndTime)) > 0) {
            dialogList.add("不好意思，今日已打烊，");
            dialogList.add("请在" + workStartTime + "-" + workEndTime + "期间内下单");
            dialogList.add("若有急需可联系业务员");
            orderPreCheckDTO.setDialogList(dialogList);

            return orderPreCheckDTO;
        }*/

        //非工作时间，不能下单，预留的调整价格和库存的时间：
        //noWorkStartTime ---写死的，不知道为何读不出来
        if (DateUtil.compare(DateUtil.parseDateTime(DateUtil.now()), DateUtil.parseDateTime(DateUtil.today() + " 14:00:00" )) > 0
                && DateUtil.compare(DateUtil.parseDateTime(DateUtil.now()), DateUtil.parseDateTime(DateUtil.today() + " 15:00:00")) < 0) {
            dialogList.add("不好意思，现在是系统调整库存时间，不能下单");
            dialogList.add("请在14:00:00之前，或者15:00:00之后下单");
            dialogList.add("若有急需可联系业务员。");
            orderPreCheckDTO.setDialogList(dialogList);

            return orderPreCheckDTO;
        }
        /*//如果当前有未完成的收货单，不能下单
        TallySheetEntity tallSheet = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getStoreInfoCode, storeInfoCode)
                .ne(TallySheetEntity::getStatus, TallySheetStatusEnum.COMPLETED.getValue())
                .ne(TallySheetEntity::getStatus, TallySheetStatusEnum.CLOSED.getValue())
                .orderByDesc(TallySheetEntity::getCreateTime)
                .last("limit 1")
                .one();
        if (ObjectUtil.isNotNull(tallSheet)) {
            orderPreCheckDTO.setTallySheetCode(tallSheet.getTallySheetCode());
            dialogList.add("当前还有未完成的收货单，请先完成后再下单，感谢您的理解");
            orderPreCheckDTO.setDialogList(dialogList);

            return orderPreCheckDTO;
        }*/

        return null;
    }

    /**
     * 订单商品校验
     * @param orderGoodsCheckParam
     * @return
     */
    private OrderGoodsCheckDTO orderGoodsCheck(OrderGoodsCheckParam orderGoodsCheckParam) {
        //检查提交的商品编码为空
        if (orderGoodsCheckParam.getShoppingCartGoodsList().size() <= 0) {
            throw new BizException("没有提交任何商品");
        }

        OrderGoodsCheckDTO orderGoodsCheckDTO = new OrderGoodsCheckDTO();
        List<String> dialogList = new ArrayList<>();

        //门店信息
        StoreInfoEntity storeInfo = storeInfoDao.lambdaQuery()
                .eq(StoreInfoEntity::getStoreInfoCode, orderGoodsCheckParam.getStoreInfoCode())
                .one();

        //检查货物是否有库存、过期、下架、删除等问题
        List<String> areaGoodsCode = new ArrayList<>();
        List<String> activityGoodsCode = new ArrayList<>();
        orderGoodsCheckParam.getShoppingCartGoodsList().forEach(goods -> {
            if (goods.getGoodsType().equals(GoodsTypeEnum.AREA.getValue())) {
                areaGoodsCode.add(goods.getGoodsInfoCode());
            } else {
                activityGoodsCode.add(goods.getGoodsInfoCode());
            }
        });
        List<OrderGoodsDTO> orderGoodsList = new ArrayList<>();
        //这些订单总计存于订单准备
        final BigDecimal[] orderForecastTotalAmount = {BigDecimal.ZERO};
        final BigDecimal[] orderForecastRealPayAmount = {BigDecimal.ZERO};
        final BigDecimal[] orderForecastDiscountAmount = {BigDecimal.ZERO};
        //看下区域商品哪些有问题的
        if (areaGoodsCode.size() > 0) {
            List<ShoppingCartRefreshAreaGoodsDTO> shoppingCartRefreshAreaGoodsDTOS = goodsInfoMapper
                    .shoppingCartAreaGoodsList(areaGoodsCode, storeInfo.getCityCode());
            shoppingCartRefreshAreaGoodsDTOS.forEach(goodsDetail -> {
                //找到购物车商品数据
                ShoppingCartGoodsDTO shoppingCartGoodsDTO = findShoppingCartAreaGoodsDTO(orderGoodsCheckParam.getShoppingCartGoodsList(), goodsDetail);
                //库里商品数据
                ShoppingCartRefreshGoodsDetailDTO shoppingCartRefreshGoodsDetailDTO = BeanUtil.copyProperties(goodsDetail, ShoppingCartRefreshGoodsDetailDTO.class);
                //判断商品是否满足条件
                String errMsg = judgeGoodsMeet(GoodsTypeEnum.AREA.getValue(), shoppingCartGoodsDTO, shoppingCartRefreshGoodsDetailDTO);
                if (StrUtil.isNotEmpty(errMsg)) {
                    dialogList.add(errMsg);
                }
                if (dialogList.size() == 0) {
                    //映射成goodsDTO，返回给前端使用
                    OrderGoodsDTO orderGoodsDTO = BeanUtil.copyProperties(shoppingCartRefreshGoodsDetailDTO, OrderGoodsDTO.class);
                    Integer goodsNum = shoppingCartGoodsDTO.getGoodsNum();
                    //计算预估总金额
                    BigDecimal forecastTotalAmount = orderGoodsDTO.getSalePrice().multiply(orderGoodsDTO.getForecastWeight()).multiply(Convert.toBigDecimal(goodsNum));
                    //计算预估实付金额
                    BigDecimal forecastRealPayAmount = orderGoodsDTO.getSalePrice().multiply(orderGoodsDTO.getForecastWeight()).multiply(Convert.toBigDecimal(goodsNum));
                    //计算预估优惠金额
                    BigDecimal forecastDiscountAmount = forecastTotalAmount.subtract(forecastRealPayAmount);
                    orderGoodsDTO.setGoodsNum(goodsNum)
                            .setGoodsType(GoodsTypeEnum.AREA.getValue())
                            .setForecastTotalAmount(forecastTotalAmount)
                            .setForecastRealPayAmount(forecastRealPayAmount)
                            .setForecastDiscountAmount(forecastDiscountAmount);
                    orderGoodsList.add(orderGoodsDTO);
                    orderForecastTotalAmount[0] = orderForecastTotalAmount[0].add(forecastTotalAmount);
                    orderForecastRealPayAmount[0] = orderForecastRealPayAmount[0].add(forecastRealPayAmount);
                    orderForecastDiscountAmount[0] = orderForecastDiscountAmount[0].add(forecastDiscountAmount);
                }
            });
        }
        //看下活动商品哪些有问题
        if (activityGoodsCode.size() > 0) {
            List<ShoppingCartRefreshActivityGoodsDTO> shoppingCartRefreshActivityGoodsDTOS = goodsInfoMapper
                    .shoppingCartActivityGoodsList(activityGoodsCode, storeInfo.getCityCode());
            shoppingCartRefreshActivityGoodsDTOS.forEach(goodsDetail -> {
                //找到购物车商品数据
                ShoppingCartGoodsDTO shoppingCartGoodsDTO = findShoppingCartActivityGoodsDTO(orderGoodsCheckParam.getShoppingCartGoodsList(), goodsDetail);
                //库里商品数据
                ShoppingCartRefreshGoodsDetailDTO shoppingCartRefreshGoodsDetailDTO = BeanUtil.copyProperties(goodsDetail, ShoppingCartRefreshGoodsDetailDTO.class);
                //判断商品是否满足条件
                String errMsg = judgeGoodsMeet(GoodsTypeEnum.ACTIVITY.getValue(), shoppingCartGoodsDTO, shoppingCartRefreshGoodsDetailDTO);
                if (StrUtil.isNotEmpty(errMsg)) {
                    dialogList.add(errMsg);
                }
                if (dialogList.size() == 0) {
                    //映射成goodsDTO，返回给前端使用
                    OrderGoodsDTO orderGoodsDTO = BeanUtil.copyProperties(shoppingCartRefreshGoodsDetailDTO, OrderGoodsDTO.class);
                    Integer goodsNum = shoppingCartGoodsDTO.getGoodsNum();
                    //计算预估总金额
                    BigDecimal forecastTotalAmount = orderGoodsDTO.getOriginalSalePrice().multiply(orderGoodsDTO.getForecastWeight()).multiply(Convert.toBigDecimal(goodsNum));
                    //计算预估实付金额
                    BigDecimal forecastRealPayAmount = orderGoodsDTO.getSalePrice().multiply(orderGoodsDTO.getForecastWeight()).multiply(Convert.toBigDecimal(goodsNum));
                    //计算预估优惠金额
                    BigDecimal forecastDiscountAmount = forecastTotalAmount.subtract(forecastRealPayAmount);
                    orderGoodsDTO.setGoodsNum(goodsNum)
                            .setGoodsType(GoodsTypeEnum.ACTIVITY.getValue())
                            .setForecastTotalAmount(forecastTotalAmount)
                            .setForecastRealPayAmount(forecastRealPayAmount)
                            .setForecastDiscountAmount(forecastDiscountAmount);
                    orderGoodsList.add(orderGoodsDTO);
                    orderForecastTotalAmount[0] = orderForecastTotalAmount[0].add(forecastTotalAmount);
                    orderForecastRealPayAmount[0] = orderForecastRealPayAmount[0].add(forecastRealPayAmount);
                    orderForecastDiscountAmount[0] = orderForecastDiscountAmount[0].add(forecastDiscountAmount);
                }
            });
        }

        orderGoodsCheckDTO.setOrderGoodsList(orderGoodsList)
                .setDialogList(dialogList)
                .setOrderForecastTotalAmount(orderForecastTotalAmount[0])
                .setOrderForecastRealPayAmount(orderForecastRealPayAmount[0])
                .setOrderForecastDiscountAmount(orderForecastDiscountAmount[0]);

        return orderGoodsCheckDTO;
    }

    @Transactional(rollbackFor = Exception.class)
    OrderDataSaveDTO orderDataSave(OrderCreateParam orderCreateParam, OrderGoodsCheckDTO orderGoodsCheckDTO) {
        UserDTO userDTO = ShiroUtil.getUser();
        //生成订单号
        String orderNo = StringUtil.generateDataUniqueCode();

        List<OrderGoodsEntity> orderGoodsEntityList = new ArrayList<>();
        List<AreaGoodsInfoEntity> areaGoodsInfoEntityList = new ArrayList<>();
        List<ActivityGoodsInfoEntity> activityGoodsInfoEntityList = new ArrayList<>();
        //添加订单商品
        orderGoodsCheckDTO.getOrderGoodsList().forEach(orderGoods -> {
            OrderGoodsEntity orderGoodsEntity = BeanUtil.copyProperties(orderGoods, OrderGoodsEntity.class);
            orderGoodsEntity.setOrderNo(orderNo)
                    .setStoreInfoCode(orderCreateParam.getStoreInfoCode());
            //查询出商品，减库存用
            String goodsInfoCode; //商品模板的code
            if (GoodsTypeEnum.ACTIVITY.getValue().equals(orderGoodsEntity.getGoodsType())) {
                ActivityGoodsInfoEntity activityGoodsInfoEntity = activityGoodsInfoDao.lambdaQuery()
                        .eq(ActivityGoodsInfoEntity::getActivityGoodsInfoCode, orderGoodsEntity.getGoodsInfoCode())
                        .last("for update")
                        .one();
                activityGoodsInfoEntity.setStock(activityGoodsInfoEntity.getStock() - orderGoodsEntity.getGoodsNum())
                        .setActualSales(activityGoodsInfoEntity.getActualSales() + orderGoodsEntity.getGoodsNum())
                        .setUpdateTime(new Date());
                if (activityGoodsInfoEntity.getSales() >= 0) {
                    activityGoodsInfoEntity.setSales(activityGoodsInfoEntity.getSales() + orderGoodsEntity.getGoodsNum());
                }
                activityGoodsInfoEntityList.add(activityGoodsInfoEntity);
                goodsInfoCode = activityGoodsInfoEntity.getGoodsInfoCode();
            } else {
                AreaGoodsInfoEntity areaGoodsInfoEntity = areaGoodsInfoDao.lambdaQuery()
                        .eq(AreaGoodsInfoEntity::getAreaGoodsInfoCode, orderGoodsEntity.getGoodsInfoCode())
                        .last("for update")
                        .one();
                areaGoodsInfoEntity.setStock(areaGoodsInfoEntity.getStock() - orderGoodsEntity.getGoodsNum())
                        .setActualSales(areaGoodsInfoEntity.getActualSales() + orderGoodsEntity.getGoodsNum())
                        .setUpdateTime(new Date());
                if (areaGoodsInfoEntity.getSales() >= 0) {
                    areaGoodsInfoEntity.setSales(areaGoodsInfoEntity.getSales() + orderGoodsEntity.getGoodsNum());
                }
                areaGoodsInfoEntityList.add(areaGoodsInfoEntity);
                goodsInfoCode = areaGoodsInfoEntity.getGoodsInfoCode();
            }
            orderGoodsEntity.setGoodsTempCode(goodsInfoCode);
            orderGoodsEntityList.add(orderGoodsEntity);
            //商品模板表减库存 + 销量
            GoodsInfoEntity goodsInfoEntity = goodsInfoDao.lambdaQuery()
                    .eq(GoodsInfoEntity::getGoodsInfoCode, goodsInfoCode)
                    .last("for update")
                    .one();
            goodsInfoEntity.setStock(goodsInfoEntity.getStock() - orderGoodsEntity.getGoodsNum())
                    .setActualSales(goodsInfoEntity.getActualSales() + orderGoodsEntity.getGoodsNum())
                    .setUpdateTime(new Date());
            if (goodsInfoEntity.getSales() >= 0) {
                goodsInfoEntity.setSales(goodsInfoEntity.getSales() + orderGoodsEntity.getGoodsNum());
            }
            goodsInfoDao.updateById(goodsInfoEntity);
        });
        orderGoodsDao.saveBatch(orderGoodsEntityList);
        if (activityGoodsInfoEntityList.size() > 0) {
            activityGoodsInfoDao.updateBatchById(activityGoodsInfoEntityList);
        }
        if (areaGoodsInfoEntityList.size() > 0) {
            areaGoodsInfoDao.updateBatchById(areaGoodsInfoEntityList);
        }

        //计算运费
        BigDecimal freight = calculateFreight(orderGoodsCheckDTO.getOrderForecastRealPayAmount());
        //已支付的预付实际总金额
        BigDecimal realPayAmount = orderInfoMapper.sumTodayOrderTotalRealPayAmount(orderCreateParam.getStoreInfoCode());
        //如果今天有已支付运费的订单，说明肯定付过运费了，那后面的订单就不用付运费了
        if (realPayAmount.compareTo(BigDecimal.ZERO) > 0) {
            freight = BigDecimal.ZERO;
        }

        //添加订单
        OrderInfoEntity orderInfoEntity = new OrderInfoEntity();
        orderInfoEntity.setOrderNo(orderNo)
                .setMerchantInfoCode(userDTO.getUserInfoCode())
                .setStoreInfoCode(orderCreateParam.getStoreInfoCode())
                .setOrderAmount(orderGoodsCheckDTO.getOrderForecastTotalAmount())
                .setDiscountAmount(orderGoodsCheckDTO.getOrderForecastDiscountAmount())
                .setRealPayAmount(orderGoodsCheckDTO.getOrderForecastRealPayAmount())
                .setNeedFreightAmount(freight)
                .setPayType(PayTypeEnum.OFFLINE.getValue())
                .setRemark(orderCreateParam.getRemark());
        log.info("orderInfoEntity1="+orderInfoEntity);
        BigDecimal needTheRealPayAmount = (orderInfoEntity.getOrderAmount().multiply(new BigDecimal(payrate))).add(freight);
        //预先支付的金额 = 总的金额*预先支付比率+运费金额
        orderInfoEntity.setNeedForePayAmount(needTheRealPayAmount);
        log.info("orderInfoEntity2="+orderInfoEntity);
        log.info("needTheRealPayAmount="+needTheRealPayAmount);

        //if (freight.compareTo(BigDecimal.ZERO) == 0) {
        if (needTheRealPayAmount.compareTo(BigDecimal.ZERO) == 0) {
            orderInfoEntity.setStatus(OrderInfoStatusEnum.HAD_TO_PAY_FREIGHT.getValue());
        }
        orderInfoDao.save(orderInfoEntity);

        OrderDataSaveDTO orderDataSaveDTO = new OrderDataSaveDTO();
        //修改下面代码，设置status
        orderDataSaveDTO.setOrderNo(orderInfoEntity.getOrderNo()).setStatus(orderInfoEntity.getStatus());
        log.info("orderDataSaveDTO="+orderDataSaveDTO);
        //在另外一个地方读支付金额。
        return orderDataSaveDTO;
    }

    /**
     * 计算运费
     * @param forecastTotalAmount 预计实付金额
     * @return
     */
    @Override
    public BigDecimal calculateFreight(BigDecimal forecastTotalAmount) {
        final BigDecimal[] accruingAmount = {BigDecimal.ZERO};
        //获取模板列表
        List<FreightTemplateEntity> freightTemplateEntityList = freightTemplateDao.lambdaQuery()
                .orderByAsc(FreightTemplateEntity::getRulePriority)
                .list();
        AtomicBoolean setUp = new AtomicBoolean(true);
        for (FreightTemplateEntity temp: freightTemplateEntityList) {
            //上限
            if (temp.getAccruingAmountsCeiling().compareTo(Convert.toBigDecimal(-1)) != 0) {
                if (FreightTemplateConditionEnum.XIAOYU.getValue().equals(temp.getCeilingCondition())) {
                    //如果订单总金额 >= 累计金额上限 不成立
                    if (forecastTotalAmount.compareTo(temp.getAccruingAmountsCeiling()) >= 0) {
                        setUp.set(false);
                    }
                } else if (FreightTemplateConditionEnum.XIAOYU_DENGYU.getValue().equals(temp.getCeilingCondition())) {
                    //如果订单总金额 > 累计金额上限 不成立
                    if (forecastTotalAmount.compareTo(temp.getAccruingAmountsCeiling()) > 0) {
                        setUp.set(false);
                    }
                }
            }
            //下限
            if (temp.getAccruingAmountsFloor().compareTo(Convert.toBigDecimal(-1)) != 0) {
                if (FreightTemplateConditionEnum.DAYU.getValue().equals(temp.getFloorCondition())) {
                    //如果订单总金额 <= 累计金额下限 不成立
                    if (forecastTotalAmount.compareTo(temp.getAccruingAmountsFloor()) <= 0) {
                        setUp.set(false);
                    }
                } else if (FreightTemplateConditionEnum.DAYU_DENGYU.getValue().equals(temp.getFloorCondition())) {
                    //如果订单总金额 < 累计金额下限 不成立
                    if (forecastTotalAmount.compareTo(temp.getAccruingAmountsFloor()) < 0) {
                        setUp.set(false);
                    }
                }
            }
            if (setUp.get()) {
                accruingAmount[0] = temp.getFreight();
                break;
            }
            setUp.set(true);
        }

        return accruingAmount[0];
    }

    @Override
    public RedDotDTO redDot() {
        UserDTO userDTO = ShiroUtil.getUser();

        //待配送红点
        Integer count = orderInfoDao.lambdaQuery()
                .eq(OrderInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .eq(OrderInfoEntity::getStatus, OrderInfoStatusEnum.HAD_CUT_SHEET.getValue())
                .count();

        //待收货红点
        Integer count1 = orderInfoDao.lambdaQuery()
                .eq(OrderInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .eq(OrderInfoEntity::getStatus, OrderInfoStatusEnum.TO_BE_SERVED.getValue())
                .count();

        RedDotDTO redDotDTO = new RedDotDTO();
        redDotDTO.setForShipping(count)
                .setToBeServed(count1);

        return redDotDTO;
    }
    /**
     * 判断哪些商品不满足条件
     * @param goodsType 商品类型
     * @param shoppingCartGoodsDTO 购物车商品数据
     * @param detail 库里商品数据
     * @return
     */
    private String judgeGoodsMeet(String goodsType, ShoppingCartGoodsDTO shoppingCartGoodsDTO, ShoppingCartRefreshGoodsDetailDTO detail) {
        if (StatusEnum.FREEZE.getValue().equals(detail.getStatus())
                || IsDeleteEnum.DELETE.getValue().equals(detail.getIsDelete())) {
            return detail.getGoodsName() + " 商品已下架";
        }
        if (GoodsTypeEnum.ACTIVITY.getValue().equals(goodsType)) {
            if (DateUtil.compare(detail.getEndTime(), new Date()) < 0) {
                return detail.getGoodsName() + "商品已过期";
            }
        }
        if (shoppingCartGoodsDTO.getGoodsNum() > detail.getStock()) {
            return detail.getGoodsName() + " 商品库存不足";
        }

        return null;
    }

    private ShoppingCartGoodsDTO findShoppingCartAreaGoodsDTO(List<ShoppingCartGoodsDTO> shoppingCartGoodsDTO, ShoppingCartRefreshAreaGoodsDTO goods) {
        Optional<ShoppingCartGoodsDTO> first = shoppingCartGoodsDTO.stream()
                .filter(cart -> cart.getGoodsInfoCode().equals(goods.getGoodsInfoCode()))
                .findFirst();

        return first.orElse(null);
    }

    private ShoppingCartGoodsDTO findShoppingCartActivityGoodsDTO(List<ShoppingCartGoodsDTO> shoppingCartGoodsDTO, ShoppingCartRefreshActivityGoodsDTO goods) {
        Optional<ShoppingCartGoodsDTO> first = shoppingCartGoodsDTO.stream()
                .filter(cart -> cart.getGoodsInfoCode().equals(goods.getGoodsInfoCode()))
                .findFirst();

        return first.orElse(null);
    }

    /**
     * 检查用户是否有已审核通过的B2B门店
     * @param userDTO 用户信息
     * @return true=B2B订单, false=普通订单
     */
    private boolean checkUserB2bStore(UserDTO userDTO) {
        try {
            // 查询用户是否有已审核通过的门店
            long count = storeInfoDao.lambdaQuery()
                    .eq(StoreInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                    .eq(StoreInfoEntity::getAuditStatus, 2) // 2=审核通过
                    .eq(StoreInfoEntity::getStatus, 1) // 1=已上线
                    .count();
            
            boolean isB2b = count > 0;
            log.info("用户 {} 的B2B门店检查结果: {}, 门店数量: {}", 
                    userDTO.getUserInfoCode(), isB2b, count);
            return isB2b;
        } catch (Exception e) {
            log.error("检查用户B2B门店异常，默认使用普通支付", e);
            return false;
        }
    }

    @Override
    public void updateB2bPaySuccess(String orderNo) {
        log.info("【B2B支付成功】开始更新订单状态, 订单号: {}", orderNo);
        
        // 查询订单
        OrderInfoEntity orderInfoEntity = orderInfoDao.lambdaQuery()
                .eq(OrderInfoEntity::getOrderNo, orderNo)
                .one();
        
        if (ObjectUtil.isNull(orderInfoEntity)) {
            log.error("【B2B支付成功】订单不存在: {}", orderNo);
            throw new BizException("订单不存在");
        }
        
        // 检查订单状态（必须是待支付状态）
        if (!orderInfoEntity.getStatus().equals(OrderInfoStatusEnum.TO_PAY_FREIGHT.getValue())) {
            log.warn("【B2B支付成功】订单状态不正确, 当前状态: {}, 订单号: {}", 
                    orderInfoEntity.getStatus(), orderNo);
            throw new BizException("订单状态不正确");
        }
        
        // 更新订单状态为已支付
        orderInfoEntity.setStatus(OrderInfoStatusEnum.HAD_TO_PAY_FREIGHT.getValue())
                .setUpdateTime(new Date());
        orderInfoDao.updateById(orderInfoEntity);
        
        log.info("✅ 【B2B支付成功】订单状态已更新为已支付, 订单号: {}", orderNo);
    }
}
