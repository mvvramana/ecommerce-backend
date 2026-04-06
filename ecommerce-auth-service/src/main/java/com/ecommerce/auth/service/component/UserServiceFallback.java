package com.ecommerce.auth.service.component;

import org.springframework.stereotype.Component;

import com.ecommerce.auth.service.entity.UserRequestDTO;
import com.ecommerce.auth.service.repository.UserServiceClient;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class UserServiceFallback implements UserServiceClient {

    @Override
    public void createUser(UserRequestDTO request) {
        log.error("User Service is DOWN. Fallback triggered for email: {}", request.getEmail());

        // You can:
        // 1. Just log (basic)
        // 2. Save to retry queue (advanced)
        // 3. Throw custom exception

        throw new RuntimeException("User Service is unavailable. Please try again later.");
    }
}