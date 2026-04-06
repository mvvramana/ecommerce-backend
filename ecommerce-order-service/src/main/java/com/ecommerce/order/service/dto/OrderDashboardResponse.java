package com.ecommerce.order.service.dto;

import java.io.Serializable;

public class OrderDashboardResponse implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private long totalOrders;
	private long pendingOrders;
	private long deliveredOrders;
	private double revenue;
	private long newOrdersThisMonth;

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

	public double getRevenue() {
		return revenue;
	}

	public void setRevenue(double revenue) {
		this.revenue = revenue;
	}

	public long getNewOrdersThisMonth() {
		return newOrdersThisMonth;
	}

	public void setNewOrdersThisMonth(long newOrdersThisMonth) {
		this.newOrdersThisMonth = newOrdersThisMonth;
	}
}
