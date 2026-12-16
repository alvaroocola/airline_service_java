package com.airline.user.application.usecases;

import com.airline.user.application.dto.CreateUserCommand;
import com.airline.user.application.dto.UserDto;
import com.airline.user.application.mapper.UserMapper;
import com.airline.user.domain.constants.UserStatus;
import com.airline.user.domain.entities.User;
import com.airline.user.domain.ports.PasswordHasher;
import com.airline.user.domain.ports.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class CreateUser {

    private final UserRepository users;
    private final PasswordHasher hasher;

    public CreateUser(UserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public UserDto execute(CreateUserCommand c) {
        User user = new User(null, c.name(), c.lastName(), c.address(), c.phone(), c.email(), c.country(),
                c.passport(), hasher.hash(c.password()), 0, false, UserStatus.INACTIVE);
        return UserMapper.toDto(users.save(user));
    }
}
