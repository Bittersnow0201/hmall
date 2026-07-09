package com.hmall.trade.listener;

import cn.hutool.core.util.ObjectUtil;
import com.hmall.trade.service.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NoPayOrderListener {

    private final IOrderService orderService;

    @RabbitListener(queues = "order_no_pay.delay.queue")
    public void noPayOrders(String id) {
        if (ObjectUtil.isNotEmpty(id)) {
            orderService.handlerNoPayOrders(Long.valueOf(id));
        }
    }
}
