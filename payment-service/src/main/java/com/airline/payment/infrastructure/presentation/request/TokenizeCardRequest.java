package com.airline.payment.infrastructure.presentation.request;

import com.airline.payment.infrastructure.presentation.validation.LuhnValid;
import com.airline.payment.infrastructure.presentation.validation.NotExpired;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TokenizeCardRequest(
        @NotBlank @LuhnValid String cardNumber,
        @NotBlank @Size(max = 60) String cardName,
        @NotBlank @Pattern(regexp = "^\\d{1,2}/\\d{4}$", message = "cardExpDate must be M/YYYY") @NotExpired
        String cardExpDate) {

    /** Constructor compacto del record: quita espacios y guiones antes de validar. */
    public TokenizeCardRequest {
        cardNumber = cardNumber == null ? null : cardNumber.replaceAll("[\\s-]", "");
    }

    /** Un record imprime todos sus campos: aquí se oculta el número para que nunca acabe en un log. */
    @Override
    public String toString() {
        return "TokenizeCardRequest[***]";
    }
}
