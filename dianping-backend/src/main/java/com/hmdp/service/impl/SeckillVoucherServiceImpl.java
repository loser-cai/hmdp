package com.hmdp.service.impl;

import com.hmdp.dto.Result;
import com.hmdp.entity.SeckillVoucher;
import com.hmdp.events.CancelOrder;
import com.hmdp.mapper.SeckillVoucherMapper;
import com.hmdp.service.ISeckillVoucherService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.utils.RetryableSendCallback;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.MessageAccessor;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 秒杀优惠券表，与优惠券是一对一关系 服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2022-01-04
 */
@Slf4j
@Service
public class SeckillVoucherServiceImpl extends ServiceImpl<SeckillVoucherMapper, SeckillVoucher> implements ISeckillVoucherService {

    @Autowired
    RocketMQTemplate rocketMQTemplate;

    @Override
    public Result seckillVoucher(Long voucherId) {
        Message<CancelOrder> msg = MessageBuilder.withPayload(CancelOrder.builder().orderId(10086L).createTime(System.currentTimeMillis()).build()).build();
        SendCallback customCallback = RetryableSendCallback.builder()
                                                           .rocketMQTemplate(rocketMQTemplate)
                                                           .topic("cancel")
                                                           .message(msg)
                                                           .maxRetries(5)               // 5 retry attempts
                                                           .retryDelayMillis(2000)      // 2 seconds delay
                                                           .onSuccessCallback(sendResult->{
                                                               System.out.println("Custom success: " + sendResult.getMsgId());
                                                           })
                                                           .onFailCallback(throwable->{
                                                               //this is used when the resend are all failed
                                                               log.info("failed after retry ",throwable);
                                                               //store the message to db
                                                               //
                                                           })
                                                           .build();
        //可以让回调类内部保存一个lambda表达式,捕获到异常时执行表达式
        rocketMQTemplate.asyncSend("cancel",msg,customCallback);
        return Result.ok();
    }
}
