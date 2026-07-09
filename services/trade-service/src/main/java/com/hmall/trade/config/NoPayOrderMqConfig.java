package com.hmall.trade.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NoPayOrderMqConfig {

    @Bean
    public DirectExchange orderNoPayDelayExchange() {
        return ExchangeBuilder
                .directExchange("order_no_pay.delay.exchange")
                .delayed()
                .durable(true)
                .build();
    }

    @Bean
    public Queue orderNoPayDelayQueue() {
        return new Queue("order_no_pay.delay.queue", true);
    }

    @Bean
    public Binding orderNoPayDelayBinding(Queue orderNoPayDelayQueue, DirectExchange orderNoPayDelayExchange) {
        return BindingBuilder.bind(orderNoPayDelayQueue).to(orderNoPayDelayExchange).with("no_pay");
    }
}
