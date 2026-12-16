package com.airline.user.application.dto;

/** Sin contraseña: la entidad nunca se devuelve tal cual. */
public record UserDto(String id, String name, String lastName, String address, String phone, String email,
                      String country, String passport, int numberFlights, boolean hasFlight, String status) {
}
