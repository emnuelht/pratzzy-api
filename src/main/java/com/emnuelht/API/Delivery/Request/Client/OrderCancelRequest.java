package com.emnuelht.API.Delivery.Request.Client;

import jakarta.validation.constraints.NotBlank;

public class OrderCancelRequest {
    @NotBlank(message = "Messagem é Obrigatória!")
    private String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
