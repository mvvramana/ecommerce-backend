package com.ecommerce.auth.service.repository;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ecommerce.auth.service.component.UserServiceFallback;
import com.ecommerce.auth.service.entity.UserRequestDTO;

@FeignClient(
	    name = "ecommerce-user-service",
	    url = "http://localhost:8082",
	    fallback = UserServiceFallback.class
	)
	public interface UserServiceClient {

	    @PostMapping("/users/create")
	    void createUser(@RequestBody UserRequestDTO request);
	}