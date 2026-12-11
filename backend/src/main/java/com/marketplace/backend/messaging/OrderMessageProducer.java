package com.marketplace.backend.messaging;

import com.marketplace.backend.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class OrderMessageProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderMessageProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public OrderMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendOrderForProcessing(Long orderId, Long checkoutId) {
        String messageId = UUID.randomUUID().toString();
        OrderProcessingMessage payload = new OrderProcessingMessage(messageId, orderId, checkoutId);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDERS_EXCHANGE,
                RabbitMQConfig.ORDERS_PROCESS_ROUTING_KEY,
                payload,
                message -> {
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    message.getMessageProperties().setMessageId(messageId);
                    message.getMessageProperties().setHeader("x-retry-count", 0);
                    return message;
                }
        );

        log.info("Mensagem persistente enviada ao RabbitMQ: orderId={}, checkoutId={}, messageId={}",
                orderId, checkoutId, messageId);
    }
}
