package com.emnuelht.API.Delivery.Request;

import jakarta.validation.constraints.NotBlank;

public class ClientIdRequest {
    @NotBlank(message = "Id é obrigatório!")
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
