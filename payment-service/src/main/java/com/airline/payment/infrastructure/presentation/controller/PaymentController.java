package com.airline.payment.infrastructure.presentation.controller;

import com.airline.payment.application.dto.CardTokenDto;
import com.airline.payment.application.dto.PaymentDto;
import com.airline.payment.application.usecases.GetPayment;
import com.airline.payment.application.usecases.TokenizeCard;
import com.airline.payment.infrastructure.presentation.request.TokenizeCardRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final TokenizeCard tokenizeCard;
    private final GetPayment getPayment;

    public PaymentController(TokenizeCard tokenizeCard, GetPayment getPayment) {
        this.tokenizeCard = tokenizeCard;
        this.getPayment = getPayment;
    }

    /** El navegador cambia aquí la tarjeta por un token; solo el token sigue camino. */
    @PostMapping("/tokens")
    @ResponseStatus(HttpStatus.CREATED)
    public CardTokenDto tokenize(@Valid @RequestBody TokenizeCardRequest request) {
        return tokenizeCard.execute(request.cardNumber(), request.cardName());
    }

    @GetMapping("/{id}")
    public PaymentDto byId(@PathVariable @Pattern(regexp = "^[a-fA-F0-9]{24}$", message = "id must be a valid id")
                           String id) {
        return getPayment.execute(id);
    }
}
