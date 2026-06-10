package com.emnuelht.API.Delivery.Services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.UUID;

/**
 * Serviço para gerenciar upload e armazenamento de arquivos no filesystem local
 */
@Service
public class FileStorageService {
    @Autowired
    private EventLogService eventLogService;
    @Autowired
    private AuditLogService auditLogService;

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final String[] ALLOWED_TYPES = {"image/png", "image/jpeg", "image/jpg", "image/webp"};

    @Value("${file.upload.dir:uploads}")
    private String uploadDir;

    /**
     * Salva uma imagem base64 no disco e retorna a URL pública
     *
     * @param base64Data String base64 da imagem (com ou sem prefixo data:image/...)
     * @param subDir     Subdiretório dentro de uploads (ex: "logos")
     * @return URL pública do arquivo salvo
     * @throws IOException              Se houver erro ao salvar
     * @throws IllegalArgumentException Se o formato for inválido
     */
    public String saveBase64Image(String base64Data, String subDir) throws IOException {
        String base64Clean = base64Data;
        String imageType = "png";
        if (base64Data.contains(",")) {
            String[] parts = base64Data.split(",");
            String header = parts[0];
            base64Clean = parts[1];
            if (header.contains("image/")) {
                imageType = header.substring(header.indexOf("image/") + 6, header.indexOf(";"));
            }
        }
        String mimeType = "image/" + imageType;
        if (!isValidImageType(mimeType)) {
            eventLogService.logEvent(
                    "ERROR",
                    "FileStorageService.saveBase64Image",
                    "Tipo de imagem não permitido",
                    mimeType
            );
            throw new IllegalArgumentException(
                    "Tipo de imagem não permitido: " + mimeType + ". Tipos permitidos: PNG, JPEG, JPG, WEBP");
        }
        byte[] imageBytes;
        try {
            imageBytes = Base64.getDecoder().decode(base64Clean);
        } catch (IllegalArgumentException e) {
            eventLogService.logEvent(
                    "ERROR",
                    "FileStorageService.saveBase64Image",
                    "Formato base64 inválido",
                    e.getMessage()
            );
            throw new IllegalArgumentException("Formato base64 inválido", e);
        }
        if (imageBytes.length > MAX_FILE_SIZE) {
            eventLogService.logEvent(
                    "ERROR",
                    "FileStorageService.saveBase64Image",
                    "Arquivo muito grande",
                    String.valueOf(imageBytes.length)
            );
            throw new IllegalArgumentException("Arquivo muito grande. Tamanho máximo: " + (MAX_FILE_SIZE / 1024 / 1024)
                    + "MB. Tamanho recebido: " + (imageBytes.length / 1024 / 1024) + "MB");
        }
        Path dirPath = Paths.get(uploadDir, subDir);
        Files.createDirectories(dirPath);
        String fileName = UUID.randomUUID() + "." + imageType;
        Path filePath = dirPath.resolve(fileName);
        try {
            Files.write(filePath, imageBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            String fileUrl = "/" + uploadDir + "/" + subDir + "/" + fileName;
            eventLogService.logEvent(
                    "INFO",
                    "FileStorageService.saveBase64Image",
                    "Arquivo salvo com sucesso",
                    fileUrl
            );
            auditLogService.createLog(
                    null,
                    "ARQUIVO_SALVO",
                    "UPLOAD",
                    "Arquivo salvo com sucesso",
                    fileUrl,
                    "SUCESSO"
            );
            logger.info("Arquivo salvo com sucesso em subdiretório '{}' ({}KB)", subDir, imageBytes.length / 1024);
            return fileUrl;
        } catch (Exception ex) {
            eventLogService.logEvent(
                    "ERROR",
                    "FileStorageService.saveBase64Image",
                    "Erro ao salvar arquivo",
                    ex.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "ERRO_ARQUIVO_SALVO",
                    "UPLOAD",
                    "Erro ao salvar arquivo",
                    ex.getMessage(),
                    "ERRO"
            );
            throw ex;
        }
    }

    /**
     * Deleta um arquivo do disco
     *
     * @param fileUrl URL do arquivo (ex: /uploads/logos/abc123.png)
     * @return true se deletado, false se não encontrado
     */
    public boolean deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            eventLogService.logEvent(
                    "ERROR",
                    "FileStorageService.deleteFile",
                    "URL de arquivo nula ou vazia",
                    null
            );
            return false;
        }
        try {
            String relativePath = fileUrl.startsWith("/") ? fileUrl.substring(1) : fileUrl;
            Path filePath = Paths.get(relativePath);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                eventLogService.logEvent(
                        "INFO",
                        "FileStorageService.deleteFile",
                        "Arquivo deletado com sucesso",
                        fileUrl
                );
                auditLogService.createLog(
                        null,
                        "ARQUIVO_DELETADO",
                        "DELETE",
                        "Arquivo deletado com sucesso",
                        fileUrl,
                        "SUCESSO"
                );
                logger.info("Arquivo deletado do subdiretório '{}'", filePath.getParent().getFileName());
                return true;
            } else {
                eventLogService.logEvent(
                        "ERROR",
                        "FileStorageService.deleteFile",
                        "Arquivo não encontrado para deletar",
                        fileUrl
                );
                logger.warn("Arquivo não encontrado para deletar no subdiretório '{}'",
                        filePath.getParent() != null ? filePath.getParent().getFileName() : "desconhecido");
                return false;
            }
        } catch (IOException e) {
            eventLogService.logEvent(
                    "ERROR",
                    "FileStorageService.deleteFile",
                    "Erro ao deletar arquivo",
                    e.getMessage()
            );
            auditLogService.createLog(
                    null,
                    "ERRO_ARQUIVO_DELETE",
                    "DELETE",
                    "Erro ao deletar arquivo",
                    e.getMessage(),
                    "ERRO"
            );
            logger.error("Erro ao deletar arquivo no subdiretório '{}': {}", fileUrl, e.getMessage());
            return false;
        }
    }

    /**
     * Valida se o tipo de imagem é permitido
     */
    private boolean isValidImageType(String mimeType) {
        for (String allowedType : ALLOWED_TYPES) {
            if (allowedType.equalsIgnoreCase(mimeType)) {
                return true;
            }
        }
        return false;
    }
}
