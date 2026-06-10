package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Component.ClientMapper;
import com.emnuelht.API.Delivery.Component.JwtUtil;
import com.emnuelht.API.Delivery.Component.SHA256Util;
import com.emnuelht.API.Delivery.Component.UserMapper;
import com.emnuelht.API.Delivery.Entity.ClientEntity;
import com.emnuelht.API.Delivery.Entity.UserEntity;
import com.emnuelht.API.Delivery.Request.RedefinitionPasswordRequest;
import com.emnuelht.API.Delivery.Response.ValidationEmailAndCodeResponse;
import com.emnuelht.API.Delivery.Repository.ClientRepository;
import com.emnuelht.API.Delivery.Repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ValidationService {
    // Repository
    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    // Util
    private final JwtUtil jwtUtil;
    private final SHA256Util sha256Util;
    // Service
    private final DecryptionService decryptionService;
    private final TokenService tokenService;
    private final EventLogService eventLogService;
    // Mapper
    private final UserMapper userMapper;
    private final ClientMapper clientMapper;


    public ValidationService(
            ClientRepository clientRepository,
            JwtUtil jwtUtil,
            DecryptionService decryptionService,
            UserRepository userRepository,
            SHA256Util sha256Util,
            TokenService tokenService,
            UserMapper userMapper,
            ClientMapper clientMapper,
            EventLogService eventLogService
    ) {
        this.clientRepository = clientRepository;
        this.jwtUtil = jwtUtil;
        this.decryptionService = decryptionService;
        this.userRepository = userRepository;
        this.sha256Util = sha256Util;
        this.tokenService = tokenService;
        this.userMapper = userMapper;
        this.clientMapper = clientMapper;
        this.eventLogService = eventLogService;
    }

    public Optional<ResponseEntity<?>> validationClientRegister(String email, String cpf) throws Exception {
        if (clientRepository.existsByCpfHash(sha256Util.generateHash(cpf))) {
            return Optional.of(ResponseEntity.badRequest().body(Map.of("cpf", "Este CPF já está cadastrado!")));
        }

        if (clientRepository.existsByEmailHash(sha256Util.generateHash(email))) {
            return Optional.of(ResponseEntity.badRequest().body(Map.of("email", "Este email já está cadastrado!")));
        }

        return Optional.empty();
    }

    public Optional<ResponseEntity<?>> validationUserRegister(String email, String cpf) throws Exception {
        if (userRepository.existsByCpfHash(sha256Util.generateHash(cpf))) {
            return Optional.of(ResponseEntity.badRequest().body(Map.of("cpf", "Este CPF já está cadastrado!")));
        }

        if (userRepository.existsByEmailHash(sha256Util.generateHash(email))) {
            return Optional.of(ResponseEntity.badRequest().body(Map.of("email", "Este email já está cadastrado!")));
        }

        return Optional.empty();
    }

    public Optional<ResponseEntity<?>> validationRefreshToken(String refreshToken) {
        //  Verificar se o token já expirou
        if (jwtUtil.isRefreshTokenExpired(refreshToken)) {
            System.out.println("refresh token expirado");
            return Optional.of(ResponseEntity.badRequest().body("Refresh token expirado"));
        }
        //  Verificar se o token é valído
        String userId = jwtUtil.extractId(refreshToken);
        if (userId == null || !jwtUtil.isRefreshTokenValid(refreshToken, userId)) {
            return Optional.of(ResponseEntity.badRequest().body("Refresh token inválido"));
        }

        return Optional.empty();
    }

    public Optional<ResponseEntity<?>> validationToken(String token) {
        //  Verificar se o token já expirou
        if (jwtUtil.isTokenExpired(token)) {
            return Optional.of(ResponseEntity.badRequest().body("Token token expirado"));
        }
        //  Verificar se o token é valído
        String userId = jwtUtil.extractId(token);
        if (userId == null || !jwtUtil.isTokenValid(token, userId)) {
            return Optional.of(ResponseEntity.badRequest().body("Token token inválido"));
        }

        return Optional.empty();
    }

    public ValidationEmailAndCodeResponse validationEmailAndCodeUser(String id) throws Exception {
        Optional<UserEntity> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            UserEntity user = optionalUser.get();
            String emailDecrypted = decryptionService.decryptEmail(user.getEmail());
            if (user.getUpdatedAt().plusMinutes(30).isBefore(LocalDateTime.now())) {
                user.setCode(null);
                user.setUpdatedAt(LocalDateTime.now());
                userRepository.save(user);
            }
            boolean validationCode = user.getCode() != null && user.getCode() > 0;
            return new ValidationEmailAndCodeResponse(user.isEmailVerified(), validationCode, maskEmail(emailDecrypted));
        }
        return null;
    }

    public ValidationEmailAndCodeResponse validationEmailAndCodeClient(String id) throws Exception {
        Optional<ClientEntity> optionalClient = clientRepository.findById(id);
        if (optionalClient.isPresent()) {
            ClientEntity client = optionalClient.get();
            String emailDecrypted = decryptionService.decryptEmail(client.getEmail());
            if (client.getUpdatedAt().plusMinutes(30).isBefore(LocalDateTime.now())) {
                client.setCode(null);
                client.setUpdatedAt(LocalDateTime.now());
                clientRepository.save(client);
            }
            boolean validationCode = client.getCode() != null && client.getCode() > 0;
            return new ValidationEmailAndCodeResponse(client.isEmailVerified(), validationCode, maskEmail(emailDecrypted));
        }
        return null;
    }

    private String maskEmail(String email) {
        String[] part = email.split("@");
        String visible = part[0].length() < 4 ? part[0].substring(0, 2) : part[0].substring(0, 4);
        return visible + "*******" + part[1];
    }

    public boolean verificationCode(String id, Integer code) {
        Optional<UserEntity> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            UserEntity user = optionalUser.get();
            Integer userCode = user.getCode();
//          O código está correto && E não passou 10 minutos desde a última atualização do usuário
            boolean response = code.equals(userCode) && !user.getUpdatedAt().plusMinutes(10).isBefore(LocalDateTime.now());

            if (response) {
                user.setCode(null);
                user.setEmailVerified(true);
                user.setUpdatedAt(LocalDateTime.now());
                userRepository.save(user);
            }
            return response;
        }
        return false;
    }

    public boolean verificationCodeClient(String id, Integer code) {
        Optional<ClientEntity> optionalClient = clientRepository.findById(id);
        if (optionalClient.isPresent()) {
            ClientEntity client = optionalClient.get();
            Integer userCode = client.getCode();
//          O código está correto && E não passou 1 minuto desde a última atualização do usuário
            boolean response = code.equals(userCode) && !client.getUpdatedAt().plusMinutes(10).isBefore(LocalDateTime.now());

            if (response) {
                client.setCode(null);
                client.setEmailVerified(true);
                client.setUpdatedAt(LocalDateTime.now());
                clientRepository.save(client);
            }
            return response;
        }
        return false;
    }

    public boolean validationCodeOfForgotPassword(String code) throws Exception {
        try {
            byte[] decodedBytes = Base64.getUrlDecoder().decode(code);
            String codeDecoded = new String(decodedBytes, StandardCharsets.UTF_8);
            String codeDecrypted = decryptionService.decryptCode(codeDecoded);
            Optional<ResponseEntity<?>> optional = validationToken(codeDecrypted);
            if (optional.isPresent()) {
                eventLogService.logEvent(
                    "WARN",
                    "ValidationService.validationCodeOfForgotPassword",
                    "Falha ao validar código de recuperação de senha: token inválido",
                    "Código: " + code
                );
                return false;
            }
            String id = tokenService.extractIdToken(codeDecrypted);
            Optional<UserEntity> optionalUser = userRepository.findById(id);
            if (optionalUser.isPresent()) {
                UserEntity user = optionalUser.get();
                eventLogService.logEvent(
                    "INFO",
                    "ValidationService.validationCodeOfForgotPassword",
                    "Código de recuperação de senha validado com sucesso",
                    "Usuário ID: " + id + ", Email: " + user.getEmail(),
                    id
                );
                return true;
            }
            eventLogService.logEvent(
                "WARN",
                "ValidationService.validationCodeOfForgotPassword",
                "Falha ao validar código de recuperação de senha: usuário não encontrado",
                "Usuário ID: " + id
            );
            return false;
        } catch (Exception e) {
            eventLogService.logEvent(
                "ERROR",
                "ValidationService.validationCodeOfForgotPassword",
                "Exceção ao validar código de recuperação de senha",
                e.getMessage()
            );
            throw e;
        }
    }

    public boolean validationCodeAndRedefinitionPassword(RedefinitionPasswordRequest request) {
        try {
            byte[] decodedBytes = Base64.getUrlDecoder().decode(request.getCode());

            String codeDecoded = new String(decodedBytes, StandardCharsets.UTF_8);

            String codeDecrypted = decryptionService.decryptCode(codeDecoded);

            Optional<ResponseEntity<?>> optional = validationToken(codeDecrypted);
            if (optional.isPresent()) {
                eventLogService.logEvent(
                    "WARN",
                    "ValidationService.validationCodeAndRedefinitionPassword",
                    "Falha ao redefinir senha: token inválido",
                    "Código: " + request.getCode()
                );
                return false;
            }

            String id = tokenService.extractIdToken(codeDecrypted);

            Optional<UserEntity> optionalUser = userRepository.findById(id);
            if (optionalUser.isPresent()) {
                userRepository.save(userMapper.redefinitionPassword(request.getPassword(), optionalUser.get()));
                eventLogService.logEvent(
                    "INFO",
                    "ValidationService.validationCodeAndRedefinitionPassword",
                    "Senha redefinida com sucesso",
                    "Usuário ID: " + id
                );
                return true;
            }

            eventLogService.logEvent(
                "WARN",
                "ValidationService.validationCodeAndRedefinitionPassword",
                "Falha ao redefinir senha: usuário não encontrado",
                "Usuário ID: " + id
            );
            return false;
        } catch (Exception e) {
            eventLogService.logEvent(
                "ERROR",
                "ValidationService.validationCodeAndRedefinitionPassword",
                "Exceção ao redefinir senha",
                e.getMessage()
            );
            throw new RuntimeException(e);
        }
    }

    public boolean validationCodeOfForgotPasswordClient(String code) throws Exception {
        try {
            byte[] decodedBytes = Base64.getUrlDecoder().decode(code);
            String codeDecoded = new String(decodedBytes, StandardCharsets.UTF_8);
            String codeDecrypted = decryptionService.decryptCode(codeDecoded);
            Optional<ResponseEntity<?>> optional = validationToken(codeDecrypted);
            if (optional.isPresent()) {
                eventLogService.logEvent(
                    "WARN",
                    "ValidationService.validationCodeOfForgotPasswordClient",
                    "Falha ao validar código de recuperação de senha do cliente: token inválido",
                    "Código: " + code
                );
                return false;
            }
            String id = tokenService.extractIdToken(codeDecrypted);
            Optional<ClientEntity> optionalClient = clientRepository.findById(id);
            if (optionalClient.isPresent()) {
                ClientEntity client = optionalClient.get();
                eventLogService.logEvent(
                    "INFO",
                    "ValidationService.validationCodeOfForgotPasswordClient",
                    "Código de recuperação de senha validado com sucesso (cliente)",
                    "Cliente ID: " + id + ", Email: " + client.getEmail(),
                    id
                );
                return true;
            }
            eventLogService.logEvent(
                "WARN",
                "ValidationService.validationCodeOfForgotPasswordClient",
                "Falha ao validar código de recuperação de senha do cliente: cliente não encontrado",
                "Cliente ID: " + id
            );
            return false;
        } catch (Exception e) {
            eventLogService.logEvent(
                "ERROR",
                "ValidationService.validationCodeOfForgotPasswordClient",
                "Exceção ao validar código de recuperação de senha do cliente",
                e.getMessage()
            );
            throw e;
        }
    }

    public boolean validationCodeAndRedefinitionPasswordClient(RedefinitionPasswordRequest request) {
        try {
            byte[] decodedBytes = Base64.getUrlDecoder().decode(request.getCode());

            String codeDecoded = new String(decodedBytes, StandardCharsets.UTF_8);

            String codeDecrypted = decryptionService.decryptCode(codeDecoded);

            Optional<ResponseEntity<?>> optional = validationToken(codeDecrypted);
            if (optional.isPresent()) {
                eventLogService.logEvent(
                    "WARN",
                    "ValidationService.validationCodeAndRedefinitionPasswordClient",
                    "Falha ao redefinir senha do cliente: token inválido",
                    "Código: " + request.getCode()
                );
                return false;
            }

            String id = tokenService.extractIdToken(codeDecrypted);

            Optional<ClientEntity> optionalClient = clientRepository.findById(id);
            if (optionalClient.isPresent()) {
                clientRepository.save(clientMapper.redefinitionPassword(request.getPassword(), optionalClient.get()));
                eventLogService.logEvent(
                    "INFO",
                    "ValidationService.validationCodeAndRedefinitionPasswordClient",
                    "Senha redefinida com sucesso (cliente)",
                    "Cliente ID: " + id
                );
                return true;
            }

            eventLogService.logEvent(
                "WARN",
                "ValidationService.validationCodeAndRedefinitionPasswordClient",
                "Falha ao redefinir senha do cliente: cliente não encontrado",
                "Cliente ID: " + id
            );
            return false;
        } catch (Exception e) {
            eventLogService.logEvent(
                "ERROR",
                "ValidationService.validationCodeAndRedefinitionPasswordClient",
                "Exceção ao redefinir senha do cliente",
                e.getMessage()
            );
            throw new RuntimeException(e);
        }
    }
}
