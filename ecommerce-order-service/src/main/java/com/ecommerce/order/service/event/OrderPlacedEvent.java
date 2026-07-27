package com.ecommerce.order.service.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderPlacedEvent {

    private Long orderId;

    private String userEmail;

    private Double totalPrice;

    private String paymentMethod;

    private String address;
}