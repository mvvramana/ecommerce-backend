package com.ecommerce.user.service.component;


import org.springframework.stereotype.Component;

import com.ecommerce.user.service.repository.ProductServiceClient;

@Component
public class ProductServiceClientFallback implements ProductServiceClient {
    @Override
    public Long getTotalProducts() {
        // fallback value
        return 0L;
    }
}