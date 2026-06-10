package com.emnuelht.API.Delivery.Request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.br.CPF;

import java.math.BigDecimal;

public class PixPaymentRequest {
    @NotBlank(message = "Primeiro Nome é obrigatório!")
    private String firstName;

    @NotBlank(message = "Último Nome é obrigatório!")
    private String lastName;

    @Email(message = "Email inválido!")
    @NotBlank(message = "Email é obrigatório!")
    private String email;

    @CPF(message = "CPF inválido!")
    @NotBlank(message = "CPF é obrigatório!")
    private String cpf;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }
}
