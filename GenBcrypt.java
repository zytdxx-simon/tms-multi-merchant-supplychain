import org.springframework.security.crypto.bcrypt.BCrypt;

public class GenBcrypt {
    public static void main(String[] args) {
        String salt = BCrypt.gensalt(10);
        String encoded = BCrypt.hashpw("123456", salt);
        System.out.println(encoded);
        // 验证
        boolean match = BCrypt.checkpw("123456", encoded);
        System.out.println("验证结果: " + match);
    }
}
