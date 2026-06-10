package com.emnuelht.API.Delivery.Exception;

/**
 * Exceção lançada quando um email não foi verificado
 */
public class EmailNotVerifiedException extends RuntimeException {
    private final String userId;

    public EmailNotVerifiedException(String userId) {
        super("Email não verificado");
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }
}
