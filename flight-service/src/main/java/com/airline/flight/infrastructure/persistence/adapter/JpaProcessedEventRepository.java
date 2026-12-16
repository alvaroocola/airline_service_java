package com.airline.flight.infrastructure.persistence.adapter;

import com.airline.flight.domain.ports.ProcessedEventRepository;
import com.airline.flight.infrastructure.persistence.repository.SpringDataProcessedEventRepository;
import org.springframework.stereotype.Repository;

@Repository
public class JpaProcessedEventRepository implements ProcessedEventRepository {

    private final SpringDataProcessedEventRepository jpa;

    public JpaProcessedEventRepository(SpringDataProcessedEventRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public boolean register(String eventKey) {
        return jpa.insertIfAbsent(eventKey) == 1;
    }
}
