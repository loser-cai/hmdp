package com.hmdp.listeners;

import com.hmdp.events.CancelOrder;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;

/*
 * @Author: ganyi
 * @Date:2026/3/7
 * @Description:
 *
 * */

@Slf4j
@RocketMQMessageListener(consumerGroup="cancel-order-group", topic="cancel-order-topic")
public class OrderListener implements RocketMQListener<CancelOrder> {
    // check whether the order is canceld goto the db to check the order status

    //@Lo
    @Override
    public void onMessage(CancelOrder message) {
        log.info("cancel order: {}",message);
    }
}
