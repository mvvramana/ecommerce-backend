package com.ecommerce.order.service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.order.service.dto.OrderRequest;
import com.ecommerce.order.service.dto.OrderResponse;
import com.ecommerce.order.service.dto.UpdateStatusRequest;
import com.ecommerce.order.service.entity.Order;
import com.ecommerce.order.service.exception.InvalidOrderStateException;
import com.ecommerce.order.service.exception.InvalidOrderStatusException;
import com.ecommerce.order.service.exception.OrderNotFoundException;
import com.ecommerce.order.service.service.OrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

	private final OrderService orderService;

	// Place order (USER)
	@PostMapping("/place")
	public ResponseEntity<?> placeOrder(@RequestBody OrderRequest request) {
		try {
			if (request == null) {
				throw new IllegalArgumentException("Order request cannot be null");
			}

			log.info("Request to place order received");

			OrderResponse response = orderService.placeOrder(request);
			return ResponseEntity.ok(response);

		} catch (IllegalArgumentException e) {
			log.error("Invalid request: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error while placing order", e);
			return ResponseEntity.internalServerError().body("Something went wrong");
		}
	}

	// Get orders of logged-in user
	@GetMapping("/my/{email}")
	public ResponseEntity<?> getUserOrders(@PathVariable String email) {
		try {
			if (email == null || email.trim().isEmpty()) {
				throw new IllegalArgumentException("Email cannot be empty");
			}

			log.info("Fetching orders for user: {}", email);

			List<OrderResponse> orders = orderService.getUserOrders(email);
			return ResponseEntity.ok(orders);

		} catch (IllegalArgumentException e) {
			log.error("Invalid request: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error while fetching user orders", e);
			return ResponseEntity.internalServerError().body("Something went wrong");
		}
	}

	// Get all orders (ADMIN)
	@GetMapping("/all")
	public ResponseEntity<?> getAllOrders() {
		try {
			log.info("Fetching all orders (admin)");

			List<OrderResponse> orders = orderService.getAllOrders();
			return ResponseEntity.ok(orders);

		} catch (Exception e) {
			log.error("Error while fetching all orders", e);
			return ResponseEntity.internalServerError().body("Something went wrong");
		}
	}

	// Get order by ID
	@GetMapping("/{id}")
	public ResponseEntity<?> getOrderById(@PathVariable Long id) {
		try {
			if (id == null) {
				throw new IllegalArgumentException("Order ID cannot be null");
			}

			log.info("Fetching order by id: {}", id);

			OrderResponse order = orderService.getOrderById(id);
			return ResponseEntity.ok(order);

		} catch (IllegalArgumentException e) {
			log.error("Invalid request: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error while fetching order by id", e);
			return ResponseEntity.internalServerError().body("Something went wrong");
		}
	}

	// CANCEL ORDER
	@PutMapping("/cancel/{id}")
	public ResponseEntity<?> cancelOrder(@PathVariable Long id) {
		try {
			if (id == null) {
				throw new IllegalArgumentException("Order ID cannot be null");
			}

			log.info("Cancelling order with id: {}", id);

			OrderResponse response = orderService.cancelOrder(id);
			return ResponseEntity.ok(response);

		} catch (IllegalArgumentException e) {
			log.error("Invalid request: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());

		} catch (Exception e) {
			log.error("Error while cancelling order", e);
			return ResponseEntity.internalServerError().body("Something went wrong");
		}
	}

	@PutMapping("/update-status/{id}")
	public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody UpdateStatusRequest request) {
	    try {
	        if (id == null) {
	            throw new IllegalArgumentException("Order ID cannot be null");
	        }

	        if (request == null || request.getStatus() == null) {
	            throw new IllegalArgumentException("Status cannot be null");
	        }

	        log.info("API: Update Order Status called for id: {}", id);

	        Order updatedOrder = orderService.updateOrderStatus(id, request.getStatus());
	        return ResponseEntity.ok(updatedOrder);

	    } catch (IllegalArgumentException e) {
	        log.error("Invalid request: {}", e.getMessage());
	        return ResponseEntity.badRequest().body(e.getMessage());

	    // Catch custom exceptions
	    } catch (OrderNotFoundException e) {
	        log.error("Order not found: {}", e.getMessage());
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

	    } catch (InvalidOrderStateException | InvalidOrderStatusException e) {
	        log.error("Invalid order state/status: {}", e.getMessage());
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());

	    } catch (Exception e) {
	        log.error("Unexpected error while updating order status", e);
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
	    }
	}
}