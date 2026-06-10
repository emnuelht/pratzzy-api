package com.emnuelht.API.Delivery.Controllers;

import com.emnuelht.API.Delivery.Exception.BlockedUserException;
import com.emnuelht.API.Delivery.Exception.EmailNotVerifiedException;
import com.emnuelht.API.Delivery.Request.*;
import com.emnuelht.API.Delivery.Request.Client.RegisterValidateRequest;
import com.emnuelht.API.Delivery.Response.HttpResponse;
import com.emnuelht.API.Delivery.Services.*;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;

import java.util.Map;

@RestController
@RequestMapping("/api/client/auth")
public class ClientAuthController {
    //  Service
    private final AuthenticationService authenticationService;
    private final ErrorsRequestService errorsRequestService;

    public ClientAuthController(
            ErrorsRequestService errorsRequestService,
            AuthenticationService authenticationService
    ) {
        this.errorsRequestService = errorsRequestService;
        this.authenticationService = authenticationService;
    }

    /**
     * Login de cliente
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, BindingResult result,
                                   HttpServletResponse response) throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        try {
            return authenticationService.loginClient(request.getEmail(), request.getPassword(), response);
        } catch (BlockedUserException e) {
            return ResponseEntity.status(423).body(HttpResponse.error(Map.of("blocked", true, "message", e.getMessage())));
        } catch (EmailNotVerifiedException e) {
            return ResponseEntity.ok(
                    HttpResponse.success(
                            Map.of("emailVerified", false, "code_direct", e.getUserId())));
        }
    }

    /**
     * Registro de cliente
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterValidateRequest request, BindingResult result) throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.registerClient(request);
    }
    /**
     * Verificação do codigo está correto, que fica na url: code?=... ele vai vir
     * como id
     */
    @PostMapping("/validate")
    public ResponseEntity<?> validate(@Valid @RequestBody IdRequest request, BindingResult result)
            throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.validateClient(request);
    }

    /**
     * Acessa as informações do usuário e verifica o email, logo em seguida manda um
     * email com o código de confirmação!
     */
    @PostMapping("/validate/email")
    public ResponseEntity<?> validateEmail(@Valid @RequestBody IdRequest request, BindingResult result)
            throws Exception {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.validateEmailClient(request);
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

        return authenticationService.validateCodeClient(request, response);
    }

    /**
     * Gera um novo access token a partir de um refresh token válido
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@CookieValue(name = "rt", required = false) String encryptedRefreshToken)
            throws Exception {

        return authenticationService.refreshClient(encryptedRefreshToken);
    }

    /**
     * Verifica se o token é válido
     */
    @PostMapping("/check")
    public ResponseEntity<?> checkAuth(@RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.substring(7);
        return authenticationService.checkClient(token);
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

        return authenticationService.forgotPasswordClient(request);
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

        return authenticationService.validateEmailForgotPasswordClient(request);
    }

    /**
     * Redefine a senha do usuário após validação do código
     */
    @PutMapping("/validate/redefinition-password")
    public ResponseEntity<?> validateRedefinitionPassword(@Valid @RequestBody RedefinitionPasswordRequest request,
                                                          BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(errorsRequestService.messageErrors(result.getAllErrors()));
        }

        return authenticationService.validateRedefinitionPasswordClient(request);
    }

    /**
     * Realiza o logout do usuário, removendo o refresh token do cookie
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authorizationHeader, HttpServletResponse response) {
        String token = authorizationHeader.substring(7);

        return authenticationService.logoutClient(token, response);
    }
}
