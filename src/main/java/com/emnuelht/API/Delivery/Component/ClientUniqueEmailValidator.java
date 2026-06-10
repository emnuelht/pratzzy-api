package com.emnuelht.API.Delivery.Component;

import com.emnuelht.API.Delivery.Annotation.ClientUniqueEmail;
import com.emnuelht.API.Delivery.Repository.ClientRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

@Component
public class ClientUniqueEmailValidator implements ConstraintValidator<ClientUniqueEmail, String> {
    // Repository
    private final ClientRepository clientRepository;
    // Util
    private final SHA256Util sha256Util;

    public ClientUniqueEmailValidator(ClientRepository clientRepository, SHA256Util sha256Util) {
        this.clientRepository = clientRepository;
        this.sha256Util = sha256Util;
    }

    @Override
    public boolean isValid(String email, ConstraintValidatorContext constraintValidatorContext) {
        try {
            if (email == null || email.isEmpty()) {
                return true;
            }
            return !clientRepository.existsByEmailHash(sha256Util.generateHash(email));
        } catch (Exception e) {
            return true;
        }
    }
}
