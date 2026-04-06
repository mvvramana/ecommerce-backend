package com.ecommerce.user.service.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.user.service.dto.DashboardResponse;
import com.ecommerce.user.service.repository.OrderServiceClient;
import com.ecommerce.user.service.repository.ProductServiceClient;
import com.ecommerce.user.service.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DashboardService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ProductServiceClient productClient;

	@Autowired
	private OrderServiceClient orderClient;

	public DashboardResponse getDashboardData() {
		log.info("Fetching dashboard data");

		DashboardResponse response = new DashboardResponse();

		try {
			// ---------------- USER STATS ----------------
			long totalUsers = userRepository.count();
			long activeUsers = userRepository.countByActive(true);
			long inactiveUsers = userRepository.countByActive(false);

			response.setTotalUsers(totalUsers);
			response.setActiveUsers(activeUsers);
			response.setInactiveUsers(inactiveUsers);

			log.info("User stats - Total: {}, Active: {}, Inactive: {}", totalUsers, activeUsers, inactiveUsers);

			// ---------------- PRODUCT STATS ----------------
			Long totalProducts = productClient.getTotalProducts();
			response.setTotalProducts(totalProducts != null ? totalProducts : 0);
			log.info("Product stats - Total Products: {}", totalProducts);

			// ---------------- ORDER STATS ----------------
			Map<String, Object> orderStats = orderClient.getOrderStats();
			if (orderStats != null && !orderStats.isEmpty()) {
				response.setTotalOrders(getLongValue(orderStats.get("totalOrders")));
				response.setPendingOrders(getLongValue(orderStats.get("pendingOrders")));
				response.setDeliveredOrders(getLongValue(orderStats.get("deliveredOrders")));
				response.setNewOrdersThisMonth(getLongValue(orderStats.get("newOrdersThisMonth")));
				response.setRevenueSummary(getDoubleValue(orderStats.get("revenue")));
			} else {
				log.warn("Order stats returned null or empty from order service");
			}

		} catch (Exception e) {
			log.error("Failed to fetch dashboard data: {}", e.getMessage(), e);
			// Optional: set default zeros to avoid nulls in response
			response.setTotalUsers(0L);
			response.setActiveUsers(0L);
			response.setInactiveUsers(0L);
			response.setTotalProducts(0L);
			response.setTotalOrders(0L);
			response.setPendingOrders(0L);
			response.setDeliveredOrders(0L);
			response.setNewOrdersThisMonth(0L);
			response.setRevenueSummary(0.0);
		}

		return response;
	}

	// ---------------- HELPER METHODS ----------------
	private long getLongValue(Object obj) {
		if (obj instanceof Number)
			return ((Number) obj).longValue();
		return 0L;
	}

	private double getDoubleValue(Object obj) {
		if (obj instanceof Number)
			return ((Number) obj).doubleValue();
		return 0.0;
	}
}