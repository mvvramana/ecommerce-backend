package com.ecommerce.auth.service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.auth.service.entity.User;

public interface AuthRepository extends JpaRepository<User, Long> {
	
    
    boolean existsByEmail(String email);

	Optional<User> findByEmail(String email);

	boolean existsByPhone(String phone);

	Optional<User> findByPhone(String phone);
}