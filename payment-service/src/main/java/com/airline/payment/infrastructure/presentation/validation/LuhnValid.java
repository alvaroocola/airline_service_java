package com.airline.payment.infrastructure.presentation.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Anotación de validación propia: la lógica está en el ConstraintValidator indicado. */
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = LuhnValidator.class)
public @interface LuhnValid {
    String message() default "cardNumber is not a valid card number";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
