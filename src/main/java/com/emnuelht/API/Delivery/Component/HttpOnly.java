package com.emnuelht.API.Delivery.Component;

import com.emnuelht.API.Delivery.Services.EncryptionService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class HttpOnly {
    // Util
    private final JwtUtil jwtUtil;
    // Service
    private final EncryptionService encryptionService;

    public HttpOnly(
            JwtUtil jwtUtil,
            EncryptionService encryptionService
    ) {
        this.jwtUtil = jwtUtil;
        this.encryptionService = encryptionService;
    }

    public void addRefreshTokenCookie(HttpServletResponse response, String id, String type) throws Exception {
        String refreshToken = jwtUtil.generateRefreshToken(id, type);
        String refreshTokenEncrypted = encryptionService.encryptRefreshToken(refreshToken);
        String nameCookie = type.equals("client") ? "rt" : "srt";
        Cookie cookie = new Cookie(nameCookie, refreshTokenEncrypted);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60); // 7 dias
        // cookie.setSecure(true); // Ativar em produção
        response.addCookie(cookie);
    }

    public void removeRefreshTokenCookie(HttpServletResponse response, String type) {
        String nameCookie = type.equals("client") ? "rt" : "srt";
        Cookie refreshCookie = new Cookie(nameCookie, null);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(0);
        response.addCookie(refreshCookie);
    }
}
