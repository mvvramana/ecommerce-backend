package com.ecommerce.auth.service.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRequestDTO {
    private String email;
    private String name;
    private String phone;
    private String address;
}