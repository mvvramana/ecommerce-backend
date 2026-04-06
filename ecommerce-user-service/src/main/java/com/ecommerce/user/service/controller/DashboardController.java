package com.ecommerce.user.service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.user.service.dto.DashboardResponse;
import com.ecommerce.user.service.service.DashboardService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("users/dashboard")
@Slf4j
public class DashboardController {

	@Autowired
	private DashboardService dashboardService;

	// ---------------- DASHBOARD STATS ----------------
	@GetMapping("/status")
	public ResponseEntity<DashboardResponse> getDashboardStats() {
		log.info("API: Fetching dashboard stats");

		DashboardResponse response = dashboardService.getDashboardData();
		if (response == null) {
			log.warn("Dashboard data is null, returning empty response");
			response = new DashboardResponse(); // return empty object to avoid nulls
		}

		return ResponseEntity.ok(response);
	}
}