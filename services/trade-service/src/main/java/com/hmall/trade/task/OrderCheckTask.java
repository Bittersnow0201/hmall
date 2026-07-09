package com.hmall.trade.task;

import com.hmall.common.utils.CollUtils;
import com.hmall.trade.domain.po.Order;
import com.hmall.trade.service.IOrderService;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.BatchingRabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class OrderCheckTask {

    private final IOrderService orderService;
    private final BatchingRabbitTemplate batchingRabbitTemplate;

    public OrderCheckTask(IOrderService orderService,
                          @Qualifier("batchQueueRabbitTemplate") BatchingRabbitTemplate batchingRabbitTemplate) {
        this.orderService = orderService;
        this.batchingRabbitTemplate = batchingRabbitTemplate;
    }

    @Scheduled(fixedRate = 20000)
    public void loadNoPayOrder() {
        List<Order> list = orderService.loadNoPayList();
        if (CollUtils.isEmpty(list)) {
            return;
        }
        list.forEach(order -> batchingRabbitTemplate.convertAndSend(
                "order_no_pay.delay.exchange",
                "no_pay",
                order.getId(),
                message -> {
                    message.getMessageProperties().setDelayLong((long) expTimes(order.getCreateTime()));
                    return message;
                },
                new CorrelationData(UUID.randomUUID().toString())
        ));
    }

    public int expTimes(LocalDateTime createTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expirationTime = createTime.plusMinutes(30);
        Duration remainingDuration = Duration.between(now, expirationTime);
        return (int) remainingDuration.toMillis();
    }
}
