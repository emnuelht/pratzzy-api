package com.emnuelht.API.Delivery.Request.Payment;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public class MoneyRequest {
    @NotBlank(message = "Endereço é Obrigatório!")
    private String address;
    private BigDecimal changeAmount;

    // Getters and Setters
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public BigDecimal getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(BigDecimal changeAmount) {
        this.changeAmount = changeAmount;
    }
}
