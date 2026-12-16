package com.airline.user.domain.ports;

public interface PasswordHasher {
    String hash(String rawPassword);
}
