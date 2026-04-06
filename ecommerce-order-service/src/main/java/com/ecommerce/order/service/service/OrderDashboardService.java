package com.ecommerce.order.service.service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.order.service.dto.OrderDashboardResponse;
import com.ecommerce.order.service.entity.Order;
import com.ecommerce.order.service.entity.OrderStatus;
import com.ecommerce.order.service.repository.OrderRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OrderDashboardService {

	@Autowired
	private OrderRepository orderRepository;

	public OrderDashboardResponse getDashboardStats() {
		try {
			log.info("Generating order dashboard stats");

			OrderDashboardResponse response = new OrderDashboardResponse();

			// Total orders
			long totalOrders = orderRepository.count();
			response.setTotalOrders(totalOrders);
			log.info("Total orders: {}", totalOrders);

			// Pending & Delivered orders
			long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);
			long deliveredOrders = orderRepository.countByStatus(OrderStatus.DELIVERED);
			response.setPendingOrders(pendingOrders);
			response.setDeliveredOrders(deliveredOrders);
			log.info("Pending: {}, Delivered: {}", pendingOrders, deliveredOrders);

			// Revenue & New orders this month
			YearMonth currentMonth = YearMonth.now();
			LocalDateTime start = currentMonth.atDay(1).atStartOfDay();
			LocalDateTime end = currentMonth.atEndOfMonth().atTime(23, 59, 59);

			List<Order> thisMonthOrders = orderRepository.findByCreatedAtBetween(start, end);
			if (thisMonthOrders == null) {
				thisMonthOrders = Collections.emptyList();
			}

			double revenue = thisMonthOrders.stream()
					.mapToDouble(order -> order.getTotalPrice() != null ? order.getTotalPrice() : 0).sum();

			response.setRevenue(revenue);
			response.setNewOrdersThisMonth(thisMonthOrders.size());

			log.info("Dashboard stats computed: Revenue = {}, New orders this month = {}", revenue,
					thisMonthOrders.size());

			return response;

		} catch (Exception e) {
			log.error("Error generating dashboard stats", e);
			throw new RuntimeException("Unable to generate dashboard stats at the moment");
		}
	}
}