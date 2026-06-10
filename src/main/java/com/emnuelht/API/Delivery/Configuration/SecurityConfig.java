package com.emnuelht.API.Delivery.Configuration;

import com.emnuelht.API.Delivery.Component.JwtFilter;
import com.emnuelht.API.Delivery.ConfigAuthentication.ClientAuthenticationToken;
import com.emnuelht.API.Delivery.Response.ErrorResponse;
import com.emnuelht.API.Delivery.Services.LoadClientService;
import com.emnuelht.API.Delivery.Services.LoadUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import jakarta.servlet.http.HttpServletResponse;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    @Autowired
    private JwtFilter jwtFilter;
    @Autowired
    private LoadUserService loadUserService;
    @Autowired
    private LoadClientService loadClientService;
    @Autowired
    private ObjectMapper objectMapper;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                // Admin auth endpoints (cobertura completa)
                                "/api/admin/user/auth/**",
                                // Client auth endpoints (cobertura completa)
                                "/api/client/auth/**",
                                // Public endpoints publuc
                                "/api/public/**",
                                // Public file uploads (static files)
                                "/uploads/**",
                                // Public callbacks/webhooks
                                "/oauth/callback",
                                "/pl/**",
                                "/webhook/**",
                                "/error")
                        .permitAll()
                        .anyRequest().authenticated())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .headers(headers -> headers
                        .xssProtection(Customizer.withDefaults())
                        .contentSecurityPolicy(
                                csp -> csp.policyDirectives("default-src 'self'"))
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny)
                        .contentTypeOptions(Customizer.withDefaults())
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000)))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            logger.warn("Tentativa de acesso não autenticado: {} {}",
                                    request.getMethod(), request.getRequestURI());

                            ErrorResponse errorResponse = new ErrorResponse(
                                    "Acesso não autorizado. Token ausente ou inválido.",
                                    "UNAUTHORIZED",
                                    request.getRequestURI(),
                                    null);

                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write(
                                    objectMapper.writeValueAsString(errorResponse));
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            logger.warn("Tentativa de acesso negado: {} {} - User: {}",
                                    request.getMethod(),
                                    request.getRequestURI(),
                                    request.getUserPrincipal() != null
                                            ? request.getUserPrincipal()
                                            .getName()
                                            : "anonymous");

                            ErrorResponse errorResponse = new ErrorResponse(
                                    "Acesso negado. Você não tem permissão para este recurso.",
                                    "FORBIDDEN",
                                    request.getRequestURI(),
                                    null);

                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write(
                                    objectMapper.writeValueAsString(errorResponse));
                        }))
                .build();
    }

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173", "https://pratzzy.com.br"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        // Headers específicos em vez de "*" para maior segurança
        config.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "Accept",
                "X-Requested-With",
                "Origin"));
        config.setExposedHeaders(Arrays.asList(
                "Authorization",
                "Content-Disposition"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L); // Cache preflight por 1 hora

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }

    @SuppressWarnings("deprecation")
    @Bean
    public AuthenticationProvider userAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(loadUserService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @SuppressWarnings("deprecation")
    @Bean
    public AuthenticationProvider clientAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider() {
            @Override
            public boolean supports(Class<?> authentication) {
                return ClientAuthenticationToken.class.isAssignableFrom(authentication);
            }
        };
        provider.setUserDetailsService(loadClientService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationProvider userAuthenticationProvider,
            AuthenticationProvider clientAuthenticationProvider) {
        return new ProviderManager(List.of(clientAuthenticationProvider, userAuthenticationProvider));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt com 12 rounds (mais seguro que o padrão 10)
        return new BCryptPasswordEncoder(12);
    }
}
