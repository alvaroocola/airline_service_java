package com.airline.payment.domain.ports;

import com.airline.payment.domain.entities.CardToken;
import java.util.Optional;

public interface CardTokenRepository {
    void save(CardToken token);

    /** Usa el token una sola vez. Vacío si no existe, ya se usó o caducó. */
    Optional<CardToken> consume(String token);

    int deleteExpired();
}
