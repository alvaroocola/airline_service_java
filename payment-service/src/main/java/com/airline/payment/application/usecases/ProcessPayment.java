package com.airline.payment.application.usecases;

import com.airline.payment.application.dto.ChargeCommand;
import com.airline.payment.domain.entities.CardToken;
import com.airline.payment.domain.entities.Payment;
import com.airline.payment.domain.entities.PaymentStatus;
import com.airline.payment.domain.exceptions.InvalidCardTokenException;
import com.airline.payment.domain.ports.CardTokenRepository;
import com.airline.payment.domain.ports.PaymentRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProcessPayment {

    private final PaymentRepository payments;
    private final CardTokenRepository tokens;
    private final Clock clock;

    public ProcessPayment(PaymentRepository payments, CardTokenRepository tokens, Clock clock) {
        this.payments = payments;
        this.tokens = tokens;
        this.clock = clock;
    }

    /**
     * true si se aprueba, false si se rechaza. Consumir el token y registrar el pago son una sola
     * transacción: si el registro falla (unchecked), el rollback deja el token sin usar.
     */
    @Transactional
    public boolean execute(ChargeCommand command) {
        CardToken card = tokens.consume(command.cardToken()).orElseThrow(InvalidCardTokenException::new);
        Instant now = clock.instant();
        payments.save(new Payment(null, command.ticketId(), command.price(), command.currency(),
                command.paymentMethod(), card.approved() ? PaymentStatus.COMPLETED : PaymentStatus.FAILED,
                card.cardLast4(), card.cardBrand(), card.cardName(), now, now, null));
        return card.approved();
    }
}
