package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Component.JwtUtil;
import com.emnuelht.API.Delivery.Component.SHA256Util;
import com.emnuelht.API.Delivery.Entity.ClientEntity;
import com.emnuelht.API.Delivery.Entity.UserEntity;
import com.emnuelht.API.Delivery.Repository.ClientRepository;
import com.emnuelht.API.Delivery.Repository.UserRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import java.util.Random;

@Service
public class EmailService {
    // Repository
    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    // Service
    private final DecryptionService decryptionService;
    private final EncryptionService encryptionService;
    private final EventLogService eventLogService;
    // Mailer
    private final JavaMailSender mailSender;
    // Util
    private final SHA256Util sha256Util;
    private final JwtUtil jwtUtil;

    public EmailService(
        UserRepository userRepository,
        ClientRepository clientRepository,
        DecryptionService decryptionService,
        JavaMailSender mailSender,
        SHA256Util sha256Util,
        JwtUtil jwtUtil,
        EncryptionService encryptionService,
        EventLogService eventLogService
    ) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.decryptionService = decryptionService;
        this.mailSender = mailSender;
        this.sha256Util = sha256Util;
        this.jwtUtil = jwtUtil;
        this.encryptionService = encryptionService;
        this.eventLogService = eventLogService;
    }

    public void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setFrom("pratzzy.org@gmail.com");
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }

    public int generateCodeValidation() {
        Random random = new Random();
        return 10000000 + random.nextInt(90000000);
    }

    public String getFirstAndLastName(String allName) {
        String[] nameParts = allName.split(" ");
        return nameParts[0] + " " + nameParts[nameParts.length - 1];
    }

    public boolean sendCodeValidationEmail(String id) throws Exception {
        Optional<UserEntity> optional = userRepository.findById(id);
        System.out.println(optional.isPresent() ? "SIM" : "NAO");
        if (optional.isPresent()) {
            UserEntity user = optional.get();
            System.out.println("HASH: " + user.getEmailHash());
            String emailDecrypted = decryptionService.decryptEmail(user.getEmail());
            System.out.println("EMAIL DEC...: " + emailDecrypted);
            String subject = "Email de confirmação";
            int code = generateCodeValidation();

            String firstAndLastName = getFirstAndLastName(user.getName());

            String body = "Olá " + firstAndLastName + ",\n\n"
                    + "Recebemos uma solicitação para validar seu e-mail em nossa plataforma.\n"
                    + "Seu código de confirmação é:\n\n"
                    + code + "\n\n"
                    + "Por favor, insira este código para concluir a validação.\n\n"
                    + "Se você não solicitou esta ação, ignore este e-mail.\n\n"
                    + "Atenciosamente,\nEquipe Pratzzy";
            user.setCode(code);
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            sendEmail(emailDecrypted, subject, body);
            eventLogService.logEvent(
                "INFO",
                "EmailService.sendCodeValidationEmail",
                "Enviado código de validação por email para usuário",
                "ID: " + user.getId()
            );
            return true;
        }
        eventLogService.logEvent(
            "WARN",
            "EmailService.sendCodeValidationEmail",
            "Falha ao enviar código de validação por email para usuário - usuário não encontrado",
            "ID: " + id
        );
        return false;
    }

    public boolean sendCodeValidationEmailClient(String id) throws Exception {
        Optional<ClientEntity> optional = clientRepository.findById(id);
        if (optional.isPresent()) {
            ClientEntity client = optional.get();
            String emailDecrypted = decryptionService.decryptEmail(client.getEmail());
            String subject = "Email de confirmação";
            int code = generateCodeValidation();

            String firstAndLastName = getFirstAndLastName(client.getName());

            String body = "Olá " + firstAndLastName + ",\n\n"
                    + "Recebemos uma solicitação para validar seu e-mail em nossa plataforma.\n"
                    + "Seu código de confirmação é:\n\n"
                    + code + "\n\n"
                    + "Por favor, insira este código para concluir a validação.\n\n"
                    + "Se você não solicitou esta ação, ignore este e-mail.\n\n"
                    + "Atenciosamente,\nEquipe Pratzzy";
            client.setCode(code);
            client.setUpdatedAt(LocalDateTime.now());
            clientRepository.save(client);

            sendEmail(emailDecrypted, subject, body);

            eventLogService.logEvent(
                "INFO",
                "EmailService.sendCodeValidationEmailClient",
                "Enviado código de validação por email para cliente",
                "ID: " + client.getId()
            );
            return true;
        }
        eventLogService.logEvent(
            "WARN",
            "EmailService.sendCodeValidationEmailClient",
            "Falha ao enviar código de validação por email para cliente - cliente não encontrado",
            "ID: " + id
        );
        return false;
    }

    public void verificationEmailAndSend(String email) throws Exception {
        Optional<UserEntity> optional = userRepository.findByEmailHash(sha256Util.generateHash(email));
        if (optional.isPresent()) {
            UserEntity user = optional.get();

            // 1. Gera o token JWT com o id do usuário
            String jwtToken = jwtUtil.generateTokenEmail(user.getId());

            // 2. Criptografa o token
            String tokenEncrypted = encryptionService.encryptToken(jwtToken);

            // 3. Faz o encode para URL
            String tokenBase64 = Base64.getUrlEncoder().encodeToString(tokenEncrypted.getBytes(StandardCharsets.UTF_8));

            // 4. Monta a URL de redefinição
            String urlForgotPassword = "http://localhost:5173/admin/store/auth/forgot-password/" + tokenBase64;

            String subject = "Recuperação de senha - Pratzzy";
            String body = "Olá " + user.getName() + ",\n\n"
                    + "Recebemos uma solicitação para redefinir a sua senha na plataforma Pratzzy.\n"
                    + "Para criar uma nova senha, clique no link abaixo:\n\n"
                    + urlForgotPassword + "\n\n"
                    + "Se você não solicitou essa alteração, ignore este e-mail.\n\n"
                    + "Atenciosamente,\nEquipe Pratzzy";

            String toEmail = decryptionService.decryptEmail(user.getEmail());
            sendEmail(toEmail, subject, body);

            eventLogService.logEvent(
                "INFO",
                "EmailService.verificationEmailAndSend",
                "verificationEmailAndSend",
                "Iniciando processo de recuperação de senha para usuário",
                "ID: " + user.getId()
            );
        } else {
            eventLogService.logEvent(
                "WARN",
                "EmailService.verificationEmailAndSend",
                "verificationEmailAndSend",
                "Tentativa de recuperação de senha para email não cadastrado",
                "Email: " + email
            );
        }
    }

    public void verificationEmailAndSendClient(String email) throws Exception {
        Optional<ClientEntity> optional = clientRepository.findByEmailHash(sha256Util.generateHash(email));
        if (optional.isPresent()) {
            ClientEntity client = optional.get();

            // 1. Gera o token JWT com o id do usuário
            String jwtToken = jwtUtil.generateTokenEmail(client.getId());

            // 2. Criptografa o token
            String tokenEncrypted = encryptionService.encryptToken(jwtToken);

            // 3. Faz o encode para URL
            String tokenBase64 = Base64.getUrlEncoder().encodeToString(tokenEncrypted.getBytes(StandardCharsets.UTF_8));

            // 4. Monta a URL de redefinição
            String urlForgotPassword = "http://localhost:5173/auth/forgot-password/" + tokenBase64;

            String subject = "Recuperação de senha - Pratzzy";
            String body = "Olá " + client.getName() + ",\n\n"
                    + "Recebemos uma solicitação para redefinir a sua senha na plataforma Pratzzy.\n"
                    + "Para criar uma nova senha, clique no link abaixo:\n\n"
                    + urlForgotPassword + "\n\n"
                    + "Se você não solicitou essa alteração, ignore este e-mail.\n\n"
                    + "Atenciosamente,\nEquipe Pratzzy";

            String toEmail = decryptionService.decryptEmail(client.getEmail());
            sendEmail(toEmail, subject, body);

            eventLogService.logEvent(
                "INFO",
                "EmailService.verificationEmailAndSendClient",
                "verificationEmailAndSendClient",
                "Iniciando processo de recuperação de senha para cliente",
                "ID: " + client.getId()
            );
        } else {
            eventLogService.logEvent(
                "WARN",
                "EmailService.verificationEmailAndSendClient",
                "verificationEmailAndSendClient",
                "Tentativa de recuperação de senha para email não cadastrado",
                "Email: " + email
            );
        }
    }
}
