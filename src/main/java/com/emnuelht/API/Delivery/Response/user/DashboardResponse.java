package com.emnuelht.API.Delivery.Response.user;

import java.math.BigDecimal;
import java.util.List;

public class DashboardResponse {
	private BigDecimal totalRevenue;
	private Integer totalOrders;
	private BigDecimal averageTicket;
	private Long pendingPayment;
	private Long delivered;
	private Long preparing;
	private Long delivering;
	private Long cancelled;
	private List<SalesDayResponse> salesLast7Days;
	private List<TopProductResponse> topProducts;
	private PaymentMethodsResponse paymentMethods;
	private BigDecimal deliveryFee;
	private BigDecimal freeDeliveryThreshold;
	private Integer deliveryTimeMin;
	private Integer deliveryTimeMax;

	public DashboardResponse() {
	}

	public DashboardResponse(BigDecimal totalRevenue, Integer totalOrders, BigDecimal averageTicket,
							 Long pendingPayment, Long delivered, Long preparing, Long delivering, Long cancelled,
							 List<SalesDayResponse> salesLast7Days, List<TopProductResponse> topProducts,
							 PaymentMethodsResponse paymentMethods, BigDecimal deliveryFee,
							 BigDecimal freeDeliveryThreshold, Integer deliveryTimeMin, Integer deliveryTimeMax) {
		this.totalRevenue = totalRevenue;
		this.totalOrders = totalOrders;
		this.averageTicket = averageTicket;
		this.pendingPayment = pendingPayment;
		this.delivered = delivered;
		this.preparing = preparing;
		this.delivering = delivering;
		this.cancelled = cancelled;
		this.salesLast7Days = salesLast7Days;
		this.topProducts = topProducts;
		this.paymentMethods = paymentMethods;
		this.deliveryFee = deliveryFee;
		this.freeDeliveryThreshold = freeDeliveryThreshold;
		this.deliveryTimeMin = deliveryTimeMin;
		this.deliveryTimeMax = deliveryTimeMax;
	}

	public BigDecimal getTotalRevenue() {
		return totalRevenue;
	}

	public void setTotalRevenue(BigDecimal totalRevenue) {
		this.totalRevenue = totalRevenue;
	}

	public Integer getTotalOrders() {
		return totalOrders;
	}

	public void setTotalOrders(Integer totalOrders) {
		this.totalOrders = totalOrders;
	}

	public BigDecimal getAverageTicket() {
		return averageTicket;
	}

	public void setAverageTicket(BigDecimal averageTicket) {
		this.averageTicket = averageTicket;
	}

	public Long getPendingPayment() {
		return pendingPayment;
	}

	public void setPendingPayment(Long pendingPayment) {
		this.pendingPayment = pendingPayment;
	}

	public Long getDelivered() {
		return delivered;
	}

	public void setDelivered(Long delivered) {
		this.delivered = delivered;
	}

	public Long getPreparing() {
		return preparing;
	}

	public void setPreparing(Long preparing) {
		this.preparing = preparing;
	}

	public Long getDelivering() {
		return delivering;
	}

	public void setDelivering(Long delivering) {
		this.delivering = delivering;
	}

	public Long getCancelled() {
		return cancelled;
	}

	public void setCancelled(Long cancelled) {
		this.cancelled = cancelled;
	}

	public List<SalesDayResponse> getSalesLast7Days() {
		return salesLast7Days;
	}

	public void setSalesLast7Days(List<SalesDayResponse> salesLast7Days) {
		this.salesLast7Days = salesLast7Days;
	}

	public List<TopProductResponse> getTopProducts() {
		return topProducts;
	}

	public void setTopProducts(List<TopProductResponse> topProducts) {
		this.topProducts = topProducts;
	}

	public PaymentMethodsResponse getPaymentMethods() {
		return paymentMethods;
	}

	public void setPaymentMethods(PaymentMethodsResponse paymentMethods) {
		this.paymentMethods = paymentMethods;
	}

	public BigDecimal getDeliveryFee() {
		return deliveryFee;
	}

	public void setDeliveryFee(BigDecimal deliveryFee) {
		this.deliveryFee = deliveryFee;
	}

	public BigDecimal getFreeDeliveryThreshold() {
		return freeDeliveryThreshold;
	}

	public void setFreeDeliveryThreshold(BigDecimal freeDeliveryThreshold) {
		this.freeDeliveryThreshold = freeDeliveryThreshold;
	}

	public Integer getDeliveryTimeMin() {
		return deliveryTimeMin;
	}

	public void setDeliveryTimeMin(Integer deliveryTimeMin) {
		this.deliveryTimeMin = deliveryTimeMin;
	}

	public Integer getDeliveryTimeMax() {
		return deliveryTimeMax;
	}

	public void setDeliveryTimeMax(Integer deliveryTimeMax) {
		this.deliveryTimeMax = deliveryTimeMax;
	}
}
