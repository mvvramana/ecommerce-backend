package com.ecommerce.gateway.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

	@Autowired
	private JwtUtil jwtUtil;

	@Override
	public int getOrder() {
		return -1; // ensures this runs first
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

		String path = exchange.getRequest().getURI().getPath();

		// Allow auth APIs
		if (path.contains("/auth/login") || path.contains("/auth/register")) {
			return chain.filter(exchange);
		}

		List<String> authHeaders = exchange.getRequest().getHeaders().get("Authorization");

		if (authHeaders == null || authHeaders.isEmpty()) {
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}

		String authHeader = authHeaders.get(0);

		if (!authHeader.startsWith("Bearer ")) {
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}

		String token = authHeader.substring(7);

		if (!jwtUtil.validateToken(token)) {
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}

		// 🔥 ROLE CHECK STARTS HERE
		String role = jwtUtil.extractRole(token);

		// ================= ROLE RULES =================

		// ADMIN APIs
		List<String> adminPaths = List.of(
				"/product/**",
		        "/product/add",
		        "/product/delete",
		        "/product/update",
		        "/order/all",
		        "/order/update-status/**",
		        "/admin",

		        // ✅ USER MODULE (ADMIN)
		        "/users/all",
		        "/users/status/**",
		        "/order/dashboard",
		        "/product/count"
		);

		// USER + ADMIN APIs
		List<String> userPaths = List.of(""
				+ "/user", 
				"/product/all", 
				"/order/place", 
				"/order/cancel/**",
				"/order/my/**",
				"/order/**",
				 // ✅ CART MODULE
			    "/cart",           
			    "/cart/add",       
			    "/cart/update",    
			    "/cart/remove/**", 
			    "/cart/clear",      		    
			    // ✅ USER MODULE (PROFILE)
		        "/users/profile",
		        "/users/update"
				);

		// ADMIN CHECK
		if (adminPaths.stream().anyMatch(p -> path.startsWith(p))) {
			if (!"ADMIN".equals(role)) {
				exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
				return exchange.getResponse().setComplete();
			}
		}

		// USER CHECK
		if (userPaths.stream().anyMatch(p -> path.startsWith(p))) {
			if (!"USER".equals(role) && !"ADMIN".equals(role)) {
				exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
				return exchange.getResponse().setComplete();
			}
		}

		// ==============================================

		return chain.filter(exchange);
	}

}
