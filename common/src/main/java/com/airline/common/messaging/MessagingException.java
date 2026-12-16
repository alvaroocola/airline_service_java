package com.airline.common.messaging;

/** No se obtuvo respuesta: nadie escucha, se agotó el tiempo o el otro servicio falló. */
public class MessagingException extends RuntimeException {
    public MessagingException(String message) {
        super(message);
    }

    public MessagingException(String message, Throwable cause) {
        super(message, cause);
    }
}
