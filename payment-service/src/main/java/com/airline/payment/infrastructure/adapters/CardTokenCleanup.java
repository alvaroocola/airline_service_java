package com.airline.payment.infrastructure.adapters;

import com.airline.payment.domain.ports.CardTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** MySQL no tiene índices TTL como Mongo: se borran los tokens caducados periódicamente. */
@Component
public class CardTokenCleanup {

    private final CardTokenRepository tokens;

    public CardTokenCleanup(CardTokenRepository tokens) {
        this.tokens = tokens;
    }

    @Scheduled(fixedDelayString = "PT1M", initialDelayString = "PT1M")
    public void purge() {
        tokens.deleteExpired();
    }
}
