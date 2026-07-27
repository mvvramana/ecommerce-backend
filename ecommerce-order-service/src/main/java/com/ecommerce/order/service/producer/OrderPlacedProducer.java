package com.ecommerce.order.service.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.ecommerce.order.service.event.OrderPlacedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderPlacedProducer {

    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    private static final String TOPIC = "order-placed";

    public void sendOrderPlacedEvent(OrderPlacedEvent event) {

        log.info("Publishing OrderPlacedEvent: {}", event);

        kafkaTemplate.send(TOPIC, event);

        log.info("OrderPlacedEvent published successfully");

    }
}