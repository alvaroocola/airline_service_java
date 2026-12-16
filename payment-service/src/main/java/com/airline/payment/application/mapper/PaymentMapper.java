package com.airline.payment.application.mapper;

import com.airline.payment.application.dto.PaymentDto;
import com.airline.payment.domain.entities.Payment;

public final class PaymentMapper {

    private PaymentMapper() {
    }

    public static PaymentDto toDto(Payment p) {
        return new PaymentDto(p.id(), p.ticketId(), p.price(), p.currency(), p.paymentMethod(),
                p.paymentStatus().name(), p.cardLast4(), p.cardBrand(), p.cardName(), p.createdAt(), p.updatedAt());
    }
}
