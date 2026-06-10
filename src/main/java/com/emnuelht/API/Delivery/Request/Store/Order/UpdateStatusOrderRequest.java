package com.emnuelht.API.Delivery.Request.Store.Order;

import jakarta.validation.constraints.NotBlank;

public class UpdateStatusOrderRequest {
    @NotBlank(message = "Id é Obrigatório!")
    private String id;

    @NotBlank(message = "Status é Obrigatório!")
    private String status;

    private String message;

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
