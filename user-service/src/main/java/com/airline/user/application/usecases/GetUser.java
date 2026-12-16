package com.airline.user.application.usecases;

import com.airline.user.application.dto.UserDto;
import com.airline.user.application.mapper.UserMapper;
import com.airline.user.domain.exceptions.UserNotFoundException;
import com.airline.user.domain.ports.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class GetUser {

    private final UserRepository users;

    public GetUser(UserRepository users) {
        this.users = users;
    }

    public UserDto execute(String id) {
        return users.findById(id)
                .map(UserMapper::toDto)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
