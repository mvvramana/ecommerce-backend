package com.ecommerce.order.service.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.ecommerce.order.service.event.OrderStatusUpdatedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderStatusProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publish(OrderStatusUpdatedEvent event) {

        kafkaTemplate.send("order-status-updated", event);

        log.info("Order Status Event Published : {}", event);

    }

}