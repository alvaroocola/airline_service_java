package com.airline.payment.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "card_tokens")
public class CardTokenJpaEntity {

    @Id
    @Column(length = 48)
    private String token;
    private String cardLast4;
    private String cardBrand;
    private String cardName;
    private boolean approved;
    @Column(nullable = false)
    private boolean used;
    @Column(nullable = false)
    private Instant createdAt;

    protected CardTokenJpaEntity() {
    }

    public CardTokenJpaEntity(String token, String cardLast4, String cardBrand, String cardName, boolean approved,
                              Instant createdAt) {
        this.token = token;
        this.cardLast4 = cardLast4;
        this.cardBrand = cardBrand;
        this.cardName = cardName;
        this.approved = approved;
        this.createdAt = createdAt;
    }

    public String getToken() { return token; }
    public String getCardLast4() { return cardLast4; }
    public String getCardBrand() { return cardBrand; }
    public String getCardName() { return cardName; }
    public boolean isApproved() { return approved; }
    public Instant getCreatedAt() { return createdAt; }
}
