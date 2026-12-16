package com.airline.common.web;

/** Forma única de todos los errores HTTP. `message` es un texto o una lista de textos. */
public record ErrorResponse(boolean status, Object message, String error, int httpStatus) {

    public static ErrorResponse of(int httpStatus, String error, Object message) {
        return new ErrorResponse(false, message, error, httpStatus);
    }
}
