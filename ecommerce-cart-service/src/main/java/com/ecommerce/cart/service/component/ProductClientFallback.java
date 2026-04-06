package com.ecommerce.cart.service.component;

import org.springframework.stereotype.Component;

import com.ecommerce.cart.service.dto.ProductResponseDTO;
import com.ecommerce.cart.service.repository.ProductClient;

@Component
public class ProductClientFallback implements ProductClient {

	@Override
    public ProductResponseDTO getProductById(Long id) {
        // Return a default product when the service is unavailable
        ProductResponseDTO fallbackProduct = new ProductResponseDTO();
        fallbackProduct.setId(id);
        fallbackProduct.setName("Unknown Product");
        fallbackProduct.setPrice(0.0);
        return fallbackProduct;
    }
}