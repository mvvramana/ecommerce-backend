package com.ecommerce.auth.service.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.auth.service.dto.LoginRequest;
import com.ecommerce.auth.service.dto.LoginResponse;
import com.ecommerce.auth.service.dto.RegisterRequest;
import com.ecommerce.auth.service.security.JwtUtil;
import com.ecommerce.auth.service.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final JwtUtil jwtUtil;
    private final AuthService authService;

    @PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
		log.info("Login attempt for email: {}", request.getEmail());
		authService.login(request.getEmail(), request.getPassword());
		String token = jwtUtil.generateToken(request.getEmail());
		LoginResponse response = new LoginResponse(token, "Login Successful ✅");
		return ResponseEntity.ok(response);
	}

	@PostMapping("/register")
	public ResponseEntity<Map<String, String>> registerUser(@Valid @RequestBody RegisterRequest request) {
		log.info("Register request for email: {}", request.getEmail());
		authService.registerUser(request);
		Map<String, String> response = new HashMap<>();
		response.put("message", "User registered successfully ✅");
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
    
}