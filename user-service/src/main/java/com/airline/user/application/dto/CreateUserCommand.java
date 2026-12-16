package com.airline.user.application.dto;

public record CreateUserCommand(String name, String lastName, String address, String phone, String email,
                                String country, String passport, String password) {
}
