package com.airline.payment.domain.ports;

/** La "pasarela": decide si una tarjeta se aprueba. Tiene dos implementaciones (@Primary y @Qualifier). */
public interface ApprovalPolicy {
    boolean approves(String cardNumber);
}
