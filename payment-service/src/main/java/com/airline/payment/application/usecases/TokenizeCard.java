package com.airline.payment.application.usecases;

import com.airline.payment.application.dto.CardTokenDto;
import com.airline.payment.domain.entities.Card;
import com.airline.payment.domain.entities.CardToken;
import com.airline.payment.domain.ports.ApprovalPolicy;
import com.airline.payment.domain.ports.CardTokenRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TokenizeCard {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final CardTokenRepository tokens;
    private final ApprovalPolicy approval;
    private final Clock clock;

    public TokenizeCard(CardTokenRepository tokens, ApprovalPolicy approval, Clock clock) {
        this.tokens = tokens;
        this.approval = approval;
        this.clock = clock;
    }

    /** El número solo existe aquí, en memoria: se guardan los últimos 4 dígitos, la marca y la decisión. */
    @Transactional
    public CardTokenDto execute(String cardNumber, String cardName) {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);
        CardToken card = new CardToken(token, Card.last4(cardNumber), Card.brand(cardNumber).code(), cardName,
                approval.approves(cardNumber), clock.instant());
        tokens.save(card);
        return new CardTokenDto(token, card.cardLast4(), card.cardBrand());
    }
}
