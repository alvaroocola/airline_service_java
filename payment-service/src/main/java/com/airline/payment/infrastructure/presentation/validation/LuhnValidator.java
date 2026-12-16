package com.airline.payment.infrastructure.presentation.validation;

import com.airline.payment.domain.entities.Card;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LuhnValidator implements ConstraintValidator<LuhnValid, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value != null && Card.luhnValid(value);
    }
}
