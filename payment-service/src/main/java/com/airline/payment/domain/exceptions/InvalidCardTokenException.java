package com.airline.payment.domain.exceptions;

public class InvalidCardTokenException extends RuntimeException {
    public InvalidCardTokenException() {
        super("Card token is invalid, expired or already used");
    }
}
