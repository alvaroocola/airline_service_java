package com.airline.payment.domain.entities;

public enum RefundOutcome {
    REFUNDED("refunded"),
    ALREADY_REFUNDED("already-refunded"),
    NOT_FOUND("not-found");

    private final String code;

    RefundOutcome(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
