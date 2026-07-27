package com.ecommerce.auth.service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic userRegistrationTopic() {
        return TopicBuilder
                .name("user-registration")
                .build();
    }

    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder
                .name("order-created")
                .build();
    }

    @Bean
    public NewTopic orderStatusUpdatedTopic() {
        return TopicBuilder
                .name("order-status-updated")
                .build();
    }
}