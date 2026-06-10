package com.emnuelht.API.Delivery.Models.Store.Products;

import java.math.BigDecimal;

public class Product {
    private String id;
    private String name;
    private String description;
    private BigDecimal amount;
    private BigDecimal amountDiscount;
    private Integer timePrepare;
    private String category;
    private String urlOrder;
    private Boolean active;

//  Getters and Setters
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getAmountDiscount() {
        return amountDiscount;
    }

    public void setAmountDiscount(BigDecimal amountDiscount) {
        this.amountDiscount = amountDiscount;
    }

    public Integer getTimePrepare() {
        return timePrepare;
    }

    public void setTimePrepare(Integer timePrepare) {
        this.timePrepare = timePrepare;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUrlOrder() {
        return urlOrder;
    }

    public void setUrlOrder(String urlOrder) {
        this.urlOrder = urlOrder;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
