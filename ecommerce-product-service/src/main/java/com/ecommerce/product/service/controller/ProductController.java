package com.ecommerce.product.service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.product.service.dto.ProductRequest;
import com.ecommerce.product.service.entity.Product;
import com.ecommerce.product.service.service.ProductService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/product")
@Slf4j
public class ProductController {

	@Autowired
	private ProductService productService;

	// ADD PRODUCT (ADMIN)
	@PostMapping("/add")
	public ResponseEntity<?> addProduct(@RequestBody ProductRequest request) {
		try {
			if (request == null) {
				throw new IllegalArgumentException("Product request cannot be null");
			}

			log.info("Adding new product: {}", request.getName());
			Product product = productService.addProduct(request);
			return ResponseEntity.ok(product);

		} catch (IllegalArgumentException e) {
			log.error("Invalid input: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error adding product", e);
			return ResponseEntity.internalServerError().body("Failed to add product");
		}
	}

	// GET ALL PRODUCTS (USER + ADMIN)
	@GetMapping("/all")
	public ResponseEntity<?> getAllProducts() {
		try {
			log.info("Fetching all products");
			List<Product> products = productService.getAllProducts();
			return ResponseEntity.ok(products);

		} catch (Exception e) {
			log.error("Error fetching products", e);
			return ResponseEntity.internalServerError().body("Failed to fetch products");
		}
	}

	// GET BY ID
	@GetMapping("/{id}")
	public ResponseEntity<?> getById(@PathVariable Long id) {
		try {
			if (id == null) {
				throw new IllegalArgumentException("Product ID cannot be null");
			}

			log.info("Fetching product by id: {}", id);
			Product product = productService.getProductById(id);
			return ResponseEntity.ok(product);

		} catch (IllegalArgumentException e) {
			log.error("Invalid input: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error fetching product", e);
			return ResponseEntity.internalServerError().body("Failed to fetch product");
		}
	}

	// DELETE PRODUCT (ADMIN)
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
		try {
			if (id == null) {
				throw new IllegalArgumentException("Product ID cannot be null");
			}

			log.info("Deleting product with id: {}", id);
			productService.deleteProduct(id);
			return ResponseEntity.ok("Product deleted successfully");

		} catch (IllegalArgumentException e) {
			log.error("Invalid input: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error deleting product", e);
			return ResponseEntity.internalServerError().body("Failed to delete product");
		}
	}

	// UPDATE PRODUCT (ADMIN)
	@PutMapping("/update/{id}")
	public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody ProductRequest request) {
		try {
			if (id == null || request == null) {
				throw new IllegalArgumentException("Product ID and request cannot be null");
			}

			log.info("Updating product id: {}", id);
			Product updated = productService.updateProduct(id, request);
			return ResponseEntity.ok(updated);

		} catch (IllegalArgumentException e) {
			log.error("Invalid input: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error updating product", e);
			return ResponseEntity.internalServerError().body("Failed to update product");
		}
	}

	// Feign client / total products
	@GetMapping("/count")
	public ResponseEntity<?> getTotalProducts() {
		try {
			log.info("Fetching total product count");
			Long total = productService.getTotalProducts();
			return ResponseEntity.ok(total);

		} catch (Exception e) {
			log.error("Error fetching total products", e);
			return ResponseEntity.internalServerError().body("Failed to get total products");
		}
	}

	// SEARCH API
	@GetMapping("/search")
	public ResponseEntity<?> searchProducts(@RequestParam String keyword) {
		try {
			if (keyword == null || keyword.trim().isEmpty()) {
				throw new IllegalArgumentException("Search keyword cannot be empty");
			}

			log.info("Searching products with keyword: {}", keyword);
			List<Product> results = productService.searchProducts(keyword);
			return ResponseEntity.ok(results);

		} catch (IllegalArgumentException e) {
			log.error("Invalid input: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error searching products", e);
			return ResponseEntity.internalServerError().body("Failed to search products");
		}
	}
}