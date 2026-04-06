package com.ecommerce.order.service.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemDTO {
    private String name;
    private Double price;
    private Integer quantity;
}