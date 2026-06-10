package com.emnuelht.API.Delivery.Request.Client;

import com.emnuelht.API.Delivery.Annotation.ClientUniqueEmail;
import com.emnuelht.API.Delivery.Annotation.PasswordMatches;
import com.emnuelht.API.Delivery.Annotation.StrongPassword;
import com.emnuelht.API.Delivery.Interfaces.PasswordConfirmable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

@PasswordMatches
public class RegisterValidateRequest implements PasswordConfirmable {
    @NotBlank(message = "Nome é obrigatório!")
    private String name;

    @NotBlank(message = "Senha é obrigatória!")
    @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres!")
    @StrongPassword
    private String password;

    @NotBlank(message = "Confirmação de senha é obrigatória!")
    private String confirmPassword;

    @ClientUniqueEmail
    @Email(message = "Email inválido!")
    @NotBlank(message = "Email é obrigatório!")
    private String email;

    @NotBlank(message = "Telefone é obrigatória!")
    private String phone;

    @NotBlank(message = "CPF é obrigatório!")
    @CPF(message = "CPF inválido!")
    private String cpf;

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

    public void setPassword(String password) {
        this.password = password;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getConfirmPassword() {
        return confirmPassword;
    }
}
