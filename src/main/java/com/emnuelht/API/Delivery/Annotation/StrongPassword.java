package com.emnuelht.API.Delivery.Annotation;

import com.emnuelht.API.Delivery.Configuration.StrongPasswordValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = StrongPasswordValidator.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface StrongPassword {
    String message() default "A senha deve conter ao menos uma letra maiúscula, um número e um caractere especial!";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
