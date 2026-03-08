package com.hmdp;

import com.hmdp.utils.SnowFlakeGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/*
 * @Author: ganyi
 * @Date:2026/3/8
 * @Description:
 *
 * */
@SpringBootTest(classes=HmDianPingApplicationTests.class)
public class SnowFlakeTest {
    @Autowired
    SnowFlakeGenerator snowFlakeGenerator;

    @Test
    public void testIdGen() {
        for(int i = 0; i < 10000; i++) {
            snowFlakeGenerator.nextId(null);
        }
    }
}
