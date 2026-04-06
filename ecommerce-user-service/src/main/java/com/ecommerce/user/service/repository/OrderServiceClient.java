package com.ecommerce.user.service.repository;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecommerce.user.service.component.OrderServiceClientFallback;

import java.util.Map;

@FeignClient(
    name = "ecommerce-order-service",
    url = "http://localhost:8084", // replace with actual order service URL
    fallback = OrderServiceClientFallback.class
)
public interface OrderServiceClient {

    @GetMapping("/order/dashboard") // custom API in OrderService returning map for stats
    Map<String, Object> getOrderStats();
}