package com.airline.payment.domain.constants;

import java.time.Duration;

public final class PaymentConstants {
    public static final String DECLINED_TEST_CARD_SUFFIX = "0002";
    /** Los tokens caducan: la reserva los usa de inmediato. */
    public static final Duration CARD_TOKEN_TTL = Duration.ofMinutes(15);

    private PaymentConstants() {
    }
}
