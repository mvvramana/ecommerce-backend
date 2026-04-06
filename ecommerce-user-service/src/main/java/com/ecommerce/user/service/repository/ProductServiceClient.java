package com.ecommerce.user.service.repository;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecommerce.user.service.component.ProductServiceClientFallback;

@FeignClient(
    name = "ecommerce-product-service",
    url = "http://localhost:8083", 
    fallback = ProductServiceClientFallback.class
)
public interface ProductServiceClient {

    @GetMapping("/product/count")
    Long getTotalProducts();
}
