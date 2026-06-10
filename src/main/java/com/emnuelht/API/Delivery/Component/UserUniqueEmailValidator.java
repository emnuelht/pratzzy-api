package com.emnuelht.API.Delivery.Component;

import com.emnuelht.API.Delivery.Annotation.UserUniqueEmail;
import com.emnuelht.API.Delivery.Repository.UserRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserUniqueEmailValidator implements ConstraintValidator<UserUniqueEmail, String> {
    // Repository
    private final UserRepository userRepository;
    // Util
    private final SHA256Util sha256Util;

    public UserUniqueEmailValidator(UserRepository userRepository, SHA256Util sha256Util) {
        this.userRepository = userRepository;
        this.sha256Util = sha256Util;
    }

    @Override
    public boolean isValid(String email, ConstraintValidatorContext constraintValidatorContext) {
        try {
            if (email == null || email.isEmpty()) {
                return true;
            }
            return !userRepository.existsByEmailHash(sha256Util.generateHash(email));
        } catch (Exception e) {
            return true;
        }
    }
}
