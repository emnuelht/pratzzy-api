package com.emnuelht.API.Delivery.Response.user;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SalesDayResponse {
    private LocalDate date;
    private BigDecimal revenue;
    private Integer orders;

    public SalesDayResponse() {
    }

    public SalesDayResponse(LocalDate date, BigDecimal revenue, Integer orders) {
        this.date = date;
        this.revenue = revenue;
        this.orders = orders;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }

    public Integer getOrders() {
        return orders;
    }

    public void setOrders(Integer orders) {
        this.orders = orders;
    }
}
