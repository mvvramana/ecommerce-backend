package com.ecommerce.order.service.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.order.service.entity.Order;
import com.ecommerce.order.service.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {

	List<Order> findByUserEmail(String email);

	long countByStatus(OrderStatus status);

	//List<Order> findByOrderDateBetween(LocalDate start, LocalDate end);
	List<Order> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}