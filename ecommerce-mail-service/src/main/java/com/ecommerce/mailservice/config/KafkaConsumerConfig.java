package com.ecommerce.mailservice.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import com.ecommerce.mailservice.event.OrderPlacedEvent;
import com.ecommerce.mailservice.event.OrderStatusUpdatedEvent;
import com.ecommerce.mailservice.event.UserRegistrationEvent;

@Configuration
public class KafkaConsumerConfig {

	@Value("${spring.kafka.bootstrap-servers}")
	private String bootstrapServers;

	// ============================
	// User Registration Consumer
	// ============================

	@Bean
	public ConsumerFactory<String, UserRegistrationEvent> userConsumerFactory() {

		JsonDeserializer<UserRegistrationEvent> deserializer = new JsonDeserializer<>(UserRegistrationEvent.class);

		deserializer.addTrustedPackages("*");
		deserializer.setUseTypeHeaders(false);

		Map<String, Object> config = new HashMap<>();

		config.put(org.apache.kafka.clients.consumer.ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);

		config.put(org.apache.kafka.clients.consumer.ConsumerConfig.GROUP_ID_CONFIG, "mail-group");

		config.put(org.apache.kafka.clients.consumer.ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
				StringDeserializer.class);

		config.put(org.apache.kafka.clients.consumer.ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
				JsonDeserializer.class);

		return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
	}

	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, UserRegistrationEvent> userKafkaListenerContainerFactory() {

		ConcurrentKafkaListenerContainerFactory<String, UserRegistrationEvent> factory = new ConcurrentKafkaListenerContainerFactory<>();

		factory.setConsumerFactory(userConsumerFactory());

		return factory;
	}

	// ============================
	// Order Consumer
	// ============================

	@Bean
	public ConsumerFactory<String, OrderPlacedEvent> orderConsumerFactory() {

		JsonDeserializer<OrderPlacedEvent> deserializer = new JsonDeserializer<>(OrderPlacedEvent.class);

		deserializer.addTrustedPackages("*");
		deserializer.setUseTypeHeaders(false);

		Map<String, Object> config = new HashMap<>();

		config.put(org.apache.kafka.clients.consumer.ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);

		config.put(org.apache.kafka.clients.consumer.ConsumerConfig.GROUP_ID_CONFIG, "mail-group");

		config.put(org.apache.kafka.clients.consumer.ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
				StringDeserializer.class);

		config.put(org.apache.kafka.clients.consumer.ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
				JsonDeserializer.class);

		return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
	}

	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, OrderPlacedEvent> orderKafkaListenerContainerFactory() {

		ConcurrentKafkaListenerContainerFactory<String, OrderPlacedEvent> factory = new ConcurrentKafkaListenerContainerFactory<>();

		factory.setConsumerFactory(orderConsumerFactory());

		return factory;
	}

	// ============================
	// Order Status Updated Consumer
	// ============================

	@Bean
	public ConsumerFactory<String, OrderStatusUpdatedEvent> orderStatusConsumerFactory() {

		JsonDeserializer<OrderStatusUpdatedEvent> deserializer = new JsonDeserializer<>(OrderStatusUpdatedEvent.class);

		deserializer.addTrustedPackages("*");
		deserializer.setUseTypeHeaders(false);

		Map<String, Object> config = new HashMap<>();

		config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);

		config.put(ConsumerConfig.GROUP_ID_CONFIG, "mail-group");

		config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

		config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);

		config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

		return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
	}

	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, OrderStatusUpdatedEvent> orderStatusKafkaListenerContainerFactory() {

		ConcurrentKafkaListenerContainerFactory<String, OrderStatusUpdatedEvent> factory = new ConcurrentKafkaListenerContainerFactory<>();

		factory.setConsumerFactory(orderStatusConsumerFactory());

		return factory;
	}

}