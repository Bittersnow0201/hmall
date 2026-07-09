package com.hmall.common.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class RabbitMqHelper {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 普通发送
     */
    public void sendMessage(String exchange, String routingKey, Object msg) {
        rabbitTemplate.convertAndSend(exchange, routingKey, msg);
    }

    /**
     * 延时发送（需要 delay 插件 + x-delayed-message 类型交换机）
     */
    public void sendDelayMessage(String exchange, String routingKey, Object msg, int delay) {
        rabbitTemplate.convertAndSend(exchange, routingKey, msg, message -> {
            message.getMessageProperties().setDelayLong((long) delay);
            return message;
        });
    }

    /**
     * 带生产者确认 + 失败重试
     */
    public void sendMessageWithConfirm(String exchange, String routingKey, Object msg, int maxRetries) {
        sendMessageWithConfirm(exchange, routingKey, msg, maxRetries, 1);
    }

    private void sendMessageWithConfirm(String exchange, String routingKey, Object msg,
                                        int maxRetries, int attempt) {
        CorrelationData cd = new CorrelationData(UUID.randomUUID().toString());
        cd.getFuture().whenComplete((result, ex) -> {
            // 1. 发送过程异常
            if (ex != null) {
                log.error("消息发送异常，第{}次，原因：{}", attempt, ex.getMessage());
                retry(exchange, routingKey, msg, maxRetries, attempt);
                return;
            }
            // 2. broker 返回 nack
            if (result == null || !result.isAck()) {
                log.error("消息投递交换机失败，第{}次", attempt);
                retry(exchange, routingKey, msg, maxRetries, attempt);
                return;
            }
            // 3. 成功
            log.debug("消息发送成功，exchange={}, routingKey={}", exchange, routingKey);
        });
        rabbitTemplate.convertAndSend(exchange, routingKey, msg, cd);
    }

    private void retry(String exchange, String routingKey, Object msg,
                       int maxRetries, int attempt) {
        if (attempt >= maxRetries) {
            log.error("消息发送失败，已达最大重试次数 {}", maxRetries);
            return;
        }
        sendMessageWithConfirm(exchange, routingKey, msg, maxRetries, attempt + 1);
    }
}