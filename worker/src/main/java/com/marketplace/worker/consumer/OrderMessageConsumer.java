package com.marketplace.worker.consumer;

import com.marketplace.worker.config.RabbitMQConfig;
import com.marketplace.worker.messaging.OrderProcessingMessage;
import com.marketplace.worker.service.OrderProcessingService;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OrderMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderMessageConsumer.class);

    private final OrderProcessingService orderProcessingService;
    private final RabbitTemplate rabbitTemplate;

    public OrderMessageConsumer(
            OrderProcessingService orderProcessingService,
            RabbitTemplate rabbitTemplate) {
        this.orderProcessingService = orderProcessingService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMQConfig.ORDERS_PROCESS_QUEUE)
    public void consumeOrder(
            OrderProcessingMessage payload,
            Message rawMessage,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {

        int retryCount = extractRetryCount(rawMessage);
        log.info("Worker recebeu mensagem: orderId={}, messageId={}, tentativa={}/{}",
                payload.orderId(), payload.messageId(), retryCount, RabbitMQConfig.MAX_RETRIES);

        try {
            orderProcessingService.processOrder(payload.orderId());
            channel.basicAck(deliveryTag, false);
        } catch (Exception ex) {
            log.error("Erro ao processar pedido #{} (tentativa {}/{}): {}",
                    payload.orderId(), retryCount, RabbitMQConfig.MAX_RETRIES, ex.getMessage());

            if (retryCount < RabbitMQConfig.MAX_RETRIES) {
                int nextRetry = retryCount + 1;
                rabbitTemplate.convertAndSend(
                        RabbitMQConfig.ORDERS_RETRY_EXCHANGE,
                        RabbitMQConfig.ORDERS_RETRY_ROUTING_KEY,
                        payload,
                        msg -> {
                            msg.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                            msg.getMessageProperties().setMessageId(payload.messageId());
                            msg.getMessageProperties().setHeader("x-retry-count", nextRetry);
                            return msg;
                        }
                );
                log.warn("Pedido #{} encaminhado para fila de retry ({}/{}).",
                        payload.orderId(), nextRetry, RabbitMQConfig.MAX_RETRIES);
                channel.basicAck(deliveryTag, false);
            } else {
                String reason = "Falha definitiva após " + RabbitMQConfig.MAX_RETRIES + " tentativas: " + ex.getMessage();
                orderProcessingService.handleDefinitiveFailure(payload.orderId(), reason);

                rabbitTemplate.convertAndSend(
                        RabbitMQConfig.ORDERS_DLX,
                        RabbitMQConfig.ORDERS_DLQ_ROUTING_KEY,
                        payload,
                        msg -> {
                            msg.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                            msg.getMessageProperties().setMessageId(payload.messageId());
                            msg.getMessageProperties().setHeader("x-retry-count", retryCount);
                            msg.getMessageProperties().setHeader("x-failure-reason", reason);
                            return msg;
                        }
                );
                log.error("Pedido #{} enviado para a DLQ ({}).", payload.orderId(), RabbitMQConfig.ORDERS_DLQ);
                channel.basicAck(deliveryTag, false);
            }
        }
    }

    private int extractRetryCount(Message message) {
        Object header = message.getMessageProperties().getHeaders().get("x-retry-count");
        if (header instanceof Number num) {
            return num.intValue();
        }
        return 0;
    }
}
