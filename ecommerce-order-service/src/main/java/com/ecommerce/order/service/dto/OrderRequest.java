package com.ecommerce.order.service.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequest {
    private String userEmail;
    private String paymentMethod;
    private String address;
    private List<OrderItemDTO> items;
}
