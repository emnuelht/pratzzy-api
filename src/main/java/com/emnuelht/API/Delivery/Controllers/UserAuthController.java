package com.emnuelht.API.Delivery.Controllers;

import com.emnuelht.API.Delivery.Exception.BlockedUserException;
import com.emnuelht.API.Delivery.Exception.EmailNotVerifiedException;
import com.emnuelht.API.Delivery.Request.*;
import com.emnuelht.API.Delivery.Request.User.RegisterValidateRequest;
import com.emnuelht.API.Delivery.Response.*;
import com.emnuelht.API.Delivery.Services.*;

import com.emnuelht.API.Delivery.Services.AuthenticationService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller responsável pelos endpoints de autenticação e gerenciamento de
 * usuários
 */
@RestController
@RequestMapping("/api/admin/user/auth")
public class UserAuthController {
    //  Service
    private final ErrorsRequestService errorsRequestService;
    private final AuthenticationService authenticationService;

    public UserAuthController(
            ErrorsRequestService errorsRequestService,
            AuthenticationService authenticationService
    ) {
        this.errorsRequestService = errorsRequestService;
        this.authenticationService = authenticationService;
    }

    /**
     * Realiza o login do usuário
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, BindingResult result,
                                   HttpServletResponse response) throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        try {
            return authenticationService.loginUser(request.getEmail(), request.getPassword(), response);
        } catch (BlockedUserException e) {
            return ResponseEntity.status(423).body(HttpResponse.error(Map.of("blocked", true, "message", e.getMessage())));
        } catch (EmailNotVerifiedException e) {
            return ResponseEntity.ok(
                    HttpResponse.success(
                            Map.of("emailVerified", false, "code_direct", e.getUserId())));
        }
    }

    /**
     * Registro de novo usuário
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterValidateRequest request, BindingResult result)
            throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.registerUser(request);
    }

    /**
     * Verificação do codigo está correto, que fica na url: code?=... ele vai vir
     * como id
     */
    @PostMapping("/validate")
    public ResponseEntity<?> validate(@Valid @RequestBody ClientIdRequest request, BindingResult result)
            throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.validateUser(request);
    }

    /**
     * Acessa as informações do usuário e verifica o email, logo em seguida manda um
     * email com o código de confirmação!
     */
    @PostMapping("/validate/email")
    public ResponseEntity<?> validateEmail(@Valid @RequestBody ClientIdRequest request, BindingResult result)
            throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.validateEmailUser(request);
    }

    /**
     * Verificação do código digitado, comparar para ver se é o mesmo que foi
     * enviado pelo email
     */
    @PostMapping("/validate/code")
    public ResponseEntity<?> validateCode(@Valid @RequestBody ValidateCodeRequest request, BindingResult result,
                                          HttpServletResponse response) throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.validateCodeUser(request, response);
    }

    /**
     * Gera um novo access token a partir de um refresh token válido
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@CookieValue(name = "srt", required = false) String encryptedRefreshToken)
            throws Exception {

        return authenticationService.refreshUser(encryptedRefreshToken);
    }

    /**
     * Verifica se o token é válido
     */
    @PostMapping("/check")
    public ResponseEntity<?> checkAuth(@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        return authenticationService.checkUser(token);
    }

    /**
     * Esqueci minha senha - Inicia o processo de recuperação de senha
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody RequestEmail request, BindingResult result)
            throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.forgotPasswordUser(request);
    }

    /**
     * Valida o código enviado para recuperação de senha
     */
    @PostMapping("/validate/email/forgot-password")
    public ResponseEntity<?> validateEmailForgotPassword(@Valid @RequestBody CodeRequest request,
                                                         BindingResult result) throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.validateEmailForgotPasswordUser(request);
    }

    /**
     * Redefine a senha do usuário após validação do código
     */
    @PutMapping("/validate/redefinition-password")
    public ResponseEntity<?> validateRedefinitionPassword(@Valid @RequestBody RedefinitionPasswordRequest request,
                                                          BindingResult result) throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.validateRedefinitionPasswordUser(request);
    }

    /**
     * Realiza o logout do usuário, removendo o refresh token do cookie
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authorizationHeader, HttpServletResponse response) throws Exception {
        String token = authorizationHeader.substring(7);

        return authenticationService.logoutUser(token, response);
    }
}
