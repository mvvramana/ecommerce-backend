package com.ecommerce.user.service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecommerce.user.service.entity.UserProfile;

@Repository
public interface UserRepository extends JpaRepository<UserProfile, Long> {

	Optional<UserProfile> findByEmail(String email);

	boolean existsByEmail(String email);

	//long countByCreatedDateBetween(LocalDate start, LocalDate end);
	
	long countByActive(boolean active);
}