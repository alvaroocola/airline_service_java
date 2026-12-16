package com.airline.flight.domain.entities;

import java.math.BigDecimal;

public record Fares(BigDecimal farePEN, BigDecimal clubFarePEN, BigDecimal seatFeePEN) {
}
