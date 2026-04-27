package com.baqiandou.fruit.common.platform.weixin.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.baqiandou.fruit.common.enumm.Channel;
import com.baqiandou.fruit.common.platform.Pay;
import com.baqiandou.fruit.common.platform.constant.PayConstant;
import com.baqiandou.fruit.common.platform.request.RefundRequest;
import com.baqiandou.fruit.common.platform.request.TransferRequest;
import com.baqiandou.fruit.common.platform.request.UnifiedTradeRequest;
import com.baqiandou.fruit.common.platform.response.PayResponse;
import com.baqiandou.fruit.common.platform.weixin.response.WxJsapiCustomSignature;
import com.baqiandou.fruit.common.util.LogUtil;
import com.baqiandou.fruit.common.util.StringUtil;
import com.github.binarywang.wxpay.bean.entpay.EntPayRequest;
import com.github.binarywang.wxpay.bean.entpay.EntPayResult;
import com.github.binarywang.wxpay.bean.request.WxPayRefundRequest;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderRequest;
import com.github.binarywang.wxpay.bean.result.WxPayRefundResult;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderResult;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import me.chanjar.weixin.common.util.RandomUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author surjur
 */
@Slf4j
@Component
public class WeixinPay implements Pay {

    private final static String SUCCESS_VALUE = "SUCCESS";

    private final static String SPRING_ACTIVE_LOCAL = "local";

    private final static String SPRING_ACTIVE_PROD = "prod";

    @Value("${spring.profiles.active}")
    private String springActive;

    @Value("${wx.pay.app-id}")
    private String appId;

    @Value("${wx.mp.mp-config.app-id}")
    private String mpAppId;

    /**
     * 微信B2B支付AppKey（用于B2B门店支付签名）
     */
    @Value("${wx.pay.b2b-app-key}")
    private String b2bAppKey;

    /**
     * 运费支付回调地址
     */
    @Value("${wx.pay.notify-url}")
    private String notifyUrl;

    /**
     * 退款回调地址
     */
    @Value("${wx.pay.refund-notify-url}")
    private String refundNotifyUrl;

    @Resource
    private WxPayService wxPayService;

    @Autowired
    private LogUtil logUtil;


    @Override
    public PayResponse unifiedTrade(UnifiedTradeRequest unifiedTradeRequest) {
        // ⭐ 打印支付请求开始日志
        log.info("========== 【微信支付统一下单开始】 ==========");
        log.info("【订单信息】");
        log.info("订单号: {}", unifiedTradeRequest.getOrderNo());
        log.info("订单金额: {} 元", unifiedTradeRequest.getAmount());
        log.info("商品描述: {}", unifiedTradeRequest.getBody());
        log.info("客户端IP: {}", unifiedTradeRequest.getClientIp());
        log.info("第三方账号ID: {}", unifiedTradeRequest.getThirdAccountId());
        log.info("支付平台: {}", unifiedTradeRequest.getPlatform());
        
        // ⭐ 判断支付类型
        boolean isB2bOrder = unifiedTradeRequest.getIsB2bOrder() != null && unifiedTradeRequest.getIsB2bOrder();
        log.info("【支付类型】: {}", isB2bOrder ? "⭐ B2B门店支付" : "普通支付");
        WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
        request.setBody(unifiedTradeRequest.getBody())
            .setOutTradeNo(unifiedTradeRequest.getOrderNo())
            .setTotalFee(Convert.toInt(unifiedTradeRequest.getAmount().multiply(Convert.toBigDecimal(100))))
            .setSpbillCreateIp(unifiedTradeRequest.getClientIp())
            .setSignType(WxPayConstants.SignType.MD5);  // 强制指定签名类型为MD5
        if(StrUtil.isNotEmpty(unifiedTradeRequest.getTradeType())) {
            request.setTradeType(unifiedTradeRequest.getTradeType());
        } else {
            request.setTradeType(WxPayConstants.TradeType.JSAPI);
        }
        if (request.getTradeType().equals(WxPayConstants.TradeType.NATIVE)) {
            request.setProductId(unifiedTradeRequest.getBody());
        } else if (request.getTradeType().equals(WxPayConstants.TradeType.JSAPI)) {
            request.setOpenid(unifiedTradeRequest.getThirdAccountId());
        }
        if (StrUtil.isEmpty(unifiedTradeRequest.getNotifyUrl())) {
            request.setNotifyUrl(notifyUrl);
        } else {
            request.setNotifyUrl(unifiedTradeRequest.getNotifyUrl());
        }

        if (!SPRING_ACTIVE_PROD.equals(springActive)) {
            request.setTotalFee(1);
            log.info("【测试环境】金额调整为1分");
        }
        
        log.info("【请求参数详情】");
        log.info("body(商品描述): {}", request.getBody());
        log.info("outTradeNo(商户订单号): {}", request.getOutTradeNo());
        log.info("totalFee(订单金额/分): {}", request.getTotalFee());
        log.info("spbillCreateIp(终端IP): {}", request.getSpbillCreateIp());
        log.info("tradeType(交易类型): {}", request.getTradeType());
        log.info("openid(用户openid): {}", request.getOpenid());
        log.info("notifyUrl(回调地址): {}", request.getNotifyUrl());
        log.info("signType(签名类型): {}", request.getSignType());
        PayResponse payResponse = new PayResponse();
        WxPayUnifiedOrderResult wxPayUnifiedOrderResult;
        try {
            if (Channel.WECHAT_PUBLIC_ACCOUNT.getValue().equals(unifiedTradeRequest.getPlatform())) {
                wxPayService.getConfig().setAppId(mpAppId);
                log.info("使用公众号AppId: {}", mpAppId);
            }
            
            // 打印签名前的完整信息，用于调试
            log.info("【签名前配置信息】");
            log.info("appId: {}", wxPayService.getConfig().getAppId());
            log.info("mchId: {}", wxPayService.getConfig().getMchId());
            log.info("mchKey: {}", wxPayService.getConfig().getMchKey() != null ? "****" : "null");
            System.out.println("\n========== 【微信支付签名调试信息】 ==========");
            System.out.println("【签名前参数】");
            System.out.println("appId: " + wxPayService.getConfig().getAppId());
            System.out.println("mchId: " + wxPayService.getConfig().getMchId());
            System.out.println("mchKey: " + wxPayService.getConfig().getMchKey());
            System.out.println("body: " + request.getBody());
            System.out.println("outTradeNo: " + request.getOutTradeNo());
            System.out.println("totalFee: " + request.getTotalFee());
            System.out.println("spbillCreateIp: " + request.getSpbillCreateIp());
            System.out.println("tradeType: " + request.getTradeType());
            System.out.println("signType: " + request.getSignType());
            System.out.println("openid: " + request.getOpenid());
            System.out.println("notifyUrl: " + request.getNotifyUrl());
            
            request.checkAndSign(wxPayService.getConfig());
            
            // 打印签名后的信息
            log.info("【签名后信息】");
            log.info("sign(签名): {}", request.getSign());
            log.info("nonceStr(随机字符串): {}", request.getNonceStr());
            System.out.println("\n【签名后参数】");
            System.out.println("sign: " + request.getSign());
            System.out.println("nonceStr: " + request.getNonceStr());
            
            // 使用SDK的方式重新计算签名，验证是否一致
            java.util.Map<String, String> signParams = new java.util.HashMap<>();
            signParams.put("appid", wxPayService.getConfig().getAppId());
            signParams.put("body", request.getBody());
            signParams.put("mch_id", wxPayService.getConfig().getMchId());
            signParams.put("nonce_str", request.getNonceStr());
            signParams.put("notify_url", request.getNotifyUrl());
            signParams.put("openid", request.getOpenid());
            signParams.put("out_trade_no", request.getOutTradeNo());
            signParams.put("sign_type", request.getSignType());
            signParams.put("spbill_create_ip", request.getSpbillCreateIp());
            signParams.put("total_fee", String.valueOf(request.getTotalFee()));
            signParams.put("trade_type", request.getTradeType());
            
            String calculatedSign = SignUtils.createSign(signParams, WxPayConstants.SignType.MD5,
                    wxPayService.getConfig().getMchKey(), new String[0]);
            
            log.info("【SDK签名验证】");
            log.info("SDK计算的签名: {}", calculatedSign);
            log.info("request中的签名: {}", request.getSign());
            if (calculatedSign.equals(request.getSign())) {
                log.info("✅ 两次签名一致");
            } else {
                log.error("❌ 两次签名不一致！");
            }
            
            // 打印完整的签名字符串（用于验证）
            log.info("【完整签名字符串】");
            String signString = "appid=" + wxPayService.getConfig().getAppId() 
                + "&body=" + request.getBody()
                + "&mch_id=" + wxPayService.getConfig().getMchId()
                + "&nonce_str=" + request.getNonceStr()
                + "&notify_url=" + request.getNotifyUrl()
                + "&openid=" + request.getOpenid()
                + "&out_trade_no=" + request.getOutTradeNo()
                + "&sign_type=" + request.getSignType()
                + "&spbill_create_ip=" + request.getSpbillCreateIp()
                + "&total_fee=" + request.getTotalFee()
                + "&trade_type=" + request.getTradeType()
                + "&key=" + wxPayService.getConfig().getMchKey();
            log.info("签名字符串: {}", signString);
            
            // ⭐ 调用微信统一下单接口
            log.info("【调用微信统一下单接口】");
            long startTime = System.currentTimeMillis();
            wxPayUnifiedOrderResult = wxPayService.unifiedOrder(request);
            long endTime = System.currentTimeMillis();
            log.info("微信接口响应时间: {} ms", endTime - startTime);
            
            payResponse.setCode(wxPayUnifiedOrderResult.getReturnCode())
                    .setMsg(wxPayUnifiedOrderResult.getReturnMsg());
            
            log.info("【微信返回结果】");
            log.info("return_code: {}", wxPayUnifiedOrderResult.getReturnCode());
            log.info("return_msg: {}", wxPayUnifiedOrderResult.getReturnMsg());
            if (wxPayUnifiedOrderResult.getReturnCode().equals(PayConstant.SUCCESS_CODE_VALUE)) {
                if (wxPayUnifiedOrderResult.getResultCode().equals(PayConstant.SUCCESS_CODE_VALUE)) {
                    payResponse.setCode(PayConstant.SUCCESS_NUM_VALUE)
                            .setSubMsg(wxPayUnifiedOrderResult.getReturnMsg())
                            .setSubCode(wxPayUnifiedOrderResult.getResultCode());
                    log.info("✅ 统一下单成功");
                } else {
                    payResponse.setSubCode(wxPayUnifiedOrderResult.getErrCode())
                            .setSubMsg(wxPayUnifiedOrderResult.getErrCodeDes());
                    log.error("❌ 统一下单失败 - 业务错误");
                    log.error("err_code: {}", wxPayUnifiedOrderResult.getErrCode());
                    log.error("err_code_des: {}", wxPayUnifiedOrderResult.getErrCodeDes());
                    logUtil.sendCustomLog("WeixinPay.unifiedTrade", unifiedTradeRequest, payResponse, null);
                    log.info("========== 【微信支付统一下单结束 - 失败】 ==========");
                    return payResponse;
                }
            }
        } catch (WxPayException e) {
            payResponse.setCode(e.getReturnCode())
                    .setMsg(e.getReturnMsg())
                    .setSubCode(e.getErrCode())
                    .setSubMsg(e.getErrCodeDes());
            log.error("❌ 统一下单失败 - 微信异常");
            log.error("异常类型: WxPayException");
            log.error("return_code: {}", e.getReturnCode());
            log.error("return_msg: {}", e.getReturnMsg());
            log.error("err_code: {}", e.getErrCode());
            log.error("err_code_des: {}", e.getErrCodeDes());
            log.error("异常堆栈: ", e);
            logUtil.sendCustomLog("WeixinPay.unifiedTrade.WxPayException", unifiedTradeRequest, payResponse, e);
            log.info("========== 【微信支付统一下单结束 - 异常】 ==========");
            return payResponse;
        } catch (Exception e) {
            payResponse.setCode(PayConstant.FAIL_NUM_VALUE)
                    .setMsg(e.getMessage());
            log.error("❌ 统一下单失败 - 系统异常");
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常信息: {}", e.getMessage());
            log.error("异常堆栈: ", e);
            logUtil.sendCustomLog("WeixinPay.unifiedTrade.Exception", unifiedTradeRequest, payResponse, e);
            log.info("========== 【微信支付统一下单结束 - 异常】 ==========");
            return payResponse;
        }

        //jsapi参数
        if (payResponse.getSubCode().equals(SUCCESS_VALUE)) {
            Long timestamp = System.currentTimeMillis() / 1000;
            String randomStr = RandomUtils.getRandomStr();
            WxJsapiCustomSignature wxJsapiCustomSignature = new WxJsapiCustomSignature();
            wxJsapiCustomSignature.setTimestamp(timestamp);
            wxJsapiCustomSignature.setNonceStr(randomStr);
            wxJsapiCustomSignature.setSignType(WxPayConstants.SignType.MD5);
            wxJsapiCustomSignature.setPkg("prepay_id=" + wxPayUnifiedOrderResult.getPrepayId());
            Map<String, String> signMap = new HashMap<>(3);
            signMap.put("appId", appId);
            signMap.put("timeStamp", String.valueOf(timestamp));
            signMap.put("nonceStr", randomStr);
            signMap.put("package", wxJsapiCustomSignature.getPkg());
            signMap.put("signType", WxPayConstants.SignType.MD5);
            
            // 判断是否为B2B订单，使用不同的AppKey签名
            String signKey = isB2bOrder ? b2bAppKey : wxPayService.getConfig().getMchKey();
            
            log.info("【JSAPI支付参数生成】");
            log.info("是否为B2B订单: {}", isB2bOrder);
            log.info("签名Key类型: {}", isB2bOrder ? "B2B-AppKey" : "MchKey");
            log.info("appId: {}", appId);
            log.info("timeStamp: {}", timestamp);
            log.info("nonceStr: {}", randomStr);
            log.info("package: {}", wxJsapiCustomSignature.getPkg());
            log.info("signType: {}", WxPayConstants.SignType.MD5);
            
            wxJsapiCustomSignature.setPaySign(SignUtils.createSign(signMap, WxPayConstants.SignType.MD5,
                    signKey, new String[0]));
            payResponse.setWxJsapiCustomSignature(wxJsapiCustomSignature);
            payResponse.setCodeUrl(wxPayUnifiedOrderResult.getCodeURL());
            
            // 设置B2B订单标识
            payResponse.setIsB2bOrder(isB2bOrder);
            
            log.info("【JSAPI支付参数】");
            log.info("paySign: {}", wxJsapiCustomSignature.getPaySign());
            log.info("prepayId: {}", wxPayUnifiedOrderResult.getPrepayId());
            log.info("⭐ 支付类型: {}", isB2bOrder ? "B2B门店支付" : "普通支付");
            
            log.info("========== 【微信支付统一下单成功】 ==========");
        }

        return payResponse;
    }

    @Override
    public PayResponse refund(RefundRequest refundRequest) {
        // ⭐ 打印退款请求开始日志
        log.info("========== 【微信退款开始】 ==========");
        log.info("【退款信息】");
        log.info("订单号: {}", refundRequest.getOrderNo());
        log.info("订单金额: {} 元", refundRequest.getOrderAmount());
        log.info("退款金额: {} 元", refundRequest.getAmount());
        log.info("退款回调地址: {}", refundRequest.getRefundNotifyUrl());
        
        WxPayRefundRequest wxPayRefundRequest = new WxPayRefundRequest();
        wxPayRefundRequest.setOutTradeNo(refundRequest.getOrderNo())
                .setOutRefundNo(StringUtil.generateDataUniqueCode())
                .setTotalFee(Convert.toInt(refundRequest.getOrderAmount().multiply(Convert.toBigDecimal(100))))
                .setRefundFee(Convert.toInt(refundRequest.getAmount().multiply(Convert.toBigDecimal(100))));
        if (StrUtil.isNotEmpty(refundRequest.getRefundNotifyUrl())) {
            wxPayRefundRequest.setNotifyUrl(refundRequest.getRefundNotifyUrl());
        } else {
            wxPayRefundRequest.setNotifyUrl(refundNotifyUrl);
        }
        if (!SPRING_ACTIVE_PROD.equals(springActive)) {
            wxPayRefundRequest.setTotalFee(1).setRefundFee(1);
            log.info("【测试环境】金额调整为1分");
        }
        
        log.info("【退款请求参数】");
        log.info("outTradeNo(商户订单号): {}", wxPayRefundRequest.getOutTradeNo());
        log.info("outRefundNo(退款单号): {}", wxPayRefundRequest.getOutRefundNo());
        log.info("totalFee(订单金额/分): {}", wxPayRefundRequest.getTotalFee());
        log.info("refundFee(退款金额/分): {}", wxPayRefundRequest.getRefundFee());
        log.info("notifyUrl(回调地址): {}", wxPayRefundRequest.getNotifyUrl());
        
        PayResponse payResponse = new PayResponse();
        try {
            long startTime = System.currentTimeMillis();
            WxPayRefundResult wxPayRefundResult = wxPayService.refund(wxPayRefundRequest);
            long endTime = System.currentTimeMillis();
            
            log.info("【微信退款返回】");
            log.info("响应时间: {} ms", endTime - startTime);
            log.info("return_code: {}", wxPayRefundResult.getReturnCode());
            log.info("return_msg: {}", wxPayRefundResult.getReturnMsg());
            log.info("result_code: {}", wxPayRefundResult.getResultCode());
            
            if (SUCCESS_VALUE.equals(wxPayRefundResult.getReturnCode()) && SUCCESS_VALUE.equals(wxPayRefundResult.getResultCode())) {
                payResponse.setCode(PayConstant.SUCCESS_NUM_VALUE);
                log.info("✅ 退款成功");
            } else {
                payResponse.setCode(wxPayRefundResult.getErrCode()).setMsg(wxPayRefundResult.getErrCodeDes());
                log.error("❌ 退款失败");
                log.error("err_code: {}", wxPayRefundResult.getErrCode());
                log.error("err_code_des: {}", wxPayRefundResult.getErrCodeDes());
                logUtil.sendCustomLog("WeixinPay.refund", refundRequest, wxPayRefundResult, null);
            }
        } catch (WxPayException e) {
            log.error("❌ 退款失败 - 微信异常");
            log.error("err_code: {}", e.getErrCode());
            log.error("err_code_des: {}", e.getErrCodeDes());
            log.error("异常堆栈: ", e);
            payResponse.setCode(e.getErrCode()).setMsg(e.getErrCodeDes());
            logUtil.sendCustomLog("WeixinPay.refund.WxPayException", refundRequest, payResponse, e);
        } catch (Exception e) {
            log.error("❌ 退款失败 - 系统异常");
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常信息: {}", e.getMessage());
            log.error("异常堆栈: ", e);
            payResponse.setCode(PayConstant.FAIL_NUM_VALUE).setMsg(e.getMessage());
            logUtil.sendCustomLog("WeixinPay.refund.Exception", refundRequest, payResponse, e);
        }
        log.info("========== 【微信退款结束】 ==========");
        return payResponse;
    }

    @Override
    public PayResponse transfer(TransferRequest transferRequest) {
        PayResponse response = new PayResponse();
        EntPayRequest request = EntPayRequest.newBuilder()
                .mchAppid(transferRequest.getAppId())
                .partnerTradeNo(transferRequest.getOutBizNo())
                .amount(EntPayRequest.yuanToFen(Convert.toStr(transferRequest.getTransAmount())))
                .openid(transferRequest.getPayeeInfo().getIdentity())
                .description("奖励")
                .checkName(WxPayConstants.CheckNameOption.NO_CHECK)
                .spbillCreateIp("127.0.0.1")
                .build();
        try {
            EntPayResult result = wxPayService.getEntPayService().entPay(request);
            if (SUCCESS_VALUE.equals(result.getReturnCode()) && SUCCESS_VALUE.equals(result.getResultCode())) {
                response.setCode(PayConstant.SUCCESS_NUM_VALUE);
            } else {
                response.setCode(result.getErrCode()).setMsg(result.getErrCodeDes());
                logUtil.sendCustomLog("WeixinPay.transfer", transferRequest, response, null);
            }
        } catch (WxPayException e) {
            logUtil.sendCustomLog("WeixinPay.transfer.WxPayException", transferRequest, null, e);
            response.setCode(e.getErrCode()).setMsg(e.getErrCodeDes());
        } catch (Exception e) {
            logUtil.sendCustomLog("WeixinPay.transfer.exception", transferRequest, null, e);
            response.setCode(PayConstant.FAIL_NUM_VALUE).setMsg(e.getMessage());
        }

        return response;
    }
}
