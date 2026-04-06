package com.ecommerce.user.service.component;


import org.springframework.stereotype.Component;

import com.ecommerce.user.service.repository.OrderServiceClient;

import java.util.HashMap;
import java.util.Map;

@Component
public class OrderServiceClientFallback implements OrderServiceClient {
    @Override
    public Map<String, Object> getOrderStats() {
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("totalOrders", 0L);
        fallback.put("pendingOrders", 0L);
        fallback.put("deliveredOrders", 0L);
        fallback.put("revenue", 0.0);
        fallback.put("newOrdersThisMonth", 0L);
        return fallback;
    }
}
