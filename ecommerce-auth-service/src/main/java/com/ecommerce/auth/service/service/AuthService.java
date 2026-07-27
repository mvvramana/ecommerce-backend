package com.ecommerce.auth.service.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecommerce.auth.service.dto.RegisterRequest;
import com.ecommerce.auth.service.entity.User;
import com.ecommerce.auth.service.entity.UserRequestDTO;
import com.ecommerce.auth.service.event.UserRegistrationEvent;
import com.ecommerce.auth.service.exception.DuplicateResourceException;
import com.ecommerce.auth.service.exception.InvalidCredentialsException;
import com.ecommerce.auth.service.exception.ResourceNotFoundException;
import com.ecommerce.auth.service.producer.UserRegistrationProducer;
import com.ecommerce.auth.service.repository.AuthRepository;
import com.ecommerce.auth.service.repository.UserServiceClient;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

	private final AuthRepository authRepository;
	private final PasswordEncoder passwordEncoder;
	private final UserServiceClient userServiceClient;
	//private final MailService mailService;
	private final UserRegistrationProducer userRegistrationProducer;

	// ===== REGISTER USER =====
	@Transactional
	public void registerUser(RegisterRequest request) {
		log.info("Registering user with email: {}", request.getEmail());

		// Check if email already exists
		if (authRepository.existsByEmail(request.getEmail())) {
			log.error("Email already exists: {}", request.getEmail());
			throw new DuplicateResourceException("Email already exists");
		}

		// Check if phone number already exists
		if (authRepository.existsByPhone(request.getPhone())) {
			log.error("Phone number already exists: {}", request.getPhone());
			throw new DuplicateResourceException("Registration failed: Phone number already registered");
		}

		// ✅ Save new user
		User user = new User();
		user.setName(request.getName());
		user.setEmail(request.getEmail());
		user.setPhone(request.getPhone());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setRole("USER");

		authRepository.save(user);

		// 🔥 Call User Service
		try {
			UserRequestDTO dto = new UserRequestDTO();
			dto.setEmail(user.getEmail());
			dto.setName(user.getName());
			dto.setPhone(user.getPhone());

			userServiceClient.createUser(dto);
			log.info("User profile created in User Service");

		} catch (Exception e) {
			log.error("Failed to create user in User Service: {}", e.getMessage());
			throw new RuntimeException("User registered but profile creation failed");
		}

	/*
	 * // ✅ Send email (SAFE WAY) try { String subject = "Registration Successful!";
	 * String body = "Hi " + user.getName() +
	 * ",\n\nYour registration was successful!\n\nWelcome to our platform.";
	 * 
	 * mailService.sendEmail(user.getEmail(), subject, body);
	 * 
	 * log.info("Registration email sent to {}", user.getEmail());
	 * 
	 * } catch (Exception e) { // ❗ Do NOT break registration if email fails
	 * log.error("Failed to send registration email: {}", e.getMessage()); } }
	 */
		
		// ✅ Publish Kafka event
		try {

			UserRegistrationEvent event = new UserRegistrationEvent(user.getName(), user.getEmail());

			log.info("Publishing registration event for {}", user.getEmail());

			userRegistrationProducer.sendRegistrationEvent(event);

			log.info("Registration event published successfully.");

		} catch (Exception e) {
			// Don't fail registration if Kafka is unavailable
			log.error("Failed to publish registration event: {}", e.getMessage(), e);
		}
	}

	// ===== LOGIN USER =====

	public User login(String email, String password) {
		log.info("Validating user login for email: {}", email);

		User user = authRepository.findByEmail(email).orElseThrow(() -> {
			log.error("User not found with email: {}", email);
			return new ResourceNotFoundException("Invalid email or password");
		});

		// Check password
		if (!passwordEncoder.matches(password, user.getPassword())) {
			log.error("Invalid password for email: {}", email);
			throw new InvalidCredentialsException("Invalid password");
		}

		log.info("User login successful: {}", email);
		return user;
	}
}