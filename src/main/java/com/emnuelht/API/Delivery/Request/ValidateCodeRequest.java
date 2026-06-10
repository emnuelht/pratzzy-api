package com.emnuelht.API.Delivery.Request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ValidateCodeRequest {
    @NotBlank(message = "Id é obrigatório")
    private String id;

    @NotNull(message = "Code é obrigatório!")
    @Min(value = 10000000, message = "O código deve ter 8 dígitos")
    @Max(value = 99999999, message = "O código deve ter 8 dígitos")
    private Integer code;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}
