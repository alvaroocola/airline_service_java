package com.airline.user.domain.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String id) {
        super("User not found " + id);
    }
}
