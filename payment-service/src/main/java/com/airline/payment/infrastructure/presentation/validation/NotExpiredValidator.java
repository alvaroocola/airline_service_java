package com.airline.payment.infrastructure.presentation.validation;

import com.airline.payment.domain.entities.Card;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.YearMonth;

public class NotExpiredValidator implements ConstraintValidator<NotExpired, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value != null && Card.notExpired(value, YearMonth.now());
    }
}
