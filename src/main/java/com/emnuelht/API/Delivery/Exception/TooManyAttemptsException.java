package com.emnuelht.API.Delivery.Exception;

/**
 * Exceção lançada quando muitas tentativas de login/validação são detectadas
 */
public class TooManyAttemptsException extends RuntimeException {
    public TooManyAttemptsException(String message) {
        super(message);
    }
}
