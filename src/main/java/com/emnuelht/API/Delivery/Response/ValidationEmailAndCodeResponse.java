package com.emnuelht.API.Delivery.Response;

public class ValidationEmailAndCodeResponse {
    private Boolean isEmailVerified;
    private Boolean code;
    private String email;

    public ValidationEmailAndCodeResponse(Boolean isEmailVerified, Boolean code, String email) {
        this.isEmailVerified = isEmailVerified;
        this.code = code;
        this.email = email;
    }

    public Boolean getEmailVerified() {
        return isEmailVerified;
    }

    public void setEmailVerified(Boolean emailVerified) {
        isEmailVerified = emailVerified;
    }

    public Boolean getCode() {
        return code;
    }

    public void setCode(Boolean code) {
        this.code = code;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
