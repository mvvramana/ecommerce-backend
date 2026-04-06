package com.ecommerce.order.service.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.order.service.dto.OrderDashboardResponse;
import com.ecommerce.order.service.service.OrderDashboardService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/order")
@Slf4j
public class OrderDashboardController {

	@Autowired
	private OrderDashboardService dashboardService;

	// Feign client or frontend can call this
	@GetMapping("/dashboard")
	public ResponseEntity<?> getDashboardStats() {
		try {
			log.info("Fetching order dashboard stats");

			OrderDashboardResponse response = dashboardService.getDashboardStats();

			if (response == null) {
				log.warn("Dashboard stats are empty");
				return ResponseEntity.noContent().build();
			}

			return ResponseEntity.ok(response);

		} catch (Exception e) {
			log.error("Error fetching dashboard stats", e);
			return ResponseEntity.internalServerError().body("Unable to fetch dashboard stats at the moment");
		}
	}
}