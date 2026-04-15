package com.globaldelivery.order.kafka.producer;

import com.globaldelivery.order.kafka.events.OrderCancelledEvent;
import com.globaldelivery.order.kafka.events.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.order-created}")
    private String orderCreatedTopic;

    @Value("${kafka.topics.order-cancelled}")
    private String orderCancelledTopic;

    public void publishOrderCreated(OrderCreatedEvent event) {
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(orderCreatedTopic, event.getOrderId().toString(), event);
        future.whenComplete((result, ex) -> {
            if(ex != null) {
                log.error("Failed to publish order.created for orderId: {} — {}",
                        event.getOrderId(), ex.getMessage());
            }
            else {
                log.info("Published order.created — orderId: {} — partition: {} — offset: {}",
                        event.getOrderId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        } );
    }

    public void publishOrderCancelled(OrderCancelledEvent event) {
        kafkaTemplate.send(orderCancelledTopic, event.getOrderId().toString(), event).whenComplete((result, ex) -> {
            if(ex != null){
                log.error("Failed to publish order.cancelled for orderId: {} — {}", event.getOrderId(), ex.getMessage());
            }else {
                log.info("Published order.cancelled — orderId: {}", event.getOrderId());
            }
        });
    }
}
