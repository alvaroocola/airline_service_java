package com.airline.ticket.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "leases")
public class LeaseJpaEntity {

    @Id
    @Column(length = 60)
    private String name;
    @Column(nullable = false, length = 40)
    private String owner;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    protected LeaseJpaEntity() {
    }
}
