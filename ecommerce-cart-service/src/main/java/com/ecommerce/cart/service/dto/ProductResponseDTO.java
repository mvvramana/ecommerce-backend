package com.ecommerce.cart.service.dto;

import lombok.Data;

@Data
public class ProductResponseDTO {
    private Long id;
    private String name;
    private Double price;
    private String imageUrl;
}