package com.hmdp.listeners;

import com.hmdp.constants.MqConstant;
import com.hmdp.events.CancelOrder;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/*
 * @Author: ganyi
 * @Date:2026/3/7
 * @Description:
 *
 * */

@Slf4j
@Component
@RocketMQMessageListener(consumerGroup="cancel-order-group", topic=MqConstant.CANCEL_TOPIC)
public class OrderListener implements RocketMQListener<CancelOrder> {
    // check whether the order is canceld goto the db to check the order status
    @Override
    public void onMessage(CancelOrder message) {
        log.info("cancel order: {}",message);
    }
//    myql
}
