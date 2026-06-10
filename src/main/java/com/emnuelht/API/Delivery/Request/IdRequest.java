package com.emnuelht.API.Delivery.Request;

import jakarta.validation.constraints.NotBlank;

public class IdRequest {
    @NotBlank(message = "ID é Obrigatório!")
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
