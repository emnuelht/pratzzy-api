package com.emnuelht.API.Delivery.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    private final SecretKey secretKey;

    public JwtUtil(@Value("${aes.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String id, String type) {
        long expiration = 60 * 5 * 1000; // 5 minutos
//        long expiration = 20 * 1000;
        return Jwts.builder()
                .claim("id", id)
                .claim("type", type)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String generateRefreshToken(String id, String type) {
//        long refreshTokenExpirationMs = 60 * 1 * 1000; // 2 minutos *TESTE*
        long refreshTokenExpirationMs = 7 * 24 * 60 * 60 * 1000; // 7 dias
        return Jwts.builder()
                .claim("id", id)
                .claim("type", type)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshTokenExpirationMs))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String generateTokenEmail(String id) {
        long expirationMs = 20 * 60 * 1000;
        return Jwts.builder()
                .claim("id", id)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String extractId(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.get("id", String.class);
        } catch (Exception e) {
            return null; // Retorna null em caso de erro
        }
    }

    public String extractType(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.get("type", String.class);
        } catch (Exception e) {
            return null; // Retorna null em caso de erro
        }
    }

    public boolean isTokenValid(String token, String id) {
        try {
            Claims claims = parseToken(token);
            return claims.get("id").equals(id) && !isTokenExpired(token);
        } catch (Exception e) {
            return false; // Retorna falso em caso de erro
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            return parseToken(token).getExpiration().before(new Date());
        } catch (Exception e) {
            return true; // Considera expirado em caso de erro
        }
    }

    public boolean isRefreshTokenValid(String token, String userId) {
        try {
            Claims claims = parseToken(token);
            return claims.get("id").equals(userId) && !isRefreshTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isRefreshTokenExpired(String token) {
        try {
            return parseToken(token).getExpiration().before(new Date());
        } catch (Exception e) {
            return true; // Considera expirado em caso de erro
        }
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
