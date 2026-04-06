package com.ecommerce.user.service.controller;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.user.service.dto.UserRequestDTO;
import com.ecommerce.user.service.dto.UserResponseDTO;
import com.ecommerce.user.service.service.UserService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {

	@Autowired
	private UserService userService;

	// ---------------- CREATE USER ----------------
	@PostMapping("/create")
	public ResponseEntity<UserResponseDTO> create(@RequestBody UserRequestDTO dto) {
		if (dto == null) {
			throw new IllegalArgumentException("User data cannot be null");
		}

		log.info("API: Create User for email: {}", dto.getEmail());
		UserResponseDTO response = userService.createUser(dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// ---------------- GET PROFILE ----------------
	@GetMapping("/profile")
	public ResponseEntity<UserResponseDTO> getProfile(@RequestParam String email) {
		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("Email is required");
		}

		log.info("API: Get Profile for email: {}", email);
		UserResponseDTO response = userService.getByEmail(email);
		return ResponseEntity.ok(response);
	}

	// ---------------- UPDATE PROFILE ----------------
	@PutMapping("/update")
	public ResponseEntity<UserResponseDTO> update(@RequestParam String email, @RequestBody UserRequestDTO dto) {

		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("Email is required for update");
		}

		if (dto == null) {
			throw new IllegalArgumentException("User update data cannot be null");
		}

		log.info("API: Update Profile for email: {}", email);
		UserResponseDTO updated = userService.updateProfile(email, dto);
		return ResponseEntity.ok(updated);
	}

	// ---------------- GET ALL USERS (ADMIN) ----------------
	@GetMapping("/all")
	public ResponseEntity<List<UserResponseDTO>> getAll() {
		log.info("API: Get All Users");
		List<UserResponseDTO> users = userService.getAllUsers();

		if (users.isEmpty()) {
			log.warn("No users found");
			return ResponseEntity.ok(Collections.emptyList());
		}

		return ResponseEntity.ok(users);
	}

	// ---------------- UPDATE STATUS (ADMIN) ----------------
	@PutMapping("/status/{id}")
	public ResponseEntity<String> updateStatus(@PathVariable Long id, @RequestParam boolean active) {

		if (id == null) {
			throw new IllegalArgumentException("User ID is required");
		}

		log.info("API: Update Status for userId: {} to active={}", id, active);
		userService.updateStatus(id, active);

		return ResponseEntity.ok("Status updated successfully");
	}
}