package com.baqiandou.fruit.common.platform.weixin;

import com.baqiandou.fruit.common.db.entity.OrderGoodsEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ResourceLoader;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 微信支付 APIv3 购物订单上报服务（满足2025年订单管理强制接入要求）
 * 不影响现有 v2 统一下单流程，异步调用，失败不影响支付
 */
@Slf4j
@Service
public class WxPayV3ShoppingOrderService {

    private static final String WXPAY_V3_HOST = "https://api.mch.weixin.qq.com";
    private static final String SHOPPING_ORDER_PATH = "/v3/merchantservice/shoppingorders";
    private static final String MINI_PROGRAM_ORDER_PATH = "public/order-detail/order-detail?id=";

    @Autowired
    private ResourceLoader resourceLoader;

    @Value("${wx.pay.app-id}")
    private String appId;

    @Value("${wx.pay.mch-id}")
    private String mchId;

    /** 直接用 @Value 读取，避免 WxPayProperties 中间层绑定问题 */
    @Value("${wx.pay.private-key-path:}")
    private String privateKeyPath;

    @Value("${wx.pay.private-cert-path:}")
    private String privateCertPath;

    /** 小程序 AppID 和 Secret（用于获取 access_token，上报发货信息） */
    @Value("${wx.miniapp.mp-config.app-id}")
    private String miniAppId;

    @Value("${wx.miniapp.mp-config.secret}")
    private String miniAppSecret;

    /** access_token 缓存（7000秒有效，提前200秒刷新） */
    private volatile String cachedAccessToken;
    private volatile long accessTokenExpireAt = 0;

    private PrivateKey privateKey;
    private String serialNo;
    private boolean initialized = false;

    @PostConstruct
    public void init() {
        try {
            // 加载 RSA 私钥
            privateKeyPath = "classpath:local/cert/wxpay/apiclient_key.pem";
            if (privateKeyPath == null || privateKeyPath.trim().isEmpty()) {
                log.warn("[WxPayV3] wx.pay.private-key-path 未配置，购物订单上报功能不可用");
                return;
            }
            try (InputStream keyIs = resourceLoader.getResource(privateKeyPath).getInputStream()) {
                String pem = readPemContent(keyIs, "PRIVATE KEY");
                byte[] keyBytes = Base64.getDecoder().decode(pem);
                PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
                privateKey = KeyFactory.getInstance("RSA").generatePrivate(keySpec);
            }

            // 从证书中自动提取序列号
            if (privateCertPath != null && !privateCertPath.trim().isEmpty()) {
                try (InputStream certIs = resourceLoader.getResource(privateCertPath).getInputStream()) {
                    CertificateFactory cf = CertificateFactory.getInstance("X.509");
                    X509Certificate cert = (X509Certificate) cf.generateCertificate(certIs);
                    serialNo = cert.getSerialNumber().toString(16).toUpperCase();
                    log.info("[WxPayV3] 证书序列号：{}", serialNo);
                }
            }

            initialized = true;
            log.info("[WxPayV3] 购物订单上报服务初始化成功，mchId={}", mchId);
        } catch (Exception e) {
            log.error("[WxPayV3] 初始化失败，购物订单上报功能不可用：{}", e.getMessage(), e);
        }
    }

    /**
     * 异步上报购物订单信息（在 payFreight 发起支付时调用）
     *
     * @param orderNo    订单号
     * @param openId     用户 openId
     * @param goodsList  订单商品列表
     */
    @Async
    public void uploadShoppingOrder(String orderNo, String openId, List<OrderGoodsEntity> goodsList) {
        if (!initialized) {
            log.warn("[WxPayV3] 服务未初始化，跳过购物订单上报，orderNo={}", orderNo);
            return;
        }
        try {
            String body = buildRequestBody(orderNo, openId, goodsList);
            log.info("[WxPayV3] ===== 开始上报购物订单 =====");
            log.info("[WxPayV3] orderNo={}, openId={}", orderNo, openId);
            log.info("[WxPayV3] 请求路径: POST {}{}", WXPAY_V3_HOST, SHOPPING_ORDER_PATH);
            log.info("[WxPayV3] 请求体: {}", body);
            String response = doPost(SHOPPING_ORDER_PATH, body);
            if (response == null || response.trim().isEmpty()) {
                log.info("[WxPayV3] ✅ 购物订单上报成功（HTTP 204，无响应体），orderNo={}", orderNo);
            } else if (response.contains("\"code\"")) {
                log.warn("[WxPayV3] ❌ 购物订单上报返回错误，orderNo={}，response={}", orderNo, response);
            } else {
                log.info("[WxPayV3] ✅ 购物订单上报成功，orderNo={}，response={}", orderNo, response);
            }
            log.info("[WxPayV3] ===== 购物订单上报结束 =====");
        } catch (Exception e) {
            // 异步调用，失败不影响支付流程
            log.error("[WxPayV3] ❌ 购物订单上报异常，orderNo={}，error={}", orderNo, e.getMessage(), e);
        }
    }

    // ==================== 私有方法 ====================

    private String buildRequestBody(String orderNo, String openId, List<OrderGoodsEntity> goodsList) {
        String createTime = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")) + "+08:00";

        StringBuilder goodsJson = new StringBuilder("[");
        if (goodsList != null && !goodsList.isEmpty()) {
            boolean first = true;
            for (OrderGoodsEntity g : goodsList) {
                if (!first) goodsJson.append(",");
                first = false;
                int realPrice = g.getSalePrice() != null
                        ? g.getSalePrice().multiply(BigDecimal.valueOf(100)).intValue()
                        : 0;
                int realCount = g.getGoodsNum() != null ? g.getGoodsNum() : 1;
                String goodsName = escape(g.getGoodsName() != null ? g.getGoodsName() : "商品");
                String goodsId = escape(g.getGoodsInfoCode() != null ? g.getGoodsInfoCode() : "0");
                goodsJson.append("{")
                        .append("\"merchant_goods_id\":\"").append(goodsId).append("\",")
                        .append("\"name\":\"").append(goodsName).append("\",")
                        .append("\"real_price\":").append(realPrice).append(",")
                        .append("\"real_count\":").append(realCount)
                        .append("}");
            }
        } else {
            goodsJson.append("{\"merchant_goods_id\":\"0\",\"name\":\"商品\",\"real_price\":0,\"real_count\":1}");
        }
        goodsJson.append("]");

        String path = MINI_PROGRAM_ORDER_PATH + orderNo;

        return "{" +
                "\"appid\":\"" + appId + "\"," +
                "\"payer\":{\"openid\":\"" + escape(openId) + "\"}," +
                "\"out_trade_no\":\"" + escape(orderNo) + "\"," +
                "\"merchant_order_no\":\"" + escape(orderNo) + "\"," +
                "\"description\":\"福中旺订单\"," +
                "\"create_time\":\"" + createTime + "\"," +
                "\"paid\":false," +
                "\"goods\":" + goodsJson + "," +
                "\"path\":\"" + escape(path) + "\"" +
                "}";
    }

    private String doPost(String urlPath, String body) throws Exception {
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonceStr = UUID.randomUUID().toString().replace("-", "").substring(0, 32);
        String signature = sign("POST", urlPath, timestamp, nonceStr, body);

        String authorization = "WECHATPAY2-SHA256-RSA2048 " +
                "mchid=\"" + mchId + "\"," +
                "nonce_str=\"" + nonceStr + "\"," +
                "timestamp=\"" + timestamp + "\"," +
                "serial_no=\"" + serialNo + "\"," +
                "signature=\"" + signature + "\"";

        URL url = new URL(WXPAY_V3_HOST + urlPath);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("Authorization", authorization);
        conn.setRequestProperty("User-Agent", "FruitApi/1.0 Java");

        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
        conn.setRequestProperty("Content-Length", String.valueOf(bodyBytes.length));
        conn.getOutputStream().write(bodyBytes);

        int code = conn.getResponseCode();
        log.info("[WxPayV3] HTTP响应状态码: {}", code);
        InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
        String response = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                .lines().collect(Collectors.joining("\n"));
        conn.disconnect();

        if (code != 200 && code != 204) {
            log.warn("[WxPayV3] HTTP {} 微信返回错误: {}", code, response);
        }
        return response;
    }

    private String sign(String method, String urlPath, String timestamp, String nonceStr, String body) throws Exception {
        String message = method + "\n" + urlPath + "\n" + timestamp + "\n" + nonceStr + "\n" + body + "\n";
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(privateKey);
        sig.update(message.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(sig.sign());
    }

    private String readPemContent(InputStream is, String label) throws Exception {
        String content = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                .lines().collect(Collectors.joining(""));
        String begin = "-----BEGIN " + label + "-----";
        String end = "-----END " + label + "-----";
        int start = content.indexOf(begin);
        int finish = content.indexOf(end);
        if (start < 0 || finish < 0) throw new Exception("PEM格式错误，未找到: " + label);
        return content.substring(start + begin.length(), finish).replaceAll("\\s", "");
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // ==================== 发货信息上报（解除支付封禁）====================

    /**
     * 异步上报发货信息（在支付成功回调后调用，使用微信支付单号）
     * 接口：POST https://api.weixin.qq.com/wxa/sec/order/upload_shipping_info
     *
     * @param transactionId 微信支付单号（回调中的 transaction_id）
     * @param openId        用户 openid
     * @param outTradeNo    商户订单号（用于日志追踪）
     * @param itemDesc      商品描述
     */
    @Async
    public void uploadShippingInfo(String transactionId, String openId, String outTradeNo, String itemDesc) {
        String orderKeyJson = "\"order_key\":{"
                + "\"order_number_type\":2,"
                + "\"transaction_id\":\"" + escape(transactionId) + "\""
                + "}";
        doUploadShippingInfo(orderKeyJson, openId, outTradeNo, itemDesc, "transactionId=" + transactionId);
    }

    /**
     * 异步上报发货信息（在统一下单成功后立即调用，使用商户订单号）
     * 与 uploadShippingInfo 的区别：不需要 transaction_id，适合在用户支付前调用
     *
     * @param outTradeNo 商户订单号（统一下单中的 out_trade_no）
     * @param openId     用户 openid
     * @param itemDesc   商品描述
     */
    @Async
    public void uploadShippingInfoByOutTradeNo(String outTradeNo, String openId, String itemDesc) {
        String orderKeyJson = "\"order_key\":{"
                + "\"order_number_type\":1,"
                + "\"mchid\":\"" + escape(mchId) + "\","
                + "\"out_trade_no\":\"" + escape(outTradeNo) + "\""
                + "}";
        doUploadShippingInfo(orderKeyJson, openId, outTradeNo, itemDesc, "outTradeNo=" + outTradeNo);
    }

    /**
     * 发货信息上报的公共实现
     */
    private void doUploadShippingInfo(String orderKeyJson, String openId, String outTradeNo, String itemDesc, String logKey) {
        try {
            log.info("[WxShipping] ===== 开始上报发货信息 =====");
            log.info("[WxShipping] {}, outTradeNo={}, openId={}", logKey, outTradeNo, openId);

            String token = getAccessToken();
            String uploadTime = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")) + "+08:00";
            String desc = (itemDesc != null && !itemDesc.trim().isEmpty()) ? itemDesc : "生鲜配送订单";
            if (desc.length() > 120) desc = desc.substring(0, 120);

            String body = "{"
                    + orderKeyJson + ","
                    + "\"logistics_type\":2,"
                    + "\"delivery_mode\":1,"
                    + "\"shipping_list\":[{\"item_desc\":\"" + escape(desc) + "\"}],"
                    + "\"upload_time\":\"" + uploadTime + "\","
                    + "\"payer\":{\"openid\":\"" + escape(openId) + "\"}"
                    + "}";
            log.info("[WxShipping] 请求体: {}", body);

            String uploadUrl = "https://api.weixin.qq.com/wxa/sec/order/upload_shipping_info?access_token=" + token;
            URL url = new URL(uploadUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
            conn.getOutputStream().write(bodyBytes);

            int code = conn.getResponseCode();
            log.info("[WxShipping] HTTP状态码: {}", code);
            InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            String response = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
            conn.disconnect();
            log.info("[WxShipping] 微信响应: {}", response);

            if (response.contains("\"errcode\":0")) {
                log.info("[WxShipping] ✅ 发货信息上报成功，outTradeNo={}", outTradeNo);
            } else {
                log.warn("[WxShipping] ❌ 发货信息上报失败，outTradeNo={}，response={}", outTradeNo, response);
            }
            log.info("[WxShipping] ===== 发货信息上报结束 =====");
        } catch (Exception e) {
            log.error("[WxShipping] ❌ 发货信息上报异常，{}，error={}", logKey, e.getMessage(), e);
        }
    }

    /**
     * 获取小程序 access_token（带本地缓存，7000秒有效）
     */
    private synchronized String getAccessToken() throws Exception {
        if (cachedAccessToken != null && System.currentTimeMillis() < accessTokenExpireAt) {
            return cachedAccessToken;
        }
        String tokenUrl = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential"
                + "&appid=" + miniAppId + "&secret=" + miniAppSecret;
        URL url = new URL(tokenUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        int code = conn.getResponseCode();
        String response = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))
                .lines().collect(Collectors.joining("\n"));
        conn.disconnect();
        // 解析 {"access_token":"xxx","expires_in":7200}
        int tokenStart = response.indexOf("\"access_token\":\"") + 16;
        int tokenEnd = response.indexOf("\"", tokenStart);
        if (tokenStart < 16 || tokenEnd < 0) {
            throw new Exception("[WxShipping] 获取access_token失败: " + response);
        }
        cachedAccessToken = response.substring(tokenStart, tokenEnd);
        accessTokenExpireAt = System.currentTimeMillis() + 7000L * 1000;
        log.info("[WxShipping] access_token 已刷新，miniAppId={}", miniAppId);
        return cachedAccessToken;
    }
}
