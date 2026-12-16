package com.airline.ticket.infrastructure.persistence.adapter;

import com.airline.ticket.domain.ports.LeaseRepository;
import com.airline.ticket.infrastructure.persistence.repository.SpringDataLeaseRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JpaLeaseRepository implements LeaseRepository {

    private final SpringDataLeaseRepository jpa;
    private final Clock clock;

    public JpaLeaseRepository(SpringDataLeaseRepository jpa, Clock clock) {
        this.jpa = jpa;
        this.clock = clock;
    }

    @Override
    @Transactional
    public boolean acquire(String name, String owner, Duration ttl) {
        Instant now = clock.instant();
        Instant until = now.plus(ttl);
        return jpa.insertIfAbsent(name, owner, until) == 1 || jpa.takeOver(name, owner, until, now) == 1;
    }
}
