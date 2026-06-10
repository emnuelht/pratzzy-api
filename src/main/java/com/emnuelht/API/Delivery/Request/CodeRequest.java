package com.emnuelht.API.Delivery.Request;

import jakarta.validation.constraints.NotBlank;

public class CodeRequest {
    @NotBlank(message = "Código é obrigatório!")
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
