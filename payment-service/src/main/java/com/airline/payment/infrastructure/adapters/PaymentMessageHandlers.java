package com.airline.payment.infrastructure.adapters;

import com.airline.common.messaging.MessagePattern;
import com.airline.common.web.ApiResponse;
import com.airline.payment.application.dto.ChargeCommand;
import com.airline.payment.application.usecases.ProcessPayment;
import com.airline.payment.application.usecases.RefundPayment;
import com.airline.payment.domain.entities.RefundOutcome;
import com.airline.payment.domain.exceptions.InvalidCardTokenException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Mensajes de ticket-service. 200 aprobado, 402 rechazado, 500 no se sabe si se cobró. */
@Component
public class PaymentMessageHandlers {

    public record RefundRequest(String ticketId) {
    }

    private static final Logger log = LoggerFactory.getLogger(PaymentMessageHandlers.class);

    private final ProcessPayment processPayment;
    private final RefundPayment refundPayment;

    public PaymentMessageHandlers(ProcessPayment processPayment, RefundPayment refundPayment) {
        this.processPayment = processPayment;
        this.refundPayment = refundPayment;
    }

    @MessagePattern("TicketReserved")
    public ApiResponse<Void> charge(ChargeCommand command) {
        try {
            if (processPayment.execute(command)) {
                return ApiResponse.success(null, "Success payment", 200);
            }
            return ApiResponse.failure("Payment Error", "Invalid Card", 402);
        } catch (InvalidCardTokenException exception) {
            return ApiResponse.failure("Payment Error", "Invalid Card", 402);
        } catch (RuntimeException exception) {
            log.error("Payment could not be processed: {}", exception.getMessage());
            return ApiResponse.failure("Payment Error", "Internal error", 500);
        }
    }

    @MessagePattern("TicketRefund")
    public ApiResponse<Map<String, String>> refund(RefundRequest request) {
        try {
            RefundOutcome outcome = refundPayment.execute(request.ticketId());
            if (outcome == RefundOutcome.NOT_FOUND) {
                return ApiResponse.failure("Refund Error", "No approved payment for this ticket", 404);
            }
            return ApiResponse.success(Map.of("outcome", outcome.code()),
                    outcome == RefundOutcome.REFUNDED ? "Refunded" : "Already refunded", 200);
        } catch (RuntimeException exception) {
            log.error("Refund could not be processed: {}", exception.getMessage());
            return ApiResponse.failure("Refund Error", "Internal error", 500);
        }
    }
}
