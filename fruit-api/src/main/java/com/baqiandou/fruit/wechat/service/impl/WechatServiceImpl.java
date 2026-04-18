package com.baqiandou.fruit.wechat.service.impl;

import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baqiandou.fruit.common.db.dao.OrderInfoDao;
import com.baqiandou.fruit.common.db.dao.TallySheetDao;
import com.baqiandou.fruit.common.db.dao.UserThirdAccountInfoDao;
import com.baqiandou.fruit.common.db.entity.OrderInfoEntity;
import com.baqiandou.fruit.common.db.entity.TallySheetEntity;
import com.baqiandou.fruit.common.db.entity.UserThirdAccountInfoEntity;
import com.baqiandou.fruit.common.enumm.PayTypeEnum;
import com.baqiandou.fruit.common.enumm.redis.RedisKey;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.platform.PayFactory;
import com.baqiandou.fruit.common.platform.constant.PayConstant;
import com.baqiandou.fruit.common.platform.request.RefundRequest;
import com.baqiandou.fruit.common.platform.response.PayResponse;
import com.baqiandou.fruit.common.platform.weixin.WxPayV3ShoppingOrderService;
import com.baqiandou.fruit.common.platform.weixin.impl.DriverWxMaOauth2;
import com.baqiandou.fruit.common.platform.weixin.impl.WxMaOauth2;
import com.baqiandou.fruit.common.util.LogUtil;
import com.baqiandou.fruit.common.util.RedisUtil;
import com.baqiandou.fruit.order.enums.OrderInfoStatusEnum;
import com.baqiandou.fruit.order.enums.TallySheetRefundFreightAmountStatusEnum;
import com.baqiandou.fruit.order.enums.TallySheetStatusEnum;
import com.baqiandou.fruit.user.enums.UserTypeEnum;
import com.baqiandou.fruit.wechat.param.LoginParam;
import com.baqiandou.fruit.wechat.service.WechatService;
import com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyResult;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyResult;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

/**
 * 用户信息接口
 *
 * @author surjur
 */
@Slf4j
@Service
public class WechatServiceImpl implements WechatService {

    @Resource
    private WxMaOauth2 wxMaOauth2;

    @Resource
    private DriverWxMaOauth2 driverWxMaOauth2;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private UserThirdAccountInfoDao userThirdAccountInfoDao;

    @Resource
    private WxPayService wxPayService;

    @Resource
    private LogUtil logUtil;

    @Resource
    private OrderInfoDao orderInfoDao;

    @Resource
    private TallySheetDao tallySheetDao;

    @Resource
    private PayFactory payFactory;

    @Resource
    private WxPayV3ShoppingOrderService wxPayV3ShoppingOrderService;

    @Override
    public String login(LoginParam loginParam) {
        log.info("【WechatService.login】开始执行");
        log.info("code: {}", loginParam.getCode());
        log.info("userType: {}", loginParam.getUserType());
        
        WxMaJscode2SessionResult sessionData;
        try {
            if (UserTypeEnum.DRIVER.getValue().equals(loginParam.getUserType())) {
                log.info("使用司机端小程序配置");
                sessionData = driverWxMaOauth2.getSessionData(loginParam.getCode());
            } else {
                log.info("使用商户端小程序配置");
                sessionData = wxMaOauth2.getSessionData(loginParam.getCode());
            }
            
            log.info("获取sessionData成功");
            log.info("openid: {}", sessionData.getOpenid());
            log.info("sessionKey: {}", sessionData.getSessionKey() != null ? "****" : "null");
            log.info("unionid: {}", sessionData.getUnionid());
        } catch (Exception e) {
            log.error("获取sessionData失败", e);
            log.error("错误信息: {}", e.getMessage());
            throw new BizException("获取微信会话信息失败: " + e.getMessage());
        }
        
        //把session key 存入redis
        try {
            String redisKey = RedisKey.SESSION_KEY_PREFIX.getValue() + sessionData.getOpenid();
            log.info("存储sessionKey到Redis");
            log.info("Redis Key: {}", redisKey);
            
            redisUtil.set(
                    redisKey,
                    sessionData.getSessionKey(),
                    3600 * 24 * 30
            );
            log.info("sessionKey存储成功，过期时间: 30天");
        } catch (Exception e) {
            log.error("存储sessionKey到Redis失败", e);
            throw new BizException("存储会话信息失败: " + e.getMessage());
        }
        
        try {
            String channel = loginParam.userClientParam().getChannel();
            log.info("查询第三方账号绑定信息");
            log.info("openid: {}", sessionData.getOpenid());
            log.info("channel: {}", channel);
            
            UserThirdAccountInfoEntity userThirdAccountInfoEntity = userThirdAccountInfoDao.lambdaQuery()
                    .eq(UserThirdAccountInfoEntity::getThirdAccountUid, sessionData.getOpenid())
                    .eq(UserThirdAccountInfoEntity::getChannel, channel)
                    .one();
            
            if (ObjectUtil.isNull(userThirdAccountInfoEntity)) {
                log.info("未找到绑定信息，创建新的绑定记录");
                UserThirdAccountInfoEntity userThirdAccountInfoEntityInsert = new UserThirdAccountInfoEntity();
                userThirdAccountInfoEntityInsert.setThirdAccountUid(sessionData.getOpenid())
                        .setThirdAccountPlatformId(sessionData.getUnionid())
                        .setChannel(channel);
                userThirdAccountInfoDao.save(userThirdAccountInfoEntityInsert);
                log.info("绑定记录创建成功，thirdAccountId: {}", userThirdAccountInfoEntityInsert.getThirdAccountId());
            } else {
                log.info("已存在绑定记录，thirdAccountId: {}", userThirdAccountInfoEntity.getThirdAccountId());
            }
        } catch (Exception e) {
            log.error("处理第三方账号绑定失败", e);
            throw new BizException("处理账号绑定失败: " + e.getMessage());
        }

        log.info("【WechatService.login】执行完成，返回openid: {}", sessionData.getOpenid());
        return sessionData.getOpenid();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void notify(String notifyMessage) {
        WxPayOrderNotifyResult wxPayOrderNotifyResult = WxPayOrderNotifyResult.fromXML(notifyMessage);
        log.info("/wecaht/notify:" + BeanUtil.beanToMap(wxPayOrderNotifyResult).toString());

        //校验参数合法性
        try {
            wxPayOrderNotifyResult.checkResult(wxPayService, WxPayConstants.SignType.MD5, true);
        } catch (WxPayException e) {
            logUtil.sendCustomLog("WechatServiceImpl.notify.WxPayException", wxPayOrderNotifyResult, "", e);
            throw new BizException(e.getMessage());
        }

        //更新订单
        Optional<OrderInfoEntity> orderInfoOpt = orderInfoDao.lambdaQuery()
                .eq(OrderInfoEntity::getOrderNo, wxPayOrderNotifyResult.getOutTradeNo())
                .last("for update")
                .oneOpt();
        if (!orderInfoOpt.isPresent()) {
            throw new BizException("订单不存在");
        }

        //如果订单状态是取消状态，还有支付通知，可能在用户支付的时候，订单被定时脚本关闭了，那直接进行退款(轮询关闭超过10分钟未支付的订单)
        boolean cancelOrder = OrderInfoStatusEnum.CANCEL.getValue().equals(orderInfoOpt.get().getStatus());
//                && orderInfoOpt.get().getFreightAmount().compareTo(BigDecimal.ZERO) == 0
//                && orderInfoOpt.get().getRefundFreightAmount().compareTo(BigDecimal.ZERO) == 0;
        //如果订单的状态不是待支付运费状态、不是异常支付的状态
        if (!OrderInfoStatusEnum.TO_PAY_FREIGHT.getValue().equals(orderInfoOpt.get().getStatus()) || cancelOrder) {
            throw new BizException("订单状态不对");
        }

        //支付成功
        if (wxPayOrderNotifyResult.getReturnCode().equals(PayConstant.SUCCESS_CODE_VALUE) &&
                wxPayOrderNotifyResult.getResultCode().equals(PayConstant.SUCCESS_CODE_VALUE)) {
            if (OrderInfoStatusEnum.CANCEL.getValue().equals(orderInfoOpt.get().getStatus())) {
                RefundRequest refundRequest = new RefundRequest();
                refundRequest.setAmount(Convert.toBigDecimal(wxPayOrderNotifyResult.getTotalFee()).subtract(Convert.toBigDecimal(100)))
                        .setOrderAmount(orderInfoOpt.get().getNeedFreightAmount())
                        .setOrderNo(orderInfoOpt.get().getOrderNo());
                PayResponse refund = payFactory.getPayClient(PayTypeEnum.WECHAT).refund(refundRequest);
                if (!refund.getCode().equals(PayConstant.SUCCESS_NUM_VALUE)) {
                    redisUtil.hset(RedisKey.ORDER_REFUND_FAIL_BACKUP_LIST.getValue(), orderInfoOpt.get().getOrderNo()
                            , JSONUtil.toJsonStr(orderInfoOpt.get()));
                }
            } else {
                orderInfoDao.lambdaUpdate()
                        .eq(OrderInfoEntity::getOrderNo, wxPayOrderNotifyResult.getOutTradeNo())
                        .set(OrderInfoEntity::getOutTradeNo, wxPayOrderNotifyResult.getTransactionId())
                        .set(OrderInfoEntity::getStatus, OrderInfoStatusEnum.HAD_TO_PAY_FREIGHT.getValue())
                        .set(OrderInfoEntity::getFreightAmount, orderInfoOpt.get().getNeedFreightAmount())
                        .set(OrderInfoEntity::getPayTime, new Date())
                        .update();
                // 支付成功后异步上报发货信息（满足微信2025年强制接入要求，解除 banned 封禁）
                wxPayV3ShoppingOrderService.uploadShippingInfo(
                        wxPayOrderNotifyResult.getTransactionId(),
                        wxPayOrderNotifyResult.getOpenid(),
                        wxPayOrderNotifyResult.getOutTradeNo(),
                        "生鲜配送订单"
                );
            }
        } else {
            logUtil.sendCustomLog("WechatServiceImpl.notify.pay.fail", wxPayOrderNotifyResult, null, null);
        }
    }

    /*@Transactional(rollbackFor = Exception.class)
    @Override
    public void goodsNotify(String notifyMessage) {
        WxPayOrderNotifyResult wxPayOrderNotifyResult = WxPayOrderNotifyResult.fromXML(notifyMessage);
        log.info("/wecaht/goodsNotify:" + BeanUtil.beanToMap(wxPayOrderNotifyResult).toString());

        //校验参数合法性
        try {
            wxPayOrderNotifyResult.checkResult(wxPayService, WxPayConstants.SignType.MD5, true);
        } catch (WxPayException e) {
            logUtil.sendCustomLog("WechatServiceImpl.goodsNotify.WxPayException", wxPayOrderNotifyResult, "", e);
            throw new BizException(e.getMessage());
        }

        //更新订单
        Optional<TallySheetEntity> tallySheetOpt = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getDriverOrderNo, wxPayOrderNotifyResult.getOutTradeNo())
                .or()
                .eq(TallySheetEntity::getUserOrderNo, wxPayOrderNotifyResult.getOutTradeNo())
                .last("for update")
                .oneOpt();
        if (!tallySheetOpt.isPresent()) {
            throw new BizException("理货单不存在");
        }

        //如果理货理货单是已完结状态，就支付return
        if (TallySheetStatusEnum.COMPLETED.getValue().equals(tallySheetOpt.get().getStatus())) {
            return;
        }
        //如果订单的状态不是待支付货款状态
        if (!TallySheetStatusEnum.TO_MAKE_PAYMENT.getValue().equals(tallySheetOpt.get().getStatus())) {
            throw new BizException("理货单状态不对");
        }

        //支付成功
        if (wxPayOrderNotifyResult.getReturnCode().equals(PayConstant.SUCCESS_CODE_VALUE) &&
                wxPayOrderNotifyResult.getResultCode().equals(PayConstant.SUCCESS_CODE_VALUE)) {
            tallySheetDao.lambdaUpdate()
                    .eq(TallySheetEntity::getTallySheetCode, wxPayOrderNotifyResult.getOutTradeNo())
                    .set(TallySheetEntity::getOutTradeNo, wxPayOrderNotifyResult.getTransactionId())
                    .set(TallySheetEntity::getStatus, TallySheetStatusEnum.COMPLETED.getValue())
                    .set(TallySheetEntity::getCompleteTime, new Date())
                    .update();
            //订单也设置成已完成
            orderInfoDao.lambdaUpdate()
                    .eq(OrderInfoEntity::getTallySheetCode, tallySheetOpt.get().getTallySheetCode())
                    .set(OrderInfoEntity::getStatus, OrderInfoStatusEnum.COMPLETED.getValue())
                    .set(OrderInfoEntity::getCompleteTime, new Date())
                    .update();

        } else {
            logUtil.sendCustomLog("WechatServiceImpl.goodsNotify.pay.fail", wxPayOrderNotifyResult, null, null);
        }
    }*/

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void goodsNotify(String tally_sheet_code) {
        /*WxPayOrderNotifyResult wxPayOrderNotifyResult = WxPayOrderNotifyResult.fromXML(notifyMessage);
        log.info("/wecaht/goodsNotify2222:" + BeanUtil.beanToMap(wxPayOrderNotifyResult).toString());

        //校验参数合法性
        try {
            wxPayOrderNotifyResult.checkResult(wxPayService, WxPayConstants.SignType.MD5, true);
        } catch (WxPayException e) {
            logUtil.sendCustomLog("WechatServiceImpl.goodsNotify.WxPayException", wxPayOrderNotifyResult, "", e);
            throw new BizException(e.getMessage());
        }
*/
        log.info("/wecaht/goodsNotify2222:" + tally_sheet_code);
        //更新订单
        Optional<TallySheetEntity> tallySheetOpt = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, tally_sheet_code)
                .last("for update")
                .oneOpt();
        if (!tallySheetOpt.isPresent()) {
            throw new BizException("理货单不存在");
        }

        //如果理货理货单是已完结状态，就支付return
        if (TallySheetStatusEnum.COMPLETED.getValue().equals(tallySheetOpt.get().getStatus())) {
            return;
        }
        //如果订单的状态不是待支付货款状态
        if (!TallySheetStatusEnum.TO_MAKE_PAYMENT.getValue().equals(tallySheetOpt.get().getStatus())) {
            throw new BizException("理货单状态不对");
        }

        //直接更新
            tallySheetDao.lambdaUpdate()
                    .eq(TallySheetEntity::getTallySheetCode, tally_sheet_code)
                    .set(TallySheetEntity::getStatus, TallySheetStatusEnum.COMPLETED.getValue())
                    .set(TallySheetEntity::getCompleteTime, new Date())
                    .update();
            //订单也设置成已完成
            orderInfoDao.lambdaUpdate()
                    .eq(OrderInfoEntity::getTallySheetCode, tallySheetOpt.get().getTallySheetCode())
                    .set(OrderInfoEntity::getStatus, OrderInfoStatusEnum.COMPLETED.getValue())
                    .set(OrderInfoEntity::getCompleteTime, new Date())
                    .update();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refundNotify(String notifyMessage) {
        WxPayRefundNotifyResult wxPayRefundNotifyResult = null;
        try {
            wxPayRefundNotifyResult = WxPayRefundNotifyResult.fromXML(notifyMessage, wxPayService.getConfig().getMchKey());
            log.info("/wecaht/refundNotify:" + BeanUtil.beanToMap(wxPayRefundNotifyResult).toString());

            //校验参数合法性
//            wxPayRefundNotifyResult.checkResult(wxPayService, WxPayConstants.SignType.MD5, false);

            //查询订单
            OrderInfoEntity orderInfoEntity = orderInfoDao.lambdaQuery()
                    .eq(OrderInfoEntity::getOrderNo, wxPayRefundNotifyResult.getReqInfo().getOutTradeNo()).last("for update")
                    .one();
            if (ObjectUtil.isNull(orderInfoEntity)) {
                throw new BizException("订单不存在");
            }

            //异常取消订单的状态
            boolean cancelOrder = OrderInfoStatusEnum.CANCEL.getValue().equals(orderInfoEntity.getStatus())
                    && orderInfoEntity.getFreightAmount().compareTo(BigDecimal.ZERO) == 0
                    && orderInfoEntity.getRefundFreightAmount().compareTo(BigDecimal.ZERO) == 0;
            //如果订单的状态是待支付运费状态、已完成状态、不是异常订单的状态
            if (OrderInfoStatusEnum.TO_PAY_FREIGHT.getValue().equals(orderInfoEntity.getStatus())
                    && OrderInfoStatusEnum.COMPLETED.getValue().equals(orderInfoEntity.getStatus())
                    && !cancelOrder) {
                throw new BizException("订单状态不对");
            }

            //退款成功
            if (wxPayRefundNotifyResult.getReqInfo().getRefundStatus().equals(PayConstant.SUCCESS_CODE_VALUE)) {
                if (cancelOrder) {
                    orderInfoEntity.setRefundFreightAmount(orderInfoEntity.getNeedFreightAmount())
                            .setUpdateTime(new Date());
                } else {
                    BigDecimal refundAmount = Convert.toBigDecimal(wxPayRefundNotifyResult.getReqInfo().getRefundFee())
                            .divide(Convert.toBigDecimal(100));
                    orderInfoEntity.setRefundFreightAmount(orderInfoEntity.getRefundFreightAmount().add(refundAmount))
                            .setFreightAmount(orderInfoEntity.getFreightAmount().subtract(refundAmount))
                            .setUpdateTime(new Date())
                            .setStatus(OrderInfoStatusEnum.CANCEL.getValue());
                }
                orderInfoDao.updateById(orderInfoEntity);
            } else {
                logUtil.sendCustomLog("WechatServiceImpl.refundNotify.refund.fail", wxPayRefundNotifyResult, null, null);
            }
        } catch (WxPayException e) {
            logUtil.sendCustomLog("WechatServiceImpl.refundNotify.WxPayException", wxPayRefundNotifyResult, "", e);
            throw new BizException(e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void tallySheetRefundNotify(String notifyMessage) {
        WxPayRefundNotifyResult wxPayRefundNotifyResult = null;
        try {
            wxPayRefundNotifyResult = WxPayRefundNotifyResult.fromXML(notifyMessage, wxPayService.getConfig().getMchKey());
            log.info("/wecaht/tallySheetRefundNotify:" + BeanUtil.beanToMap(wxPayRefundNotifyResult).toString());

            //校验参数合法性
            wxPayRefundNotifyResult.checkResult(wxPayService, WxPayConstants.SignType.MD5, false);

            //查询订单
            OrderInfoEntity orderInfoEntity = orderInfoDao.lambdaQuery()
                    .eq(OrderInfoEntity::getOrderNo, wxPayRefundNotifyResult.getReqInfo().getOutTradeNo())
                    .one();
            if (ObjectUtil.isNull(orderInfoEntity)) {
                throw new BizException("订单不存在");
            }

            //退款成功
            if (wxPayRefundNotifyResult.getReqInfo().getRefundStatus().equals(PayConstant.SUCCESS_CODE_VALUE)) {
                BigDecimal refundAmount = Convert.toBigDecimal(wxPayRefundNotifyResult.getReqInfo().getRefundFee())
                        .divide(Convert.toBigDecimal(100));
                TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                        .eq(TallySheetEntity::getTallySheetCode, orderInfoEntity.getTallySheetCode())
                        .last("for update")
                        .one();
                if (!TallySheetStatusEnum.COMPLETED.getValue().equals(tallySheetEntity.getStatus())) {
                    throw new BizException("理货单状态不对，无法退款");
                }
                tallySheetEntity.setActualFreightAmount(tallySheetEntity.getActualFreightAmount().subtract(refundAmount))
                        .setRefundFreightAmount(refundAmount)
                        .setRefundFreightAmountStatus(TallySheetRefundFreightAmountStatusEnum.HAD_REFUND.getValue())
                        .setUpdateTime(new Date());
                tallySheetDao.updateById(tallySheetEntity);
            } else {
                logUtil.sendCustomLog("WechatServiceImpl.tallySheetRefundNotify.refund.fail", wxPayRefundNotifyResult, null, null);
            }
        } catch (WxPayException e) {
            logUtil.sendCustomLog("WechatServiceImpl.tallySheetRefundNotify.WxPayException", wxPayRefundNotifyResult, "", e);
            throw new BizException(e.getMessage());
        }
    }
}
