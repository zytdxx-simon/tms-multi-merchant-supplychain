import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * B2B支付签名验证测试程序
 * 用于验证HMAC-SHA256签名计算是否正确
 */
public class TestB2BSignature {
    
    public static void main(String[] args) {
        // 从日志中获取的真实数据
        String signData = "{\"mchid\":\"1742617927\",\"out_trade_no\":\"20260427725749787226114\",\"description\":\"宝稀宝苏打水\",\"amount\":{\"order_amount\":1,\"currency\":\"CNY\"},\"env\":0}";
        String sessionKey = "IMo6z916G7zKse5N7oDcTA==";
        String b2bAppKey = "SjXLnts36mBqg3ZTZBwVH6RxGtY6IQHn";
        String uri = "requestCommonPayment";
        
        System.out.println("========== B2B支付签名验证 ==========");
        System.out.println();
        
        // 1. 计算signature = HMAC-SHA256(sessionKey, signData)
        String signature = hmacSha256(signData, sessionKey);
        System.out.println("【1. 用户态签名 signature】");
        System.out.println("signData: " + signData);
        System.out.println("sessionKey: " + sessionKey);
        System.out.println("signature: " + signature);
        System.out.println();
        
        // 2. 计算paySig = HMAC-SHA256(appKey, uri + "&" + signData)
        String paySigMessage = uri + "&" + signData;
        String paySig = hmacSha256(paySigMessage, b2bAppKey);
        System.out.println("【2. 支付签名 paySig】");
        System.out.println("uri: " + uri);
        System.out.println("paySigMessage: " + paySigMessage);
        System.out.println("b2bAppKey: " + b2bAppKey);
        System.out.println("paySig: " + paySig);
        System.out.println();
        
        // 3. 与日志中的值对比
        String expectedSignature = "fdd04028bcae6a39a72d4b1fc78f6f93342b5a1bdbddfd8f48a439180ffea03c";
        String expectedPaySig = "4b512ec75ff384fb8c4aa06b878da36802d6f81eed447b58f0128d3ee81aa2ac";
        
        System.out.println("【3. 验证结果】");
        System.out.println("计算的signature:   " + signature);
        System.out.println("日志中的signature: " + expectedSignature);
        System.out.println("signature是否一致: " + expectedSignature.equals(signature));
        System.out.println();
        System.out.println("计算的paySig:   " + paySig);
        System.out.println("日志中的paySig: " + expectedPaySig);
        System.out.println("paySig是否一致: " + expectedPaySig.equals(paySig));
        System.out.println();
        
        if (expectedSignature.equals(signature) && expectedPaySig.equals(paySig)) {
            System.out.println("✅ 签名计算完全正确！");
            System.out.println("问题可能出在sessionKey已过期或无效");
        } else {
            System.out.println("❌ 签名计算不一致！");
            System.out.println("需要检查HMAC-SHA256算法实现");
        }
    }
    
    /**
     * HMAC-SHA256签名算法
     */
    private static String hmacSha256(String message, String key) {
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
            System.err.println("HMAC-SHA256签名失败: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
