package com.ecommerce.cart.service.repository;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ecommerce.cart.service.component.ProductClientFallback;
import com.ecommerce.cart.service.dto.ProductResponseDTO;

@FeignClient(name = "ecommerce-product-service", fallback = ProductClientFallback.class)
public interface ProductClient {

	@GetMapping("/product/{id}")
	ProductResponseDTO getProductById(@PathVariable Long id);
}