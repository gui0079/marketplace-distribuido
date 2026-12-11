package com.marketplace.worker.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ORDERS_EXCHANGE = "orders.exchange";
    public static final String ORDERS_PROCESS_QUEUE = "orders.process.queue";
    public static final String ORDERS_PROCESS_ROUTING_KEY = "order.process";

    public static final String ORDERS_RETRY_EXCHANGE = "orders.retry.exchange";
    public static final String ORDERS_RETRY_QUEUE = "orders.retry.queue";
    public static final String ORDERS_RETRY_ROUTING_KEY = "order.retry";

    public static final String ORDERS_DLX = "orders.dlx";
    public static final String ORDERS_DLQ = "orders.dlq";
    public static final String ORDERS_DLQ_ROUTING_KEY = "order.dlq";

    public static final int RETRY_DELAY_MS = 3000;
    public static final int MAX_RETRIES = 3;

    @Bean
    public DirectExchange ordersExchange() {
        return new DirectExchange(ORDERS_EXCHANGE, true, false);
    }

    @Bean
    public Queue ordersProcessQueue() {
        return QueueBuilder.durable(ORDERS_PROCESS_QUEUE).build();
    }

    @Bean
    public Binding ordersProcessBinding() {
        return BindingBuilder.bind(ordersProcessQueue())
                .to(ordersExchange())
                .with(ORDERS_PROCESS_ROUTING_KEY);
    }

    @Bean
    public DirectExchange ordersRetryExchange() {
        return new DirectExchange(ORDERS_RETRY_EXCHANGE, true, false);
    }

    @Bean
    public Queue ordersRetryQueue() {
        return QueueBuilder.durable(ORDERS_RETRY_QUEUE)
                .withArgument("x-message-ttl", RETRY_DELAY_MS)
                .withArgument("x-dead-letter-exchange", ORDERS_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", ORDERS_PROCESS_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding ordersRetryBinding() {
        return BindingBuilder.bind(ordersRetryQueue())
                .to(ordersRetryExchange())
                .with(ORDERS_RETRY_ROUTING_KEY);
    }

    @Bean
    public DirectExchange ordersDlx() {
        return new DirectExchange(ORDERS_DLX, true, false);
    }

    @Bean
    public Queue ordersDlq() {
        return QueueBuilder.durable(ORDERS_DLQ).build();
    }

    @Bean
    public Binding ordersDlqBinding() {
        return BindingBuilder.bind(ordersDlq())
                .to(ordersDlx())
                .with(ORDERS_DLQ_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
