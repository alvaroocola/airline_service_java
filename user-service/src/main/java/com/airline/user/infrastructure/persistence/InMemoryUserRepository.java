package com.airline.user.infrastructure.persistence;

import com.airline.user.domain.entities.User;
import com.airline.user.domain.ports.UserRepository;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** En memoria, como el original. Varias peticiones escriben a la vez: ConcurrentHashMap, no HashMap. */
@Repository
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> users = new ConcurrentHashMap<>();

    @Override
    public User save(User u) {
        User stored = new User(UUID.randomUUID().toString(), u.name(), u.lastName(), u.address(), u.phone(),
                u.email(), u.country(), u.passport(), u.passwordHash(), u.numberFlights(), u.hasFlight(), u.status());
        users.put(stored.id(), stored);
        return stored;
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(users.get(id));
    }
}
