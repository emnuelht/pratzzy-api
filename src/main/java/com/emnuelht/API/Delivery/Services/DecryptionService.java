package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Configuration.AESUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class DecryptionService {
    @Autowired
    private EventLogService eventLogService;
    @Autowired
    private AuditLogService auditLogService;
    @Value("${aes.secret}")
    private String secretKey;

    public String decryptRefreshToken(String refreshToken) throws Exception {
        try {
            String result = AESUtil.decrypt(refreshToken, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "DecryptionService.decryptRefreshToken",
                    "Refresh token descriptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_REFRESH_TOKEN",
                    "DECRYPT",
                    "Refresh token descriptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "DecryptionService.decryptRefreshToken",
                    "Erro ao descriptografar refresh token",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_REFRESH_TOKEN_ERROR",
                    "DECRYPT",
                    "Erro ao descriptografar refresh token",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    public String decryptCode(String id) throws Exception {
        try {
            String result = AESUtil.decrypt(id, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "DecryptionService.decryptCode",
                    "Código descriptografado com sucesso",
                    null);
            auditLogService.createLog(
                    null,
                    "DECRYPT_CODE",
                    "DECRYPT",
                    "Código descriptografado",
                    null,
                    "SUCESSO");
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "DecryptionService.decryptCode",
                    "Erro ao descriptografar código",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_CODE_ERROR",
                    "DECRYPT",
                    "Erro ao descriptografar código",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    public String decryptPhone(String id) throws Exception {
        try {
            String result = AESUtil.decrypt(id, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "DecryptionService.decryptPhone",
                    "Telefone descriptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_PHONE",
                    "DECRYPT",
                    "Telefone descriptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "DecryptionService.decryptPhone",
                    "Erro ao descriptografar telefone",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_PHONE_ERROR",
                    "DECRYPT",
                    "Erro ao descriptografar telefone",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    public String decryptId(String id) throws Exception {
        try {
            String result = AESUtil.decrypt(id, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "DecryptionService.decryptId",
                    "ID descriptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_ID",
                    "DECRYPT",
                    "ID descriptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "DecryptionService.decryptId",
                    "Erro ao descriptografar ID",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_ID_ERROR",
                    "DECRYPT",
                    "Erro ao descriptografar ID",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    public String decryptCPF(String cpf) throws Exception {
        try {
            String result = AESUtil.decrypt(cpf, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "DecryptionService.decryptCPF",
                    "CPF descriptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_CPF",
                    "DECRYPT",
                    "CPF descriptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "DecryptionService.decryptCPF",
                    "Erro ao descriptografar CPF",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_CPF_ERROR",
                    "DECRYPT",
                    "Erro ao descriptografar CPF",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    public String decryptEmail(String email) throws Exception {
        try {
            String result = AESUtil.decrypt(email, secretKey);
            eventLogService.logEvent(
                    "INFO",
                    "DecryptionService.decryptEmail",
                    "Email descriptografado com sucesso",
                    null
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_EMAIL",
                    "DECRYPT",
                    "Email descriptografado",
                    null,
                    "SUCESSO"
            );
            return result;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "DecryptionService.decryptEmail",
                    "Erro ao descriptografar email",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "DECRYPT_EMAIL_ERROR",
                    "DECRYPT",
                    "Erro ao descriptografar email",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }
}
