package com.airline.user.domain.ports;

import com.airline.user.domain.entities.User;
import java.util.Optional;

public interface UserRepository {
    User save(User user);

    Optional<User> findById(String id);
}
