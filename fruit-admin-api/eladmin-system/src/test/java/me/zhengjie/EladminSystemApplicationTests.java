package me.zhengjie;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class EladminSystemApplicationTests {

    @Test
    public void contextLoads() {
    }

    /**
     * 验证BCrypt哈希与密码是否匹配，同时生成123456的正确哈希
     */
    @Test
    public void testBcryptPassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String rawPassword = "123456";
        String hashInDb = "$2a$10$gTlP7K2O58thrvpATlq61.vz4TUHJC1S2w1oXm88yPQ6hH7humZbG";

        boolean matches = encoder.matches(rawPassword, hashInDb);
        System.out.println("==============================");
        System.out.println("待验证密码: " + rawPassword);
        System.out.println("数据库中的哈希: " + hashInDb);
        System.out.println("密码是否匹配: " + matches);
        System.out.println("------------------------------");
        // 重新生成一个正确的 123456 哈希，可以直接更新到数据库
        String newCorrectHash = encoder.encode(rawPassword);
        System.out.println("重新生成的正确哈希(可直接存DB): " + newCorrectHash);
        System.out.println("新哈希验证: " + encoder.matches(rawPassword, newCorrectHash));
        System.out.println("==============================");
    }

    public static void main(String[] args) {
    }
}

