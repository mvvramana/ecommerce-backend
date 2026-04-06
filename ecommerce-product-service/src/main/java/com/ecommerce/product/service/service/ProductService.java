package com.ecommerce.product.service.service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.product.service.dto.ProductRequest;
import com.ecommerce.product.service.entity.Product;
import com.ecommerce.product.service.exception.ResourceNotFoundException;
import com.ecommerce.product.service.repository.ProductRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ProductService {

	@Autowired
	private ProductRepository productRepository;

	// ---------------- ADD PRODUCT ----------------
	public Product addProduct(ProductRequest request) {
		if (request == null) {
			throw new IllegalArgumentException("Product request cannot be null");
		}

		if (request.getName() == null || request.getName().trim().isEmpty()) {
			throw new IllegalArgumentException("Product name is required");
		}

		log.info("Adding product: {}", request.getName());

		// Price and stock are primitives (int), so no null checks
		Product product = Product.builder().name(request.getName()).description(request.getDescription())
				.price(request.getPrice() >= 0 ? request.getPrice() : 0).category(request.getCategory())
				.stock(request.getStock() >= 0 ? request.getStock() : 0).imageUrl(request.getImageUrl())
				.createdAt(LocalDateTime.now()).build();

		Product saved = productRepository.save(product);

		log.info("Product added successfully with id: {}", saved.getId());
		return saved;
	}

	// ---------------- GET ALL PRODUCTS ----------------
	public List<Product> getAllProducts() {
		log.info("Fetching all products");

		List<Product> products = productRepository.findAll();

		if (products == null || products.isEmpty()) {
			log.warn("No products found");
			return Collections.emptyList();
		}

		log.info("Total products found: {}", products.size());
		return products;
	}

	// ---------------- GET PRODUCT BY ID ----------------
	public Product getProductById(Long id) {
		if (id == null) {
			throw new IllegalArgumentException("Product ID cannot be null");
		}

		log.info("Fetching product with id: {}", id);

		return productRepository.findById(id).orElseThrow(() -> {
			log.error("Product not found: {}", id);
			return new ResourceNotFoundException("Product not found with ID: " + id);
		});
	}

	// ---------------- DELETE PRODUCT ----------------
	public void deleteProduct(Long id) {
		log.info("Deleting product with id: {}", id);

		Product product = getProductById(id);
		productRepository.delete(product);

		log.info("Product deleted successfully: {}", id);
	}

	// ---------------- UPDATE PRODUCT ----------------
	public Product updateProduct(Long id, ProductRequest request) {
		if (id == null || request == null) {
			throw new IllegalArgumentException("Product ID and request cannot be null");
		}

		log.info("Updating product with id: {}", id);

		Product product = getProductById(id);

		product.setName(request.getName() != null ? request.getName() : product.getName());
		product.setDescription(request.getDescription());
		product.setPrice(request.getPrice() >= 0 ? request.getPrice() : product.getPrice());
		product.setCategory(request.getCategory());
		product.setStock(request.getStock() >= 0 ? request.getStock() : product.getStock());
		product.setImageUrl(request.getImageUrl());

		Product updated = productRepository.save(product);

		log.info("Product updated successfully: {}", id);
		return updated;
	}

	// ---------------- TOTAL PRODUCTS ----------------
	public Long getTotalProducts() {
		return productRepository.count();
	}

	// ---------------- SEARCH PRODUCTS ----------------
	public List<Product> searchProducts(String keyword) {
		if (keyword == null || keyword.trim().isEmpty()) {
			log.warn("Search keyword is empty, returning empty list");
			return Collections.emptyList();
		}

		log.info("Searching products with keyword: {}", keyword);
		List<Product> results = productRepository.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(keyword,
				keyword);

		if (results == null || results.isEmpty()) {
			log.info("No products matched the keyword: {}", keyword);
			return Collections.emptyList();
		}

		log.info("Found {} products for keyword: {}", results.size(), keyword);
		return results;
	}
}