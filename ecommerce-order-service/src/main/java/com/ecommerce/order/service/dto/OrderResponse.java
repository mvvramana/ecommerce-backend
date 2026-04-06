package com.ecommerce.order.service.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private Long id;
    private String userEmail;
    private String status;
    private String paymentMethod;
    private String address;
    private Double totalPrice;
    private LocalDateTime createdAt;
    private List<OrderItemDTO> items;
}