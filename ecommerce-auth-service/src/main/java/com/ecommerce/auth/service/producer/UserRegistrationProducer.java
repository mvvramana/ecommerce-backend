package com.ecommerce.auth.service.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.ecommerce.auth.service.event.UserRegistrationEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserRegistrationProducer {

    private final KafkaTemplate<String, UserRegistrationEvent> kafkaTemplate;

    private static final String TOPIC = "user-registration";

    public void sendRegistrationEvent(UserRegistrationEvent event) {

        log.info("Publishing User Registration Event : {}", event);

        kafkaTemplate.send(TOPIC, event);

    }
}