package com.emnuelht.API.Delivery.Exception;

/**
 * Exceção lançada quando o usuário ou cliente está bloqueado
 */
public class BlockedUserException extends RuntimeException {
    public BlockedUserException() {
        super("Usuário ou cliente bloqueado. Entre em contato com o suporte.");
    }

    public BlockedUserException(String message) {
        super(message);
    }
}
