package com.ecommerce.user.service.dto;

public class DashboardResponse {

	// User Service
	private long totalUsers;
	private long activeUsers;
	private long inactiveUsers;

	// Product Service
	private long totalProducts;

	// Order Service
	private long totalOrders;
	private long pendingOrders;
	private long deliveredOrders;
	private double revenueSummary;
	private long newOrdersThisMonth;

	// Getters and Setters
	public long getTotalUsers() {
		return totalUsers;
	}

	public void setTotalUsers(long totalUsers) {
		this.totalUsers = totalUsers;
	}

	public long getActiveUsers() {
		return activeUsers;
	}

	public void setActiveUsers(long activeUsers) {
		this.activeUsers = activeUsers;
	}

	public long getInactiveUsers() {
		return inactiveUsers;
	}

	public void setInactiveUsers(long inactiveUsers) {
		this.inactiveUsers = inactiveUsers;
	}

	public long getTotalProducts() {
		return totalProducts;
	}

	public void setTotalProducts(long totalProducts) {
		this.totalProducts = totalProducts;
	}

	public long getTotalOrders() {
		return totalOrders;
	}

	public void setTotalOrders(long totalOrders) {
		this.totalOrders = totalOrders;
	}

	public long getPendingOrders() {
		return pendingOrders;
	}

	public void setPendingOrders(long pendingOrders) {
		this.pendingOrders = pendingOrders;
	}

	public long getDeliveredOrders() {
		return deliveredOrders;
	}

	public void setDeliveredOrders(long deliveredOrders) {
		this.deliveredOrders = deliveredOrders;
	}

	public double getRevenueSummary() {
		return revenueSummary;
	}

	public void setRevenueSummary(double revenueSummary) {
		this.revenueSummary = revenueSummary;
	}

	public long getNewOrdersThisMonth() {
		return newOrdersThisMonth;
	}

	public void setNewOrdersThisMonth(long newOrdersThisMonth) {
		this.newOrdersThisMonth = newOrdersThisMonth;
	}
}