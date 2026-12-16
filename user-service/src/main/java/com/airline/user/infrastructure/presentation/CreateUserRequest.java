package com.airline.user.infrastructure.presentation;

import com.airline.user.application.dto.CreateUserCommand;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateUserRequest(
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]+$") String name,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]+$") String lastName,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]+$") String address,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]+$") String phone,
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "^[A-Z0-9]{9}$", message = "Passport number must be a 9-character alphanumeric string.")
        String passport,
        @NotBlank @Pattern(regexp = "^[A-Za-z]+$") String country,
        @NotBlank @StrongPassword String password) {

    public CreateUserCommand toCommand() {
        return new CreateUserCommand(name, lastName, address, phone, email, country, passport, password);
    }

    @Override
    public String toString() {
        return "CreateUserRequest[***]";
    }
}
