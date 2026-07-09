package com.hmall.common.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(RabbitTemplate.class)
@ConditionalOnProperty(name = "spring.rabbitmq.listener.simple.retry.enabled", havingValue = "true")
public class MqConsumeErrorAutoConfiguration {

    @Bean
    public DirectExchange errorMessageExchange() {
        return new DirectExchange("error.direct");
    }

    @Bean
    public Queue errorQueue(@Value("${spring.application.name}") String serviceName) {
        // trade-service → trade-service.error.queue
        return new Queue(serviceName + ".error.queue", true);
    }

    @Bean
    public Binding errorBinding(Queue errorQueue,
                                DirectExchange errorMessageExchange,
                                @Value("${spring.application.name}") String serviceName) {
        // routingKey = 微服务名
        return BindingBuilder.bind(errorQueue)
                .to(errorMessageExchange)
                .with(serviceName);
    }

    @Bean
    public MessageRecoverer republishMessageRecoverer(RabbitTemplate rabbitTemplate,
                                                      @Value("${spring.application.name}") String serviceName) {
        // 消费重试耗尽后，转发到 error.direct，routingKey = 微服务名
        return new RepublishMessageRecoverer(rabbitTemplate, "error.direct", serviceName);
    }
}