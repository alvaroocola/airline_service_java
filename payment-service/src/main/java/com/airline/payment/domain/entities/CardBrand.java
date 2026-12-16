package com.airline.payment.domain.entities;

public enum CardBrand {
    VISA, MASTERCARD, AMEX, OTHER;

    public String code() {
        return name().toLowerCase();
    }
}
