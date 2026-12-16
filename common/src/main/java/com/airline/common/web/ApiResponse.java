package com.airline.common.web;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Respuesta envuelta, igual que el ResponseDto del original. Los campos nulos no se envían. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(boolean status, String message, T data, String error, int httpStatus) {

    public static <T> ApiResponse<T> success(T data, String message, int httpStatus) {
        return new ApiResponse<>(true, message, data, null, httpStatus);
    }

    public static <T> ApiResponse<T> failure(String error, String message, int httpStatus) {
        return new ApiResponse<>(false, message, null, error, httpStatus);
    }
}
