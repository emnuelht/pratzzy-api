package com.emnuelht.API.Delivery.Exception;

/**
 * Exceção lançada quando um token JWT é inválido ou expirado
 */
public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String message) {
        super(message);
    }

    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}
