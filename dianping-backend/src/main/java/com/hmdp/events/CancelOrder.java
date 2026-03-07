package com.hmdp.events;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;

import java.io.Serializable;

/*
 * @Author: ganyi
 * @Date:2026/3/7
 * @Description:
 *
 * */
@Data
@Builder
public class CancelOrder implements Serializable{
    //10 minutes
    public static final Integer ORDER_CANCEL_TIME = 10 * 60 * 1000;
    Long orderId;
    Long createTime;
    //how much time has been used for current order
    //actually we can store the expire time in redis or write the create time in the message
    //which way is better
    //Integer usedTime;

}
