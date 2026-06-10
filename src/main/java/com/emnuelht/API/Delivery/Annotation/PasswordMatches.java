package com.emnuelht.API.Delivery.Annotation;

import com.emnuelht.API.Delivery.Component.PasswordMatchesValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordMatchesValidator.class)
@Documented
public @interface PasswordMatches {
    String message() default "As senhas não coincidem!";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

