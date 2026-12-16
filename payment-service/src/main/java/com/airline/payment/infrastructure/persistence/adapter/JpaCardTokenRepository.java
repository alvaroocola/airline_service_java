package com.airline.payment.infrastructure.persistence.adapter;

import com.airline.payment.domain.constants.PaymentConstants;
import com.airline.payment.domain.entities.CardToken;
import com.airline.payment.domain.ports.CardTokenRepository;
import com.airline.payment.infrastructure.persistence.entity.CardTokenJpaEntity;
import com.airline.payment.infrastructure.persistence.repository.SpringDataCardTokenRepository;
import java.time.Clock;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JpaCardTokenRepository implements CardTokenRepository {

    private final SpringDataCardTokenRepository jpa;
    private final Clock clock;

    public JpaCardTokenRepository(SpringDataCardTokenRepository jpa, Clock clock) {
        this.jpa = jpa;
        this.clock = clock;
    }

    @Override
    public void save(CardToken t) {
        jpa.save(new CardTokenJpaEntity(t.token(), t.cardLast4(), t.cardBrand(), t.cardName(), t.approved(),
                t.createdAt()));
    }

    @Override
    @Transactional
    public Optional<CardToken> consume(String token) {
        if (token == null || jpa.markUsed(token, clock.instant().minus(PaymentConstants.CARD_TOKEN_TTL)) == 0) {
            return Optional.empty();
        }
        return jpa.findById(token).map(e -> new CardToken(e.getToken(), e.getCardLast4(), e.getCardBrand(),
                e.getCardName(), e.isApproved(), e.getCreatedAt()));
    }

    @Override
    @Transactional
    public int deleteExpired() {
        return jpa.deleteOlderThan(clock.instant().minus(PaymentConstants.CARD_TOKEN_TTL));
    }
}
