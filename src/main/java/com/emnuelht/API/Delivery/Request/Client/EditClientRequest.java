package com.emnuelht.API.Delivery.Request.Client;

import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.br.CPF;

public class EditClientRequest {
    @NotNull(message = "Nome é Obrigatório!")
    private String name;

    @NotNull(message = "Email é Obrigatório!")
    private String email;

    @NotNull(message = "Telefone é Obrigatório!")
    private String phone;

    @CPF(message = "CPF Inválido!")
    @NotNull(message = "CPF é Obrigatório!")
    private String cpf;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }
}
