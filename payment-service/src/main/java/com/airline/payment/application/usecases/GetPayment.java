package com.airline.payment.application.usecases;

import com.airline.payment.application.dto.PaymentDto;
import com.airline.payment.application.mapper.PaymentMapper;
import com.airline.payment.domain.exceptions.PaymentNotFoundException;
import com.airline.payment.domain.ports.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetPayment {

    private final PaymentRepository payments;

    public GetPayment(PaymentRepository payments) {
        this.payments = payments;
    }

    @Transactional(readOnly = true)
    public PaymentDto execute(String id) {
        return payments.findById(id)
                .map(PaymentMapper::toDto)
                .orElseThrow(() -> new PaymentNotFoundException(id));
    }
}
