package com.emnuelht.API.Delivery.Models.Client.Cart;

import java.math.BigDecimal;

public class CartItem {
    private String id;
    private String clientId;
    private String productId;
    private String urlOrder;
    private String name;
    private Integer quantity;
    private BigDecimal subTotal;
    private String description;
    private BigDecimal priceAtTime;
    private Integer timePrepare;

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getUrlOrder() {
        return urlOrder;
    }

    public void setUrlOrder(String urlOrder) {
        this.urlOrder = urlOrder;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSubTotal() {
        return subTotal;
    }

    public void setSubTotal(BigDecimal subTotal) {
        this.subTotal = subTotal;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPriceAtTime() {
        return priceAtTime;
    }

    public void setPriceAtTime(BigDecimal priceAtTime) {
        this.priceAtTime = priceAtTime;
    }

    public Integer getTimePrepare() {
        return timePrepare;
    }

    public void setTimePrepare(Integer timePrepare) {
        this.timePrepare = timePrepare;
    }
}
