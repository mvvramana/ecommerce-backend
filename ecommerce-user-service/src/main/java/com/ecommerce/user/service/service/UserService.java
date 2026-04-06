package com.ecommerce.user.service.service;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.user.service.dto.UserRequestDTO;
import com.ecommerce.user.service.dto.UserResponseDTO;
import com.ecommerce.user.service.entity.UserProfile;
import com.ecommerce.user.service.exception.UserNotFoundException;
import com.ecommerce.user.service.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserService {

	@Autowired
	private UserRepository userRepository;

	// ---------------- CREATE USER ----------------
	public UserResponseDTO createUser(UserRequestDTO dto) {
		if (dto == null) {
			throw new IllegalArgumentException("User data cannot be null");
		}
		if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
			throw new IllegalArgumentException("Email is required");
		}

		log.info("Creating user profile for email: {}", dto.getEmail());

		if (userRepository.existsByEmail(dto.getEmail())) {
			log.warn("User already exists with email: {}", dto.getEmail());
			throw new RuntimeException("User already exists with email: " + dto.getEmail());
		}

		UserProfile user = UserProfile.builder().email(dto.getEmail()).name(dto.getName()).phone(dto.getPhone())
				.address(dto.getAddress()).active(true).build();

		userRepository.save(user);

		log.info("User profile created successfully for email: {}", dto.getEmail());

		return mapToDTO(user);
	}

	// ---------------- GET USER BY EMAIL ----------------
	public UserResponseDTO getByEmail(String email) {
		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("Email is required");
		}

		log.info("Fetching user by email: {}", email);

		UserProfile user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

		return mapToDTO(user);
	}

	// ---------------- UPDATE PROFILE ----------------
	public UserResponseDTO updateProfile(String email, UserRequestDTO dto) {
		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("Email is required for update");
		}
		if (dto == null) {
			throw new IllegalArgumentException("User update data cannot be null");
		}

		log.info("Updating profile for email: {}", email);

		UserProfile user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

		if (dto.getName() != null && !dto.getName().trim().isEmpty()) {
			user.setName(dto.getName());
		}
		if (dto.getPhone() != null) {
			user.setPhone(dto.getPhone());
		}
		if (dto.getAddress() != null) {
			user.setAddress(dto.getAddress());
		}

		userRepository.save(user);

		log.info("User profile updated successfully for email: {}", email);

		return mapToDTO(user);
	}

	// ---------------- ACTIVATE / DEACTIVATE USER ----------------
	public void updateStatus(Long id, boolean active) {
		if (id == null) {
			throw new IllegalArgumentException("User ID is required");
		}

		log.info("Updating user status for ID: {}", id);

		UserProfile user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

		user.setActive(active);
		userRepository.save(user);

		log.info("User status updated to '{}' for ID: {}", active, id);
	}

	// ---------------- GET ALL USERS (ADMIN) ----------------
	public List<UserResponseDTO> getAllUsers() {
		log.info("Fetching all users");

		List<UserProfile> users = userRepository.findAll();
		if (users.isEmpty()) {
			log.warn("No users found");
			return Collections.emptyList();
		}

		return users.stream().map(this::mapToDTO).toList();
	}

	// ---------------- MAPPER ----------------
	private UserResponseDTO mapToDTO(UserProfile user) {
		return UserResponseDTO.builder().id(user.getId()).email(user.getEmail()).name(user.getName())
				.phone(user.getPhone()).address(user.getAddress()).active(user.isActive()).build();
	}
}