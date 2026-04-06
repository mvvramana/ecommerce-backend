package com.ecommerce.user.service.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class UserResponseDTO {
    private Long id;
    private String email;
    private String name;
    private String phone;
    private String address;
    private boolean active;
}
