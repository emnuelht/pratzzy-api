package com.emnuelht.API.Delivery.Request;

import com.emnuelht.API.Delivery.Annotation.StrongPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RedefinitionPasswordRequest {
    @NotBlank(message = "Senha é obrigatória!")
    @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres!")
    @StrongPassword
    private String password;

    @NotBlank(message = "Confirmação de senha é obrigatória!")
    private String confirmPassword;

    @NotBlank(message = "Código é obrigatório!")
    private String code;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
