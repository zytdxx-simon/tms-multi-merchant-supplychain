package com.baqiandou.fruit;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FruitApplicationTests {

    @Value("${work-time.start-time}")
    private String workStartTime;

    @Value("${work-time.end-time}")
    private String workEndTime;

    @Test
    void contextLoads() {
        DateTime dateTime = DateUtil.parseDateTime(DateUtil.now());
        DateTime dateTime1 = DateUtil.parseDateTime(DateUtil.today() + " " + workStartTime);
        DateTime dateTime2 = DateUtil.parseDateTime(DateUtil.today() + " " + workEndTime);


        if (DateUtil.compare(DateUtil.parseDate(DateUtil.now()), DateUtil.parseDate(DateUtil.today() + " " + workStartTime)) < 0
                || DateUtil.compare(DateUtil.parseDate(DateUtil.now()), DateUtil.parseDate(DateUtil.today() + " " + workEndTime)) > 0) {
            System.out.println(111);
        } else {
            System.out.println(2222);
        }
    }

}
