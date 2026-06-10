package com.emnuelht.API.Delivery.Exception;

/**
 * Exceção lançada quando credenciais de autenticação são inválidas
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Falha na autenticação");
    }

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
