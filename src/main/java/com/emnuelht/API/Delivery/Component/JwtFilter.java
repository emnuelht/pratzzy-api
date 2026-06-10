package com.emnuelht.API.Delivery.Component;

import com.emnuelht.API.Delivery.Repository.ClientRepository;
import com.emnuelht.API.Delivery.Repository.UserRepository;
import com.emnuelht.API.Delivery.Services.DecryptionService;
import com.emnuelht.API.Delivery.Services.LoadClientService;
import com.emnuelht.API.Delivery.Services.LoadUserService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.annotation.Nullable;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {
    // Util
    private final JwtUtil jwtUtil;
    // Service
    private final LoadUserService loadUserService;
    private final LoadClientService loadClientService;
    private final DecryptionService decryptionService;
    // Repository
    private final UserRepository userRepository;
    private final ClientRepository clientRepository;

    public JwtFilter(
            JwtUtil jwtUtil,
            LoadUserService loadUserService,
            LoadClientService loadClientService,
            UserRepository userRepository,
            ClientRepository clientRepository,
            DecryptionService decryptionService
    ) {
        this.jwtUtil = jwtUtil;
        this.loadUserService = loadUserService;
        this.loadClientService = loadClientService;
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.decryptionService = decryptionService;
    }

    @Override
    protected void doFilterInternal(@Nullable HttpServletRequest request, @Nullable HttpServletResponse response, @Nullable FilterChain filterChain) throws ServletException, IOException {
        if (request == null || response == null || filterChain == null) {
            return;
        }

        try {
            String authHeader = request.getHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                String id = jwtUtil.extractId(token);
                String type = jwtUtil.extractType(token);

                if ("user".equalsIgnoreCase(type)) {
                    userRepository.findById(id).ifPresent(user -> {
                        try {
                            authenticate(decryptionService.decryptEmail(user.getEmail()), token, request, loadUserService);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    });
                } else if ("client".equalsIgnoreCase(type)) {
                    clientRepository.findById(id).ifPresent(client -> {
                        try {
                            authenticate(decryptionService.decryptEmail(client.getEmail()), token, request, loadClientService);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    });
                }
            }
            filterChain.doFilter(request, response);
        } catch (ExpiredJwtException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Token expirado\"}");
        } catch (JwtException e) { // token inválido ou assinatura errada
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Token inválido\"}");
        } catch (Exception e) {
            filterChain.doFilter(request, response);
        }
    }

    private void authenticate(String email, String token, HttpServletRequest request, UserDetailsService service) {
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = service.loadUserByUsername(email);
            if (jwtUtil.isTokenValid(token, jwtUtil.extractId(token))) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
    }

}
