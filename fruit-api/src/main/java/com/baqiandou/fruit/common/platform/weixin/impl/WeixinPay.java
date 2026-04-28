package com.baqiandou.fruit.common.platform.weixin.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baqiandou.fruit.common.enumm.Channel;
import com.baqiandou.fruit.common.enumm.redis.RedisKey;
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
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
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
    
    @Value("${wx.pay.sandbox-b2b-app-key}")
    private String sandboxB2bAppKey;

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

    @Autowired
    private RedisTemplate<String, String> redisTemplate;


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
        log.info("支付类型: ⭐ B2B支付（无需统一下单）");
        
        PayResponse payResponse = new PayResponse();
        
        // B2B支付：直接生成signData和签名，无需调用微信统一下单接口
        try {
            // 构建 signData JSON（使用LinkedHashMap保证字段顺序）
            // 参考微信官方文档和社区成功案例，添加建议字段
            Map<String, Object> signDataMap = new java.util.LinkedHashMap<>();
            signDataMap.put("mchid", wxPayService.getConfig().getMchId());
            signDataMap.put("out_trade_no", unifiedTradeRequest.getOrderNo());
            
            // 注意：description建议使用英文，避免中文编码问题导致签名错误
            String description = unifiedTradeRequest.getBody();
            // 如果包含中文，使用英文替代（仅用于签名，实际商品名称可在product_info中保留）
            if (description != null && !description.matches("[\\x00-\\x7F]*")) {
                description = "B2B_ORDER_GOODS";
                log.info("【B2B支付】检测到中文描述，已替换为英文: {}", description);
            }
            signDataMap.put("description", description);
            
            // 金额信息（单位：分）
            Map<String, Object> amountMap = new java.util.LinkedHashMap<>();
            int orderAmount = unifiedTradeRequest.getAmount().multiply(new BigDecimal("100")).intValue();
            if (!SPRING_ACTIVE_PROD.equals(springActive)) {
                orderAmount = 1;
                log.info("【测试环境】金额调整为1分");
            }
            amountMap.put("order_amount", orderAmount);
            // 注意：部分成功案例中没有currency字段，但官方文档要求必须有，保留此字段
            amountMap.put("currency", "CNY");
            signDataMap.put("amount", amountMap);
            
            // 附加数据（建议添加，支付完成后会原样返回）
            signDataMap.put("attach", "B2B_ORDER");
            
            // 商品信息（强烈建议添加，提升支付体验）
            // 注意：product_info中的title和category也建议使用英文，避免编码问题
            Map<String, Object> productInfoMap = new java.util.LinkedHashMap<>();
            java.util.List<Map<String, Object>> productList = new java.util.ArrayList<>();
            Map<String, Object> product = new java.util.LinkedHashMap<>();
            product.put("spu_id", unifiedTradeRequest.getOrderNo()); // 使用订单号作为SPU ID
            product.put("sku_id", "SKU_" + unifiedTradeRequest.getOrderNo()); // 使用订单号生成SKU ID
            
            // title使用英文（与description保持一致）
            String productTitle = description; // 使用上面已经转成英文的description
            product.put("title", productTitle);
            
            product.put("path", "public/order-detail/order-detail?id=" + unifiedTradeRequest.getOrderNo()); // 商品详情页路径
            product.put("head_img", "https://www.fuzhongwang.cn/imgs/logo.png"); // 商品主图（使用logo）
            
            // category使用英文
            product.put("category", "Food & Beverage"); // 食品饮料（英文）
            
            product.put("org_price", orderAmount); // 原价（分）
            product.put("sale_price", orderAmount); // 售价（分）
            product.put("quantity", 1); // 数量
            productList.add(product);
            productInfoMap.put("product_list", productList);
            signDataMap.put("product_info", productInfoMap);
            
            // 配送方式（1-同城配送 2-快递配送 3-门店自提 4-无需配送）
            signDataMap.put("delivery_type", 4); // B2B订单通常为无需配送
            
            // 环境标识：根据环境选择AppKey（env=0 现网，env=1 沙箱）
            // 重要：沙箱环境仅用于调试签名和参数格式，不能完成真实支付
            // 正式测试和上线必须使用现网环境（env=0）
            // TODO: 沙箱测试完成后，改为 env=0 切换现网环境
            int env = 1; // 1=沙箱（仅测试签名）, 0=现网（真实支付）
            signDataMap.put("env", env);
            
            // 转换为JSON字符串（去除逗号后的空格）
            // 注意：微信文档要求JSON中不能有多余空格，否则签名会失败
            String signDataJson = JSON.toJSONString(signDataMap, false);
            
            log.info("【B2B signData生成】");
            log.info("signData: {}", signDataJson);
            log.info("signData长度: {} 字符", signDataJson.length());
            
            // 计算用户态签名 signature = HMAC-SHA256(sessionKey, signData)
            String sessionKey = getSessionKey(unifiedTradeRequest.getThirdAccountId());
            String signature = hmacSha256(signDataJson, sessionKey);
            
            log.info("【B2B signature生成】");
            log.info("signData: {}", signDataJson);
            log.info("sessionKey: {}", sessionKey);
            log.info("sessionKey来源: Redis (wxma_session_key:{})", unifiedTradeRequest.getThirdAccountId());
            log.info("signature: {}", signature);
            
            // 计算支付签名 paySig = HMAC-SHA256(appKey, uri + "&" + signData)
            // 注意：根据微信官方文档，uri固定为requestCommonPayment
            String uri = "requestCommonPayment";
            String paySigMessage = uri + "&" + signDataJson;
            
            // 根据env选择AppKey（env=0 现网AppKey, env=1 沙箱AppKey）
            String appKeyToUse = (env == 1) ? sandboxB2bAppKey : b2bAppKey;
            String paySig = hmacSha256(paySigMessage, appKeyToUse);
            
            log.info("【B2B paySig生成】");
            log.info("环境: {}", env == 1 ? "沙箱环境" : "现网环境");
            log.info("使用的AppKey前8位: {}...", appKeyToUse.substring(0, 8));
            log.info("uri: {}", uri);
            log.info("paySigMessage长度: {} 字符", paySigMessage.length());
            log.info("paySigMessage: {}", paySigMessage);
            log.info("paySig: {}", paySig);
            log.info("paySig长度: {} 字符", paySig.length());
            
            // 验证签名格式（必须是小写十六进制）
            if (!paySig.matches("[0-9a-f]{64}")) {
                log.error("paySig格式错误！应该是64位小写十六进制字符串，实际: {}", paySig);
            }
            
            // 设置到响应中
            payResponse.setCode(PayConstant.SUCCESS_NUM_VALUE)
                    .setMsg("B2B支付参数生成成功")
                    .setSubCode(PayConstant.SUCCESS_CODE_VALUE)
                    .setSubMsg("success");
            payResponse.setSignData(signDataJson);
            payResponse.setSignature(signature);
            payResponse.setPaySig(paySig);
            payResponse.setIsB2bOrder(true);
            
            log.info("✅ B2B支付参数生成成功");
            log.info("========== 【微信支付统一下单结束 - B2B成功】 ==========");
            
        } catch (Exception e) {
            payResponse.setCode(PayConstant.FAIL_NUM_VALUE)
                    .setMsg("B2B支付参数生成失败: " + e.getMessage());
            log.error("❌ B2B支付参数生成失败");
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常信息: {}", e.getMessage());
            log.error("异常堆栈: ", e);
            logUtil.sendCustomLog("WeixinPay.unifiedTrade.B2B", unifiedTradeRequest, payResponse, e);
            log.info("========== 【微信支付统一下单结束 - B2B失败】 ==========");
        }

        return payResponse;
    }

    /**
     * HMAC-SHA256签名算法
     * @param message 待签名的消息
     * @param key 密钥
     * @return 签名结果（十六进制字符串）
     */
    private String hmacSha256(String message, String key) {
        try {
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256Hmac.init(secretKey);
            byte[] hashBytes = sha256Hmac.doFinal(message.getBytes(StandardCharsets.UTF_8));
            
            // 转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("HMAC-SHA256签名失败", e);
            throw new RuntimeException("HMAC-SHA256签名失败", e);
        }
    }

    /**
     * 从Redis中获取用户的session_key
     * @param openId 用户的openId
     * @return session_key
     */
    private String getSessionKey(String openId) {
        String redisKey = RedisKey.SESSION_KEY_PREFIX.getValue() + openId;
        log.info("从Redis获取session_key: {}", redisKey);
        
        String sessionKey = redisTemplate.opsForValue().get(redisKey);
        
        if (sessionKey == null || sessionKey.isEmpty()) {
            log.error("session_key不存在或已过期，openId: {}", openId);
            throw new RuntimeException("登录会话已过期，请重新登录");
        }
        
        log.info("session_key获取成功");
        return sessionKey;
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
