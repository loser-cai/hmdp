package com.hmdp.utils;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.checkerframework.common.value.qual.ArrayLen;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

/**
 * Reusable SendCallback with retry capability
 * Thread-safe: create a new instance for each message send
 */

/**
 * Internal retryable SendCallback implementation
 */
@Builder
@Slf4j
@Data
@AllArgsConstructor
public class RetryableSendCallback implements SendCallback {
    private final RocketMQTemplate rocketMQTemplate;
    private final String topic;
    private final Message<?> message;
    private final int maxRetries;
    private final long retryDelayMillis;
    private final Consumer<SendResult> onSuccessCallback;
    private final Consumer<Throwable> onFailCallback;
    private int currentRetryCount;

    public RetryableSendCallback(
            RocketMQTemplate rocketMQTemplate,
            String topic,
            Message<?> message,
            int maxRetries,
            long retryDelayMillis,
            Consumer<SendResult> onSuccessCallback,
            Consumer<Throwable> onFailCallback) {
        this.rocketMQTemplate = rocketMQTemplate;
        this.topic = topic;
        this.message = message;
        this.maxRetries = maxRetries;
        this.retryDelayMillis = retryDelayMillis;
        this.onSuccessCallback = onSuccessCallback;
        this.onFailCallback = onFailCallback;
        this.currentRetryCount = 0;
    }

    @Override
    public void onSuccess(SendResult sendResult) {
        log.info("Message sent successfully to topic: {}, msgId: {}, retryCount: {}",topic,sendResult.getMsgId(),currentRetryCount);
        if(onSuccessCallback != null){
            try {
                onSuccessCallback.accept(sendResult);
            } catch(Exception e) {
                log.error("Success callback execution failed",e);
            }
        }
    }

    @Override
    public void onException(Throwable e) {
        if(currentRetryCount < maxRetries){
            currentRetryCount++;
            log.warn("Message send failed to topic: {}, attempt: {}/{}, reason: {}, retrying after {}ms...",
                     topic,currentRetryCount,maxRetries,e.getMessage(),retryDelayMillis,e);
            // Retry with delay
            try {
                rocketMQTemplate.send(topic,message);
                Thread.sleep(retryDelayMillis);
            } catch(InterruptedException ie) {
                Thread.currentThread().interrupt();
                handleFinalFailure(new RuntimeException("Retry interrupted",ie));
            } catch(Exception ex) {
                handleFinalFailure(ex);
            }
        } else{
            log.error("Message send failed after {} retries to topic: {}, reason: {}",
                      maxRetries,topic,e.getMessage(),e);
            handleFinalFailure(e);
        }
    }

    private void handleFinalFailure(Throwable e) {
        if(onFailCallback != null){
            try {
                onFailCallback.accept(e);
            } catch(Exception ex) {
                log.error("Failure callback execution failed",ex);
            }
        } else{
            log.error("All retry attempts exhausted. Message persistence required.");
        }
    }
}
