package com.emnuelht.API.Delivery.Exception;

import com.emnuelht.API.Delivery.Constants.AuthMessages;
import com.emnuelht.API.Delivery.Response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.Map;

/**
 * Manipulador global de exceções para controladores REST.
 * Centraliza o tratamento de erros e garante respostas consistentes.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, String code, HttpServletRequest request, Object errors) {
        ErrorResponse body = new ErrorResponse(message, code, request != null ? request.getRequestURI() : null, errors);
        return ResponseEntity.status(status).body(body);
    }

    // 401 - Credenciais inválidas
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex, HttpServletRequest request) {
        logger.warn("Tentativa de login com credenciais inválidas");
        return build(HttpStatus.UNAUTHORIZED, AuthMessages.AUTHENTICATION_FAILED, "AUTH_INVALID_CREDENTIALS", request, null);
    }

    // 401 - Falha na autenticação do Spring
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex, HttpServletRequest request) {
        logger.warn("Falha na autenticação: {}", ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, AuthMessages.AUTHENTICATION_FAILED, "AUTH_FAILED", request, null);
    }

    // 401 - Usuário/Cliente não encontrado
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUsernameNotFound(UsernameNotFoundException ex, HttpServletRequest request) {
        logger.warn("Usuário não encontrado: {}", ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, AuthMessages.AUTHENTICATION_FAILED, "USER_NOT_FOUND", request, null);
    }

    // 401 - Token inválido/expirado
    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponse> handleInvalidToken(InvalidTokenException ex, HttpServletRequest request) {
        logger.warn("Token inválido: {}", ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, AuthMessages.SESSION_EXPIRED, "TOKEN_INVALID", request, null);
    }

    // 403 - Email não verificado
    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<ErrorResponse> handleEmailNotVerified(EmailNotVerifiedException ex, HttpServletRequest request) {
        logger.info("Tentativa de login com email não verificado: userId={}", ex.getUserId());
        Map<String, Object> details = Map.of("userId", ex.getUserId());
        return build(HttpStatus.FORBIDDEN, AuthMessages.EMAIL_NOT_VERIFIED, "EMAIL_NOT_VERIFIED", request, details);
    }

    // 429 - Rate limiting
    @ExceptionHandler(TooManyAttemptsException.class)
    public ResponseEntity<ErrorResponse> handleTooManyAttempts(TooManyAttemptsException ex, HttpServletRequest request) {
        logger.warn("Muitas tentativas detectadas: {}", ex.getMessage());
        return build(HttpStatus.TOO_MANY_REQUESTS, AuthMessages.TOO_MANY_ATTEMPTS, "RATE_LIMITED", request, null);
    }

    // 400 - Erros de negócio
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex, HttpServletRequest request) {
        logger.error("Erro de negócio: {}", ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), "BUSINESS_ERROR", request, null);
    }

    // 400 - Validação @Valid em payloads
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));
        ex.getBindingResult().getGlobalErrors().forEach(err -> fieldErrors.put(err.getObjectName(), err.getDefaultMessage()));
        logger.warn("Erro de validação: {}", fieldErrors);
        return build(HttpStatus.BAD_REQUEST, AuthMessages.VALIDATION_ERROR, "VALIDATION_ERROR", request, fieldErrors);
    }

    // 400 - Validação em parâmetros (ex: @RequestParam, @PathVariable)
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> violations = new HashMap<>();
        ex.getConstraintViolations().forEach(v -> violations.put(String.valueOf(v.getPropertyPath()), v.getMessage()));
        logger.warn("Violação de constraints: {}", violations);
        return build(HttpStatus.BAD_REQUEST, AuthMessages.VALIDATION_ERROR, "CONSTRAINT_VIOLATION", request, violations);
    }

    // 400 - Parâmetro obrigatório ausente
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
        Map<String, String> detail = Map.of("parameter", ex.getParameterName());
        return build(HttpStatus.BAD_REQUEST, AuthMessages.INVALID_REQUEST, "MISSING_PARAMETER", request, detail);
    }

    // 400 - Corpo da requisição ausente ou malformado
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMessageNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        String message = ex.getMessage().contains("Required request body is missing") 
            ? "Corpo da requisição é obrigatório" 
            : "Corpo da requisição está malformado";
        return build(HttpStatus.BAD_REQUEST, message, "INVALID_BODY", request, null);
    }

    // 405 - Método HTTP não suportado
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        Map<String, Object> detail = Map.of("method", ex.getMethod());
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Método não suportado", "METHOD_NOT_SUPPORTED", request, detail);
    }

    // 415 - Media type não suportado
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        Map<String, Object> detail = Map.of("contentType", ex.getContentType());
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de conteúdo não suportado", "MEDIA_TYPE_NOT_SUPPORTED", request, detail);
    }

    // 404 - Recurso não encontrado (por mapeamento de estáticos/rotas)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(NoResourceFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Recurso não encontrado", "NOT_FOUND", request, null);
    }

    // 500 - Demais erros
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        logger.error("Erro inesperado: ", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor. Tente novamente mais tarde.", "INTERNAL_ERROR", request, null);
    }
}
