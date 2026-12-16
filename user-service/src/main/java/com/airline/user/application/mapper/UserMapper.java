package com.airline.user.application.mapper;

import com.airline.user.application.dto.UserDto;
import com.airline.user.domain.entities.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserDto toDto(User u) {
        return new UserDto(u.id(), u.name(), u.lastName(), u.address(), u.phone(), u.email(), u.country(),
                u.passport(), u.numberFlights(), u.hasFlight(), u.status().name());
    }
}
