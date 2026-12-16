package com.airline.ticket.domain.exceptions;

import java.math.BigDecimal;

public class PriceChangedException extends RuntimeException {
    public PriceChangedException(BigDecimal expected, BigDecimal current) {
        super("Price changed: expected " + expected + ", current " + current);
    }
}
