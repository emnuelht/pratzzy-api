package com.emnuelht.API.Delivery.Response.user;

import java.math.BigDecimal;

public class TopProductResponse {
    private String id;
    private String name;
    private Integer quantity;
    private BigDecimal revenue;

    public TopProductResponse() {
    }

    public TopProductResponse(String id, String name, Integer quantity, BigDecimal revenue) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.revenue = revenue;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
}
