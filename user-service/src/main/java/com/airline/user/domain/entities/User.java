package com.airline.user.domain.entities;

import com.airline.user.domain.constants.UserStatus;

public record User(String id, String name, String lastName, String address, String phone, String email,
                   String country, String passport, String passwordHash, int numberFlights, boolean hasFlight,
                   UserStatus status) {

    /** Un record imprime todos sus campos: se oculta el hash de la contraseña. */
    @Override
    public String toString() {
        return "User[id=" + id + "]";
    }
}
