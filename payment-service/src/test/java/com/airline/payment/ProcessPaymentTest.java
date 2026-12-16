package com.airline.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.airline.payment.application.dto.ChargeCommand;
import com.airline.payment.application.usecases.ProcessPayment;
import com.airline.payment.domain.entities.CardToken;
import com.airline.payment.domain.entities.Payment;
import com.airline.payment.domain.entities.PaymentStatus;
import com.airline.payment.domain.exceptions.InvalidCardTokenException;
import com.airline.payment.domain.ports.CardTokenRepository;
import com.airline.payment.domain.ports.PaymentRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProcessPaymentTest {

    @Mock
    private PaymentRepository payments;
    @Mock
    private CardTokenRepository tokens;

    private final Clock clock = Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), ZoneOffset.UTC);
    private final ChargeCommand command = new ChargeCommand("T1", new BigDecimal("100"), "PEN", "credit", "abc");

    @Test
    void declinedCardIsRecordedAsFailed() {
        when(tokens.consume("abc")).thenReturn(Optional.of(
                new CardToken("abc", "0002", "visa", "ANA", false, clock.instant())));

        assertFalse(new ProcessPayment(payments, tokens, clock).execute(command));

        ArgumentCaptor<Payment> saved = ArgumentCaptor.forClass(Payment.class);
        verify(payments).save(saved.capture());
        assertEquals(PaymentStatus.FAILED, saved.getValue().paymentStatus());
    }

    @Test
    void unknownTokenIsRejectedAndNothingIsSaved() {
        when(tokens.consume("abc")).thenReturn(Optional.empty());

        assertThrows(InvalidCardTokenException.class,
                () -> new ProcessPayment(payments, tokens, clock).execute(command));
        verify(payments, never()).save(any());
    }
}
