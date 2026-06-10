package com.emnuelht.API.Delivery.ConfigAuthentication;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

public class ClientAuthenticationToken extends UsernamePasswordAuthenticationToken {
    public ClientAuthenticationToken(Object principal, Object credentials) {
        super(principal, credentials);
    }
}
