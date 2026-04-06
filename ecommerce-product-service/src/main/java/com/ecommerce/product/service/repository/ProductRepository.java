package com.ecommerce.product.service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.product.service.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
	
	// Search by product name (ignore case)
	List<Product> findByNameContainingIgnoreCase(String keyword);

	// Optional (better search: name OR category)
	List<Product> findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(String name, String category);
}