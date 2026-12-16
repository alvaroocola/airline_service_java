package com.airline.payment.domain.entities;

import java.time.Instant;

/** Lo único que se conserva de una tarjeta: nunca el número completo, el CVV ni la fecha. */
public record CardToken(String token, String cardLast4, String cardBrand, String cardName, boolean approved,
                        Instant createdAt) {
}
