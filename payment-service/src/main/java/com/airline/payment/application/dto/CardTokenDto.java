package com.airline.payment.application.dto;

public record CardTokenDto(String token, String cardLast4, String cardBrand) {
}
