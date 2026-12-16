package com.airline.payment.infrastructure.adapters;

import com.airline.payment.domain.ports.ApprovalPolicy;
import org.springframework.stereotype.Component;

@Component("rejectAllApproval")
public class RejectAllApprovalPolicy implements ApprovalPolicy {
    @Override
    public boolean approves(String cardNumber) {
        return false;
    }
}
