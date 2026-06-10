package com.emnuelht.API.Delivery.Component;

import com.emnuelht.API.Delivery.Entity.UserEntity;
import com.emnuelht.API.Delivery.Models.User;
import com.emnuelht.API.Delivery.Request.User.RegisterValidateRequest;
import com.emnuelht.API.Delivery.Services.EncryptionService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    // Service
    private final EncryptionService encryptionService;
    // Encoder
    private final PasswordEncoder passwordEncoder;
    // Util
    private final SHA256Util sha256Util;

    public UserMapper(EncryptionService encryptionService, PasswordEncoder passwordEncoder, SHA256Util sha256Util) {
        this.encryptionService = encryptionService;
        this.passwordEncoder = passwordEncoder;
        this.sha256Util = sha256Util;
    }

    public UserEntity toEntity(RegisterValidateRequest request) throws Exception {
        UserEntity user = new UserEntity();
        user.setName(request.getName());
        user.setEmail(encryptionService.encryptEmail(request.getEmail()));
        user.setEmailHash(sha256Util.generateHash(request.getEmail()));
        user.setCpf(encryptionService.encryptCPF(request.getCpf()));
        user.setCpfHash(sha256Util.generateHash(request.getCpf()));
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        return user;
    }

    public User toDTO(UserEntity user) throws Exception {
        User userDTO = new User();
        userDTO.setId(encryptionService.encryptId(user.getId()));
        userDTO.setEmail(user.getEmail());
        userDTO.setCpf(user.getCpf());
        userDTO.setPhone(user.getPhone());
        userDTO.setEmailVerified(user.isEmailVerified());
        userDTO.setCreatedAt(user.getCreatedAt());
        userDTO.setUpdatedAt(user.getUpdatedAt());
        return userDTO;
    }

    public UserEntity redefinitionPassword(String newPassword, UserEntity user) {
        user.setPassword(passwordEncoder.encode(newPassword));
        return user;
    }
}
