package com.ecommerce.cart.service.dto;

import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CartResponse {
    private Long id;
    private String userEmail;
    private List<CartItemResponse> items;
}