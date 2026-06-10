package com.emnuelht.API.Delivery.Request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CartRequest {
    @NotBlank(message = "Id do produto é obrigatório!")
    private String productId;

    @NotNull(message = "Quantidade é obrigatório!")
    @Min(value = 1, message = "Quantidade deve ser no mínimo 1!")
    private Integer quantity;

    @NotNull(message = "Valor é obrigatório!")
    private BigDecimal priceAtTime;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPriceAtTime() {
        return priceAtTime;
    }

    public void setPriceAtTime(BigDecimal priceAtTime) {
        this.priceAtTime = priceAtTime;
    }
}
