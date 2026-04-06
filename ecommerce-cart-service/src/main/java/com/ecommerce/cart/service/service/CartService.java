package com.ecommerce.cart.service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.cart.service.dto.CartItemRequest;
import com.ecommerce.cart.service.dto.ProductResponseDTO;
import com.ecommerce.cart.service.entity.Cart;
import com.ecommerce.cart.service.entity.CartItem;
import com.ecommerce.cart.service.exception.ProductNotFoundException;
import com.ecommerce.cart.service.repository.CartRepository;
import com.ecommerce.cart.service.repository.ProductClient;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CartService {

	@Autowired
	private CartRepository cartRepository;

	@Autowired
	private ProductClient productClient; // Feign client

	// Get or create cart
	public Cart getOrCreateCart(String email) {
		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("User email cannot be null or empty");
		}

		log.info("Fetching cart for user: {}", email);

		return cartRepository.findByUserEmail(email).orElseGet(() -> {
			log.info("Creating new cart for user: {}", email);
			Cart cart = new Cart();
			cart.setUserEmail(email);
			return cartRepository.save(cart);
		});
	}

	// Add to cart
	public Cart addToCart(String email, CartItemRequest request) {

		if (request == null || request.getProductId() == null) {
			throw new IllegalArgumentException("ProductId cannot be null");
		}

		if (request.getQuantity() <= 0) {
			throw new IllegalArgumentException("Quantity must be greater than 0");
		}

		log.info("Adding product {} to cart for user {}", request.getProductId(), email);

		Cart cart = getOrCreateCart(email);

		CartItem existing = cart.getItems().stream().filter(item -> item.getProductId().equals(request.getProductId()))
				.findFirst().orElse(null);

		if (existing != null) {
			existing.setQuantity(existing.getQuantity() + request.getQuantity());
		} else {

			// 🔥 CALL PRODUCT SERVICE (Feign)
			ProductResponseDTO product;
			try {
				product = productClient.getProductById(request.getProductId());
			} catch (Exception e) {
				log.error("Error calling product service for productId {}", request.getProductId(), e);
				throw new RuntimeException("Unable to fetch product details");
			}

			if (product == null) {
				throw new ProductNotFoundException("Product not found with id: " + request.getProductId());
			}

			CartItem item = new CartItem();
			item.setProductId(product.getId());
			item.setProductName(product.getName());
			item.setPrice(product.getPrice());
			item.setQuantity(request.getQuantity());
			item.setImageUrl(product.getImageUrl());
			item.setCart(cart);

			cart.getItems().add(item);
		}

		return cartRepository.save(cart);
	}

	// Get cart
	public Cart getCart(String email) {
		log.info("Getting cart for user {}", email);
		return getOrCreateCart(email);
	}

	// Update quantity
	public Cart updateQuantity(String email, Long productId, int quantity) {

		if (productId == null) {
			throw new IllegalArgumentException("ProductId cannot be null");
		}

		if (quantity <= 0) {
			throw new IllegalArgumentException("Quantity must be greater than 0");
		}

		log.info("Updating quantity for product {} for user {}", productId, email);

		Cart cart = getOrCreateCart(email);

		boolean found = false;

		for (CartItem item : cart.getItems()) {
			if (item.getProductId().equals(productId)) {
				item.setQuantity(quantity);
				found = true;
				break;
			}
		}

		if (!found) {
			throw new RuntimeException("Product not found in cart");
		}

		return cartRepository.save(cart);
	}

	// Remove item
	public Cart removeItem(String email, Long productId) {

		if (productId == null) {
			throw new IllegalArgumentException("ProductId cannot be null");
		}

		log.info("Removing product {} from cart for user {}", productId, email);

		Cart cart = getOrCreateCart(email);

		boolean removed = cart.getItems().removeIf(item -> item.getProductId().equals(productId));

		if (!removed) {
			throw new RuntimeException("Product not found in cart");
		}

		return cartRepository.save(cart);
	}

	// Clear cart
	public void clearCart(String email) {
		log.info("Clearing cart for user {}", email);

		Cart cart = getOrCreateCart(email);

		if (cart.getItems().isEmpty()) {
			log.warn("Cart already empty for user {}", email);
		}

		cart.getItems().clear();
		cartRepository.save(cart);
	}
}