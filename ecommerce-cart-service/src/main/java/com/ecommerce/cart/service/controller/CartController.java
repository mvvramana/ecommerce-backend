package com.ecommerce.cart.service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.cart.service.dto.CartItemRequest;
import com.ecommerce.cart.service.entity.Cart;
import com.ecommerce.cart.service.service.CartService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/cart")
@Slf4j
public class CartController {

	@Autowired
	private CartService cartService;

	// --------------------------
	// Utility method
	// --------------------------
	private String getUserEmail(String userEmail) {
		if (userEmail == null || userEmail.trim().isEmpty()) {
			throw new IllegalArgumentException("User email is missing in header");
		}
		return userEmail;
	}

	@PostMapping("/add")
	public ResponseEntity<?> addToCart(@RequestHeader("user-email") String userEmail,
			@RequestBody CartItemRequest request) {
		try {
			log.info("Adding item to cart for user: {}", userEmail);

			Cart cart = cartService.addToCart(getUserEmail(userEmail), request);
			return ResponseEntity.ok(cart);

		} catch (IllegalArgumentException e) {
			log.error("Invalid request: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error while adding to cart", e);
			return ResponseEntity.internalServerError().body("Something went wrong");
		}
	}

	@GetMapping
	public ResponseEntity<?> getCart(@RequestHeader("user-email") String userEmail) {
		try {
			log.info("Fetching cart for user: {}", userEmail);

			Cart cart = cartService.getCart(getUserEmail(userEmail));
			return ResponseEntity.ok(cart);

		} catch (IllegalArgumentException e) {
			log.error("Invalid request: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error while fetching cart", e);
			return ResponseEntity.internalServerError().body("Something went wrong");
		}
	}

	@PutMapping("/update")
	public ResponseEntity<?> updateQuantity(@RequestHeader("user-email") String userEmail, @RequestParam Long productId,
			@RequestParam int quantity) {
		try {
			if (quantity <= 0) {
				throw new IllegalArgumentException("Quantity must be greater than 0");
			}

			log.info("Updating cart item. User: {}, ProductId: {}, Quantity: {}", userEmail, productId, quantity);

			Cart cart = cartService.updateQuantity(getUserEmail(userEmail), productId, quantity);
			return ResponseEntity.ok(cart);

		} catch (IllegalArgumentException e) {
			log.error("Invalid request: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error while updating cart", e);
			return ResponseEntity.internalServerError().body("Something went wrong");
		}
	}

	@DeleteMapping("/remove/{productId}")
	public ResponseEntity<?> removeItem(@RequestHeader("user-email") String userEmail, @PathVariable Long productId) {
		try {
			log.info("Removing item from cart. User: {}, ProductId: {}", userEmail, productId);

			Cart cart = cartService.removeItem(getUserEmail(userEmail), productId);
			return ResponseEntity.ok(cart);

		} catch (IllegalArgumentException e) {
			log.error("Invalid request: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error while removing item", e);
			return ResponseEntity.internalServerError().body("Something went wrong");
		}
	}

	@DeleteMapping("/clear")
	public ResponseEntity<?> clearCart(@RequestHeader("user-email") String userEmail) {
		try {
			log.info("Clearing cart for user: {}", userEmail);

			cartService.clearCart(getUserEmail(userEmail));
			return ResponseEntity.ok("Cart cleared successfully");

		} catch (IllegalArgumentException e) {
			log.error("Invalid request: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error while clearing cart", e);
			return ResponseEntity.internalServerError().body("Something went wrong");
		}
	}
}