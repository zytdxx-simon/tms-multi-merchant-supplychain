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

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author surjur
 */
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
        WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
        request.setBody(unifiedTradeRequest.getBody())
            .setOutTradeNo(unifiedTradeRequest.getOrderNo())
            .setTotalFee(Convert.toInt(unifiedTradeRequest.getAmount().multiply(Convert.toBigDecimal(100))))
            .setSpbillCreateIp(unifiedTradeRequest.getClientIp());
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
        }
        PayResponse payResponse = new PayResponse();
        WxPayUnifiedOrderResult wxPayUnifiedOrderResult;
        try {
            if (Channel.WECHAT_PUBLIC_ACCOUNT.getValue().equals(unifiedTradeRequest.getPlatform())) {
                wxPayService.getConfig().setAppId(mpAppId);
            }
            request.checkAndSign(wxPayService.getConfig());
            wxPayUnifiedOrderResult = wxPayService.unifiedOrder(request);
            payResponse.setCode(wxPayUnifiedOrderResult.getReturnCode())
                    .setMsg(wxPayUnifiedOrderResult.getReturnMsg());
            if (wxPayUnifiedOrderResult.getReturnCode().equals(PayConstant.SUCCESS_CODE_VALUE)) {
                if (wxPayUnifiedOrderResult.getResultCode().equals(PayConstant.SUCCESS_CODE_VALUE)) {
                    payResponse.setCode(PayConstant.SUCCESS_NUM_VALUE)
                            .setSubMsg(wxPayUnifiedOrderResult.getReturnMsg())
                            .setSubCode(wxPayUnifiedOrderResult.getResultCode());
                } else {
                    payResponse.setSubCode(wxPayUnifiedOrderResult.getErrCode())
                            .setSubMsg(wxPayUnifiedOrderResult.getErrCodeDes());
                    logUtil.sendCustomLog("WeixinPay.unifiedTrade", unifiedTradeRequest, payResponse, null);
                    return payResponse;
                }
            }
        } catch (WxPayException e) {
            payResponse.setCode(e.getReturnCode())
                    .setMsg(e.getReturnMsg())
                    .setSubCode(e.getErrCode())
                    .setSubMsg(e.getErrCodeDes());
            logUtil.sendCustomLog("WeixinPay.unifiedTrade.WxPayException", unifiedTradeRequest, payResponse, e);
            return payResponse;
        } catch (Exception e) {
            payResponse.setCode(PayConstant.FAIL_NUM_VALUE)
                    .setMsg(e.getMessage());
            logUtil.sendCustomLog("WeixinPay.unifiedTrade.Exception", unifiedTradeRequest, payResponse, e);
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
            wxJsapiCustomSignature.setPaySign(SignUtils.createSign(signMap, WxPayConstants.SignType.MD5,
                    wxPayService.getConfig().getMchKey(), new String[0]));
            payResponse.setWxJsapiCustomSignature(wxJsapiCustomSignature);
            payResponse.setCodeUrl(wxPayUnifiedOrderResult.getCodeURL());
        }

        return payResponse;
    }

    @Override
    public PayResponse refund(RefundRequest refundRequest) {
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
        }
        PayResponse payResponse = new PayResponse();
        try {
            WxPayRefundResult wxPayRefundResult = wxPayService.refund(wxPayRefundRequest);
            if (SUCCESS_VALUE.equals(wxPayRefundResult.getReturnCode()) && SUCCESS_VALUE.equals(wxPayRefundResult.getResultCode())) {
                payResponse.setCode(PayConstant.SUCCESS_NUM_VALUE);
            } else {
                payResponse.setCode(wxPayRefundResult.getErrCode()).setMsg(wxPayRefundResult.getErrCodeDes());
                logUtil.sendCustomLog("WeixinPay.refund", refundRequest, wxPayRefundResult, null);
            }
        } catch (WxPayException e) {
            payResponse.setCode(e.getErrCode()).setMsg(e.getErrCodeDes());
            logUtil.sendCustomLog("WeixinPay.refund.WxPayException", refundRequest, payResponse, e);
        } catch (Exception e) {
            payResponse.setCode(PayConstant.FAIL_NUM_VALUE).setMsg(e.getMessage());
            logUtil.sendCustomLog("WeixinPay.refund.Exception", refundRequest, payResponse, e);
        }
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
