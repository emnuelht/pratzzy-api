package com.emnuelht.API.Delivery.Request.Store.Products;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class EditProductRequest {
    @NotBlank(message = "ID é obrigatório!")
    private String id;

    private String urlOrder;

    @NotBlank(message = "Nome é Obrigatório!")
    private String name;

    @NotBlank(message = "Categoria é Obrigatório!")
    private String category;

    @NotBlank(message = "Descrição é Obrigatório!")
    private String description;

    @NotNull(message = "Preço é Obrigatório!")
    private BigDecimal amount;

    private BigDecimal amountDiscount;

    @NotNull(message = "Tempo de Preparo é Obrigatório!")
    private Integer timePrepare;

    private Boolean active;

    //  Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
