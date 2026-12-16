package com.airline.payment.infrastructure.persistence.entity;

import com.airline.payment.domain.entities.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments", indexes = @Index(name = "ix_payment_ticket", columnList = "ticket_id"))
public class PaymentJpaEntity {

    @Id
    @Column(length = 24)
    private String id;
    @Column(name = "ticket_id", nullable = false, length = 24)
    private String ticketId;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    private String currency;
    private String paymentMethod;
    /** STRING y no ORDINAL: reordenar el enum no corrompe los datos guardados. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus paymentStatus;
    private String cardLast4;
    private String cardBrand;
    private String cardName;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant refundedAt;

    protected PaymentJpaEntity() {
    }

    public PaymentJpaEntity(String id, String ticketId, BigDecimal price, String currency, String paymentMethod,
                            PaymentStatus paymentStatus, String cardLast4, String cardBrand, String cardName,
                            Instant createdAt, Instant updatedAt, Instant refundedAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.price = price;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.cardLast4 = cardLast4;
        this.cardBrand = cardBrand;
        this.cardName = cardName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.refundedAt = refundedAt;
    }

    public String getId() { return id; }
    public String getTicketId() { return ticketId; }
    public BigDecimal getPrice() { return price; }
    public String getCurrency() { return currency; }
    public String getPaymentMethod() { return paymentMethod; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public String getCardLast4() { return cardLast4; }
    public String getCardBrand() { return cardBrand; }
    public String getCardName() { return cardName; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getRefundedAt() { return refundedAt; }
}
