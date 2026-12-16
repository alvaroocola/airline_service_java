package com.airline.payment.infrastructure.adapters;

import com.airline.payment.domain.entities.Card;
import com.airline.payment.domain.ports.ApprovalPolicy;
import org.springframework.stereotype.Component;

/** Determinista (sin azar): las tarjetas terminadas en 0002 se rechazan. */
@Component("simulatedApproval")
public class SimulatedApprovalPolicy implements ApprovalPolicy {
    @Override
    public boolean approves(String cardNumber) {
        return !Card.isTestDecline(cardNumber);
    }
}
