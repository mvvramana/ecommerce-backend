package com.ecommerce.order.service.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ecommerce.order.service.dto.OrderItemDTO;
import com.ecommerce.order.service.dto.OrderRequest;
import com.ecommerce.order.service.dto.OrderResponse;
import com.ecommerce.order.service.entity.Order;
import com.ecommerce.order.service.entity.OrderItem;
import com.ecommerce.order.service.entity.OrderStatus;
import com.ecommerce.order.service.event.OrderItemEvent;
import com.ecommerce.order.service.event.OrderPlacedEvent;
import com.ecommerce.order.service.event.OrderStatusUpdatedEvent;
import com.ecommerce.order.service.exception.InvalidOrderStateException;
import com.ecommerce.order.service.exception.InvalidOrderStatusException;
import com.ecommerce.order.service.exception.OrderNotFoundException;
import com.ecommerce.order.service.producer.OrderPlacedProducer;
import com.ecommerce.order.service.producer.OrderStatusProducer;
import com.ecommerce.order.service.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

	private final OrderRepository orderRepository;

	/*
	 * @Autowired private MailService mailService; // make sure you have this
	 */	
	private final OrderPlacedProducer orderPlacedProducer;
	private final OrderStatusProducer orderStatusProducer;

	public OrderResponse placeOrder(OrderRequest request) {
		// ✅ Validate request
		if (request == null) {
			throw new IllegalArgumentException("Order request cannot be null");
		}
		if (request.getUserEmail() == null || request.getUserEmail().trim().isEmpty()) {
			throw new IllegalArgumentException("User email is required");
		}
		if (request.getItems() == null || request.getItems().isEmpty()) {
			throw new IllegalArgumentException("Order must contain at least one item");
		}

		log.info("Placing order for user: {}", request.getUserEmail());

		// ✅ Map items and validate
		List<OrderItem> items = request.getItems().stream().map(i -> {
			if (i.getQuantity() <= 0) {
				throw new IllegalArgumentException("Item quantity must be greater than 0");
			}
			if (i.getPrice() < 0) {
				throw new IllegalArgumentException("Item price cannot be negative");
			}
			return OrderItem.builder().name(i.getName()).price(i.getPrice()).quantity(i.getQuantity()).build();
		}).collect(Collectors.toList());

		double total = items.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
		if (total <= 0) {
			throw new IllegalArgumentException("Total price must be greater than 0");
		}

		// ✅ Save order
		Order order = Order.builder().userEmail(request.getUserEmail()).paymentMethod(request.getPaymentMethod())
				.address(request.getAddress()).status(OrderStatus.PENDING).items(items).totalPrice(total)
				.createdAt(LocalDateTime.now()).build();

		Order savedOrder = orderRepository.save(order);
		log.info("Order placed successfully with ID: {}", savedOrder.getId());

		/*
		 * // ✅ Send confirmation email try { String subject =
		 * "Order Placed Successfully!"; String body = "Hi,\n\nYour order #" +
		 * savedOrder.getId() + " has been placed successfully.\nTotal: ₹" +
		 * savedOrder.getTotalPrice() + "\n\nThank you for shopping with us!";
		 * 
		 * mailService.sendEmail(savedOrder.getUserEmail(), subject, body);
		 * log.info("Order confirmation email sent to {}", savedOrder.getUserEmail()); }
		 * catch (Exception e) {
		 * log.error("Failed to send order confirmation email: {}", e.getMessage()); }
		 * 
		 * 
		 */
		// Publish Kafka Event
		try {
			List<OrderItemEvent> itemEvents = savedOrder.getItems()
			        .stream()
			        .map(item -> OrderItemEvent.builder()
			                .name(item.getName())
			                .quantity(item.getQuantity())
			                .price(item.getPrice())
			                .build())
			        .toList();

			OrderPlacedEvent event = OrderPlacedEvent.builder()
					.orderId(savedOrder.getId())
					.userEmail(savedOrder.getUserEmail())
					.totalPrice(savedOrder.getTotalPrice())
					.paymentMethod(savedOrder.getPaymentMethod())
					.address(savedOrder.getAddress())
					.items(itemEvents).build();

			log.info("Publishing OrderPlacedEvent for Order ID: {}", savedOrder.getId());

			orderPlacedProducer.sendOrderPlacedEvent(event);

			log.info("OrderPlacedEvent published successfully.");

		} catch (Exception e) {
			log.error("Failed to publish OrderPlacedEvent: {}", e.getMessage(), e);
		}
		return mapToResponse(savedOrder);
	}

	public List<OrderResponse> getUserOrders(String email) {

		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("Email cannot be empty");
		}

		log.info("Fetching orders for user: {}", email);

		List<Order> orders = orderRepository.findByUserEmail(email);

		if (orders.isEmpty()) {
			log.warn("No orders found for user: {}", email);
		}

		return orders.stream().map(this::mapToResponse).collect(Collectors.toList());
	}

	public List<OrderResponse> getAllOrders() {
		log.info("Fetching all orders (admin)");

		List<Order> orders = orderRepository.findAll();

		if (orders.isEmpty()) {
			log.warn("No orders found in system");
		}

		return orders.stream().map(this::mapToResponse).collect(Collectors.toList());
	}

	public OrderResponse getOrderById(Long id) {

		if (id == null) {
			throw new IllegalArgumentException("Order ID cannot be null");
		}

		log.info("Fetching order by ID: {}", id);

		Order order = orderRepository.findById(id)
				.orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));

		return mapToResponse(order);
	}

	public OrderResponse cancelOrder(Long id) {

		if (id == null) {
			throw new IllegalArgumentException("Order ID cannot be null");
		}

		log.info("Cancelling order ID: {}", id);

		Order order = orderRepository.findById(id)
				.orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));

		if (order.getStatus() == OrderStatus.DELIVERED) {
			throw new RuntimeException("Delivered order cannot be cancelled");
		}

		if (order.getStatus() == OrderStatus.CANCELLED) {
			throw new RuntimeException("Order already cancelled");
		}

		order.setStatus(OrderStatus.CANCELLED);

		Order updatedOrder = orderRepository.save(order);
		log.info("Order cancelled successfully with ID: {}", id);
		
		// ✅ Send order cancel email using kafka
				OrderStatusUpdatedEvent event =
				        OrderStatusUpdatedEvent.builder()
				                .orderId(updatedOrder.getId())
				                .userEmail(updatedOrder.getUserEmail())
				                .status(updatedOrder.getStatus().name())
				                .build();
				orderStatusProducer.publish(event);

		return mapToResponse(updatedOrder);
	}

	public Order updateOrderStatus(Long orderId, String status) {

		if (orderId == null) {
			throw new IllegalArgumentException("Order ID cannot be null");
		}

		if (status == null || status.trim().isEmpty()) {
			throw new IllegalArgumentException("Status cannot be empty");
		}

		log.info("Updating status for orderId: {} to {}", orderId, status);

		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));

		OrderStatus newStatus;

		try {
			newStatus = OrderStatus.valueOf(status.toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new InvalidOrderStatusException("Invalid status: " + status);
		}

		// 🔥 Business Rules
		if (order.getStatus() == OrderStatus.CANCELLED) {
			throw new InvalidOrderStateException("Cannot update a cancelled order");
		}

		if (order.getStatus() == OrderStatus.DELIVERED) {
			throw new InvalidOrderStateException("Order already delivered");
		}

		// Optional: prevent same status update
		if (order.getStatus() == newStatus) {
			log.warn("Order already in status: {}", newStatus);
			return order;
		}

		order.setStatus(newStatus);
		Order updatedOrder = orderRepository.save(order);
		log.info("Order status updated to {}", newStatus);

		/*
		 * // ✅ Send status update email (wrapped in try-catch to avoid blocking) try {
		 * String subject = "Order Status Updated!"; String body = "Hi,\n\nYour order #"
		 * + updatedOrder.getId() + " status has been updated to: " + newStatus +
		 * "\n\nThank you for shopping with us!";
		 * mailService.sendEmail(updatedOrder.getUserEmail(), subject, body);
		 * log.info("Order status email sent to {}", updatedOrder.getUserEmail()); }
		 * catch (Exception e) { log.error("Failed to send order status email: {}",
		 * e.getMessage()); }
		 */
		
	    // ✅ Send status update email using kafka
		OrderStatusUpdatedEvent event =
		        OrderStatusUpdatedEvent.builder()
		                .orderId(updatedOrder.getId())
		                .userEmail(updatedOrder.getUserEmail())
		                .status(updatedOrder.getStatus().name())
		                .build();

		orderStatusProducer.publish(event);

		return updatedOrder;
	}

	private OrderResponse mapToResponse(Order order) {

		List<OrderItemDTO> items = order.getItems().stream().map(
				i -> OrderItemDTO.builder().name(i.getName()).price(i.getPrice()).quantity(i.getQuantity()).build())
				.collect(Collectors.toList());

		return OrderResponse.builder().id(order.getId()).userEmail(order.getUserEmail())
				.status(order.getStatus().name()).paymentMethod(order.getPaymentMethod()).address(order.getAddress())
				.totalPrice(order.getTotalPrice()).createdAt(order.getCreatedAt()).items(items).build();
	}
}