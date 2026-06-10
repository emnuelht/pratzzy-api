package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Component.JwtUtil;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private final JwtUtil jwtUtil;

    public TokenService(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    public String generateNewAccessToken(String refreshToken) {
        String id = jwtUtil.extractId(refreshToken);
        String type = jwtUtil.extractType(refreshToken);
        return jwtUtil.generateToken(id, type);
    }

    public String extractIdToken(String token) {
        String id = jwtUtil.extractId(token);
        if (id == null) {
            throw new IllegalArgumentException("ID extraído do token é nulo");
        }
        return id;
    }
}
