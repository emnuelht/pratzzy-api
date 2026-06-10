package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Configuration.AESUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class EncryptionService {
    @Autowired
    private EventLogService eventLogService;
    @Autowired
    private AuditLogService auditLogService;
    @Value("${aes.secret}")
    private String secretKey;

    public String encryptCPF(String cpf) throws Exception {
        try {
            String result = AESUtil.encrypt(cpf, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "EncryptionService.encryptCPF",
                    "CPF criptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null,
                    "ENCRYPT_CPF",
                    "ENCRYPT",
                    "CPF criptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "EncryptionService.encryptCPF",
                    "Erro ao criptografar CPF",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "ENCRYPT_CPF_ERROR",
                    "ENCRYPT",
                    "Erro ao criptografar CPF",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    public String encryptId(String id) throws Exception {
        try {
            String result = AESUtil.encrypt(String.valueOf(id), secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "EncryptionService.encryptId",
                    "ID criptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null,
                    "ENCRYPT_ID",
                    "ENCRYPT",
                    "ID criptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "EncryptionService.encryptId",
                    "Erro ao criptografar ID",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "ENCRYPT_ID_ERROR",
                    "ENCRYPT",
                    "Erro ao criptografar ID",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    public String encryptToken(String token) throws Exception {
        try {
            String result = AESUtil.encrypt(token, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "EncryptionService.encryptToken",
                    "Token criptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null,
                    "ENCRYPT_TOKEN",
                    "ENCRYPT",
                    "Token criptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "EncryptionService.encryptToken",
                    "Erro ao criptografar token",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "ENCRYPT_TOKEN_ERROR",
                    "ENCRYPT",
                    "Erro ao criptografar token",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    public String encryptRefreshToken(String token) throws Exception {
        try {
            String result = AESUtil.encrypt(token, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "EncryptionService.encryptRefreshToken",
                    "Refresh token criptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null,
                    "ENCRYPT_REFRESH_TOKEN",
                    "ENCRYPT",
                    "Refresh token criptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "EncryptionService.encryptRefreshToken",
                    "Erro ao criptografar refresh token",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null, 
                    "ENCRYPT_REFRESH_TOKEN_ERROR",
                    "ENCRYPT",
                    "Erro ao criptografar refresh token",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    public String encryptPhone(String phone) throws Exception {
        try {
            String result = AESUtil.encrypt(phone, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "EncryptionService.encryptPhone",
                    "Telefone criptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null, "ENCRYPT_PHONE",
                    "ENCRYPT",
                    "Telefone criptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "EncryptionService.encryptPhone",
                    "Erro ao criptografar telefone",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null, "ENCRYPT_PHONE_ERROR",
                    "ENCRYPT",
                    "Erro ao criptografar telefone",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    public String encryptEmail(String email) throws Exception {
        try {
            String result = AESUtil.encrypt(email, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "EncryptionService.encryptEmail",
                    "Email criptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null, 
                    "ENCRYPT_EMAIL",
                    "ENCRYPT",
                    "Email criptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "EncryptionService.encryptEmail",
                    "Erro ao criptografar email",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null, "ENCRYPT_EMAIL_ERROR",
                    "ENCRYPT",
                    "Erro ao criptografar email",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }
}
