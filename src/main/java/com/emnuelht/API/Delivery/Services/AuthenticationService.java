package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Component.ClientMapper;
import com.emnuelht.API.Delivery.Component.HttpOnly;
import com.emnuelht.API.Delivery.Component.UserMapper;
import com.emnuelht.API.Delivery.ConfigAuthentication.ClientAuthenticationToken;
import com.emnuelht.API.Delivery.Custom.CustomClientDetails;
import com.emnuelht.API.Delivery.Custom.CustomUserDetails;
import com.emnuelht.API.Delivery.Entity.ClientEntity;
import com.emnuelht.API.Delivery.Entity.UserEntity;
import com.emnuelht.API.Delivery.Exception.BlockedUserException;
import com.emnuelht.API.Delivery.Exception.EmailNotVerifiedException;
import com.emnuelht.API.Delivery.Exception.InvalidCredentialsException;
import com.emnuelht.API.Delivery.Repository.ClientRepository;
import com.emnuelht.API.Delivery.Repository.UserRepository;
import com.emnuelht.API.Delivery.Request.*;
import com.emnuelht.API.Delivery.Request.User.RegisterValidateRequest;
import com.emnuelht.API.Delivery.Response.ErrorResponse;
import com.emnuelht.API.Delivery.Response.HttpResponse;
import com.emnuelht.API.Delivery.Response.ValidationEmailAndCodeResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * Serviço dedicado à lógica de autenticação
 * Separa a lógica de negócio do controller
 */
@Service
public class AuthenticationService {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);

    //  Manager
    private final AuthenticationManager authenticationManager;
    //  Mapper
    private final UserMapper userMapper;
    private final ClientMapper clientMapper;
    //  Service
    private final TokenService tokenService;
    private final EmailService emailService;
    private final EncryptionService encryptionService;
    private final RateLimitService rateLimitService;
    private final ValidationService validationService;
    private final DecryptionService decryptionService;
    private final EventLogService eventLogService;
    private final AuditLogService auditLogService;
    //  HttpOnly
    private final HttpOnly httpOnly;
    //  Repository
    private final UserRepository userRepository;
    private final ClientRepository clientRepository;

    public AuthenticationService(
            AuthenticationManager authenticationManager,
            TokenService tokenService,
            EmailService emailService,
            EncryptionService encryptionService,
            HttpOnly httpOnly,
            RateLimitService rateLimitService,
            ValidationService validationService,
            UserRepository userRepository,
            UserMapper userMapper,
            DecryptionService decryptionService,
            ClientMapper clientMapper,
            ClientRepository clientRepository,
            EventLogService eventLogService,
            AuditLogService auditLogService
    ) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.emailService = emailService;
        this.encryptionService = encryptionService;
        this.httpOnly = httpOnly;
        this.rateLimitService = rateLimitService;
        this.validationService = validationService;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.decryptionService = decryptionService;
        this.clientMapper = clientMapper;
        this.clientRepository = clientRepository;
        this.eventLogService = eventLogService;
        this.auditLogService = auditLogService;
    }

    /**
     * Realiza o login do usuário
     */
    public ResponseEntity<?> loginUser(String email, String password, HttpServletResponse response) throws Exception {
        // Verifica rate limiting antes de tentar autenticar
        rateLimitService.checkLoginAttempt(email);

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            UserEntity user = userDetails.getUsersEntity();

            // Verifica se o usuário está bloqueado
            if (Boolean.TRUE.equals(user.getBlocked())) {
                logger.warn("Tentativa de login para usuário bloqueado: {}", user.getId());
                eventLogService.logEvent(
                    "WARN",
                    "AuthenticationService.loginUser",
                    "Tentativa de login para usuário bloqueado",
                    "Usuário ID: " + user.getId(),
                    user.getId()
                );
                auditLogService.createLog(
                    user.getId(),
                    "LOGIN",
                    "AUTH",
                    "Tentativa de login bloqueada para usuário.",
                    "Email: " + email,
                    "BLOCKED"
                );
                throw new BlockedUserException();
            }

            logger.info("Login bem-sucedido para usuário: {}", user.getId());

            eventLogService.logEvent(
                "INFO",
                "AuthenticationService.loginUser",
                "Login bem-sucedido para usuário",
                "Usuário ID: " + user.getId(),
                user.getId()
            );
            auditLogService.createLog(
                user.getId(),
                "LOGIN",
                "AUTH",
                "Login realizado com sucesso.",
                "Email: " + email,
                "SUCCESS"
            );

            // Reseta tentativas após login bem-sucedido
            rateLimitService.resetAttempts(email);

            // Verifica se o email foi verificado
            if (!user.isEmailVerified()) {
                logger.info("Email não verificado para usuário: {}", user.getId());
                emailService.sendCodeValidationEmail(user.getId());
                throw new EmailNotVerifiedException(encryptionService.encryptId(user.getId()));
            }

            httpOnly.addRefreshTokenCookie(response, user.getId(), "user");

            return ResponseEntity.ok(HttpResponse.success());
        } catch (BadCredentialsException | UsernameNotFoundException ex) {
            // Não expor existência de usuário: tratar como credenciais inválidas
            logger.warn("Tentativa de login com credenciais inválidas para email: {}", email);
            eventLogService.logEvent(
                "WARN",
                "AuthenticationService.loginUser",
                "Tentativa de login com credenciais inválidas",
                "Email: " + email
            );
            throw new InvalidCredentialsException();
        }
    }

    public ResponseEntity<?> registerUser(RegisterValidateRequest request) throws Exception {
        // Validação como CPF e Email únicos
        Optional<ResponseEntity<?>> validationError = validationService.validationUserRegister(
                request.getEmail(),
                request.getCpf());
        if (validationError.isPresent()) {
            return validationError.get();
        }

        UserEntity user = userMapper.toEntity(request);
        userRepository.save(user);

        logger.info("Novo usuário registrado: {}", user.getId());

        eventLogService.logEvent(
            "INFO",
            "AuthenticationService.registerUser",
            "Novo usuário registrado",
            "Usuário ID: " + user.getId(),
            user.getId()
        );
        auditLogService.createLog(
            user.getId(),
            "REGISTER",
            "AUTH",
            "Registro de novo usuário.",
            "Email: " + request.getEmail(),
            "SUCCESS"
        );

        return ResponseEntity.ok(HttpResponse.success(encryptionService.encryptId(user.getId())));
    }

    /**
     * Gera um novo access token a partir de um refresh token válido
     */
    public String refreshAccessToken(String refreshToken) {
        logger.debug("Gerando novo access token a partir do refresh token");
        return tokenService.generateNewAccessToken(refreshToken);
    }

    public ResponseEntity<?> checkUser(String token) {
        try {
            Optional<ResponseEntity<?>> response = validationService.validationToken(token);
            if (response.isPresent()) {
                return ResponseEntity.ok(HttpResponse.error(Map.of("authenticated", false)));
            }

            String id = tokenService.extractIdToken(token);
            Optional<UserEntity> optionalUser = userRepository.findById(id);
            if (optionalUser.isEmpty()) {
                return ResponseEntity.ok(HttpResponse.error(Map.of("authenticated", false)));
            }
            UserEntity user = optionalUser.get();
            if (Boolean.TRUE.equals(user.getBlocked())) {
                return ResponseEntity.ok(HttpResponse.error(Map.of("authenticated", false, "blocked", true, "message", "Usuário bloqueado.")));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(HttpResponse.error(Map.of("authenticated", false)));
        }
        return ResponseEntity.ok(HttpResponse.success(Map.of("authenticated", true)));
    }

    public ResponseEntity<?> validateUser(ClientIdRequest request) throws Exception {
        String idDecrypted = decryptionService.decryptId(request.getId());
        ValidationEmailAndCodeResponse response = validationService.validationEmailAndCodeUser(idDecrypted);

        eventLogService.logEvent(
            "INFO",
            "AuthenticationService.validateUser",
            "Validação de usuário (validateUser)",
            "Usuário ID: " + idDecrypted,
            idDecrypted
        );

        return ResponseEntity.ok(HttpResponse.success(response));
    }

    public ResponseEntity<?> validateEmailUser(ClientIdRequest request) throws Exception {
        String idDecrypted = decryptionService.decryptId(request.getId());
        boolean emailSent = emailService.sendCodeValidationEmail(idDecrypted);

        logger.info("Email de validação enviado: {}", emailSent);

        eventLogService.logEvent(
            "INFO",
            "AuthenticationService.validateEmailUser",
            "Envio de email de validação (validateEmailUser)",
            "Usuário ID: " + idDecrypted + ", email enviado: " + emailSent,
            idDecrypted
        );

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> validateCodeUser(ValidateCodeRequest request, HttpServletResponse response) throws Exception {
        String idDecrypted = decryptionService.decryptId(request.getId());
        boolean isValid = validationService.verificationCode(idDecrypted, request.getCode());

        if (isValid) {
            logger.info("Código de validação verificado com sucesso para userId: {}", idDecrypted);
            eventLogService.logEvent(
                "INFO",
                "AuthenticationService.validateCodeUser",
                "Código de validação correto (validateCodeUser)",
                "Usuário ID: " + idDecrypted,
                idDecrypted
            );
        } else {
            logger.warn("Tentativa de validação com código incorreto para userId: {}", idDecrypted);
            eventLogService.logEvent(
                "WARN",
                "AuthenticationService.validateCodeUser",
                "Código de validação incorreto (validateCodeUser)",
                "Usuário ID: " + idDecrypted,
                idDecrypted
            );
        }

        httpOnly.addRefreshTokenCookie(response, idDecrypted, "user");

        return ResponseEntity.ok(new HttpResponse<>(isValid));
    }

    public ResponseEntity<?> refreshUser(String encryptedRefreshToken) throws Exception {
        if (encryptedRefreshToken == null || encryptedRefreshToken.isEmpty()) {
            logger.warn("Tentativa de refresh sem refresh token no cookie");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Refresh token não encontrado no cookie", "MISSING_REFRESH_TOKEN",
                            "/api/admin/user/auth/refresh", null));
        }

        String refreshToken = decryptionService.decryptRefreshToken(encryptedRefreshToken);

        // Valida o refresh token
        Optional<ResponseEntity<?>> validationError = validationService.validationRefreshToken(refreshToken);
        if (validationError.isPresent()) {
            return validationError.get();
        }

        // Gera novo access token
        String newAccessToken = this.refreshAccessToken(refreshToken);

        logger.debug("Access token renovado com sucesso");

        return ResponseEntity.ok(HttpResponse.success(newAccessToken));
    }

    public ResponseEntity<?> forgotPasswordUser(RequestEmail request) throws Exception {
        emailService.verificationEmailAndSend(request.getEmail());

        // Por segurança, sempre retorne sucesso, mesmo se o email não existir
        // Isso previne enumeração de usuários
        logger.info("Solicitação de recuperação de senha para email: {}", request.getEmail());

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> validateEmailForgotPasswordUser(CodeRequest request) throws Exception {
        boolean isValid = validationService.validationCodeOfForgotPassword(request.getCode());
        if (isValid) {
            logger.info("Código de recuperação de senha validado com sucesso");
        } else {
            logger.warn("Tentativa de validação com código incorreto");
        }
        return ResponseEntity.ok(new HttpResponse<>(isValid));
    }

    public ResponseEntity<?> validateRedefinitionPasswordUser(RedefinitionPasswordRequest request) {
        boolean passwordReset = validationService.validationCodeAndRedefinitionPassword(request);

        if (passwordReset) {
            logger.info("Senha redefinida com sucesso");
        } else {
            logger.warn("Falha ao redefinir senha");
        }

        return ResponseEntity.ok(new HttpResponse<>(passwordReset));
    }

    public ResponseEntity<?> logoutUser(String token, HttpServletResponse response) {
        Optional<ResponseEntity<?>> result = validationService.validationToken(token);
        if (result.isEmpty()) {
            httpOnly.removeRefreshTokenCookie(response, "user");
            String id = tokenService.extractIdToken(token);
            eventLogService.logEvent(
                "INFO",
                "AuthenticationService.logoutUser",
                "Logout de usuário realizado",
                "Usuário ID: " + id,
                id
            );
        }

        return ResponseEntity.ok(HttpResponse.success());
    }

    //  #################### CLIENT ####################
    public ResponseEntity<?> loginClient(String email, String password, HttpServletResponse response) throws Exception {
        // Verifica rate limiting antes de tentar autenticar
        rateLimitService.checkLoginAttempt(email);

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new ClientAuthenticationToken(email, password)
            );
            Object principal = authentication.getPrincipal();
            if (!(principal instanceof CustomClientDetails clientDetails)) {
                // Authentication fell back to the user provider (CustomUserDetails); treat as invalid login for clients
                logger.warn("Tentativa de login de cliente retornou principal inesperado: {}", principal.getClass().getSimpleName());
                throw new InvalidCredentialsException();
            }

            ClientEntity client = clientDetails.getClientsEntity();

            // Verifica se o cliente está bloqueado
            if (Boolean.TRUE.equals(client.getBlocked())) {
                logger.warn("Tentativa de login para cliente bloqueado: {}", client.getId());
                eventLogService.logEvent(
                    "WARN",
                    "AuthenticationService.loginClient",
                    "Tentativa de login para cliente bloqueado",
                    "Cliente ID: " + client.getId(),
                    client.getId()
                );
                auditLogService.createLog(
                    client.getId(),
                    "LOGIN",
                    "AUTH",
                    "Tentativa de login bloqueada para cliente.",
                    "Email: " + email,
                    "BLOCKED"
                );
                throw new com.emnuelht.API.Delivery.Exception.BlockedUserException();
            }

            logger.info("Login bem-sucedido para cliente: {}", client.getId());

            eventLogService.logEvent(
                "INFO",
                "AuthenticationService.loginClient",
                "Login bem-sucedido para cliente",
                "Cliente ID: " + client.getId(),
                client.getId()
            );
            auditLogService.createLog(
                client.getId(),
                "LOGIN",
                "AUTH",
                "Login realizado com sucesso.",
                "Email: " + email,
                "SUCCESS"
            );

            // Reseta tentativas após login bem-sucedido
            rateLimitService.resetAttempts(email);

            // Verifica se o email foi verificado
            if (!client.isEmailVerified()) {
                logger.info("Email não verificado para cliente: {}", client.getId());
                emailService.sendCodeValidationEmailClient(client.getId());
                throw new EmailNotVerifiedException(encryptionService.encryptId(client.getId()));
            }

            httpOnly.addRefreshTokenCookie(response, client.getId(), "client");

            return ResponseEntity.ok(HttpResponse.success());
        } catch (BadCredentialsException | UsernameNotFoundException ex) {
            // Não expor existência de usuário: tratar como credenciais inválidas
            logger.warn("Tentativa de login com credenciais inválidas para email:. {}", email);
            eventLogService.logEvent(
                "WARN",
                "AuthenticationService.loginClient",
                "Tentativa de login com credenciais inválidas",
                "Email: " + email
            );
            throw new InvalidCredentialsException();
        }
    }

    public ResponseEntity<?> registerClient(com.emnuelht.API.Delivery.Request.Client.RegisterValidateRequest request) throws Exception {
        // Validação como CPF e Email únicos
        Optional<ResponseEntity<?>> validationError = validationService.validationClientRegister(
                request.getEmail(),
                request.getCpf()
        );
        if (validationError.isPresent()) {
            return validationError.get();
        }

        ClientEntity client = clientMapper.toEntity(request);
        clientRepository.save(client);

        logger.info("Novo cliente registrado: {}", client.getId());

        eventLogService.logEvent(
            "INFO",
            "AuthenticationService.registerClient",
            "Novo cliente registrado",
            "Cliente ID: " + client.getId(),
            client.getId()
        );
        auditLogService.createLog(
            client.getId(),
            "REGISTER",
            "AUTH",
            "Registro de novo cliente.",
            "Email: " + request.getEmail(),
            "SUCCESS"
        );

        return ResponseEntity.ok(HttpResponse.success(encryptionService.encryptId(client.getId())));
    }

    public ResponseEntity<?> checkClient(String token) {
        try {
            Optional<ResponseEntity<?>> response = validationService.validationToken(token);
            if (response.isPresent()) {
                return ResponseEntity.ok(HttpResponse.error(Map.of("authenticated", false)));
            }

            String id = tokenService.extractIdToken(token);
            Optional<ClientEntity> optionalClient = clientRepository.findById(id);
            if (optionalClient.isEmpty()) {
                return ResponseEntity.ok(HttpResponse.error(Map.of("authenticated", false)));
            }
            ClientEntity client = optionalClient.get();
            if (Boolean.TRUE.equals(client.getBlocked())) {
                return ResponseEntity.ok(HttpResponse.error(Map.of("authenticated", false, "blocked", true, "message", "Cliente bloqueado.")));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(HttpResponse.error(Map.of("authenticated", false)));
        }
        return ResponseEntity.ok(HttpResponse.success(Map.of("authenticated", true)));
    }

    public ResponseEntity<?> validateClient(IdRequest request) throws Exception {
        String idDecrypted = decryptionService.decryptId(request.getId());
        ValidationEmailAndCodeResponse response = validationService.validationEmailAndCodeClient(idDecrypted);

        eventLogService.logEvent(
            "INFO",
            "AuthenticationService.validateClient",
            "Validação de cliente (validateClient)",
            "Cliente ID: " + idDecrypted,
            idDecrypted
        );

        return ResponseEntity.ok(HttpResponse.success(response));
    }

    public ResponseEntity<?> validateEmailClient(IdRequest request) throws Exception {
        String idDecrypted = decryptionService.decryptId(request.getId());
        boolean emailSent = emailService.sendCodeValidationEmailClient(idDecrypted);

        logger.info("Email de validação enviado:. {}", emailSent);

        eventLogService.logEvent(
            "INFO",
            "AuthenticationService.validateEmailClient",
            "Envio de email de validação (validateEmailClient)",
            "Cliente ID: " + idDecrypted + ", email enviado: " + emailSent,
            idDecrypted
        );

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> validateCodeClient(ValidateCodeRequest request, HttpServletResponse response) throws Exception {
        String idDecrypted = decryptionService.decryptId(request.getId());
        boolean isValid = validationService.verificationCodeClient(idDecrypted, request.getCode());

        if (isValid) {
            logger.info("Código de validação verificado com sucesso para clientId: {}", idDecrypted);
            eventLogService.logEvent(
                "INFO",
                "AuthenticationService.validateCodeClient",
                "Código de validação correto (validateCodeClient)",
                "Cliente ID: " + idDecrypted,
                idDecrypted
            );
        } else {
            logger.warn("Tentativa de validação com código incorreto para clientId: {}", idDecrypted);
            eventLogService.logEvent(
                "WARN",
                "AuthenticationService.validateCodeClient",
                "Código de validação incorreto (validateCodeClient)",
                "Cliente ID: " + idDecrypted,
                idDecrypted
            );
        }

        httpOnly.addRefreshTokenCookie(response, idDecrypted, "client");

        return ResponseEntity.ok(new HttpResponse<>(isValid));
    }

    public ResponseEntity<?> refreshClient(String encryptedRefreshToken) throws Exception {
        if (encryptedRefreshToken == null || encryptedRefreshToken.isEmpty()) {
            logger.warn("Tentativa de refresh sem refresh token no cookie.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Refresh token não encontrado no cookie", "MISSING_REFRESH_TOKEN",
                            "/api/client/auth/refresh", null));
        }

        String refreshToken = decryptionService.decryptRefreshToken(encryptedRefreshToken);

        // Valida o refresh token
        Optional<ResponseEntity<?>> validationError = validationService.validationRefreshToken(refreshToken);
        if (validationError.isPresent()) {
            return validationError.get();
        }

        // Gera novo access token
        String newAccessToken = this.refreshAccessToken(refreshToken);

        logger.debug("Access token renovado com sucesso.");

        return ResponseEntity.ok(HttpResponse.success(newAccessToken));
    }

    public ResponseEntity<?> forgotPasswordClient(RequestEmail request) throws Exception {
        emailService.verificationEmailAndSendClient(request.getEmail());

        // Por segurança, sempre retorne sucesso, mesmo se o email não existir
        // Isso previne enumeração de usuários
        logger.info("Solicitação de recuperação de senha para email (cliente): {}", request.getEmail());

        return ResponseEntity.ok(HttpResponse.success());
    }

    public ResponseEntity<?> validateEmailForgotPasswordClient(CodeRequest request) throws Exception {
        boolean isValid = validationService.validationCodeOfForgotPasswordClient(request.getCode());
        if (isValid) {
            logger.info("Código de recuperação de senha validado com sucesso (cliente)");
        } else {
            logger.warn("Tentativa de validação com código incorreto (cliente)");
        }
        return ResponseEntity.ok(new HttpResponse<>(isValid));
    }

    public ResponseEntity<?> validateRedefinitionPasswordClient(RedefinitionPasswordRequest request) {
        boolean passwordReset = validationService.validationCodeAndRedefinitionPasswordClient(request);

        if (passwordReset) {
            logger.info("Senha redefinida com sucesso (cliente)");
        } else {
            logger.warn("Falha ao redefinir senha (cliente)");
        }

        return ResponseEntity.ok(new HttpResponse<>(passwordReset));
    }

    public ResponseEntity<?> logoutClient(String token, HttpServletResponse response) {
        Optional<ResponseEntity<?>> result = validationService.validationToken(token);
        if (result.isEmpty()) {
            httpOnly.removeRefreshTokenCookie(response, "client");
            String id = tokenService.extractIdToken(token);
            eventLogService.logEvent(
                "INFO",
                "AuthenticationService.logoutClient",
                "Logout de cliente realizado",
                "Cliente ID: " + id,
                id
            );
        }

        return ResponseEntity.ok(HttpResponse.success());
    }

}
