package com.airline.common.messaging;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación propia: marca un método que responde a un mensaje de Redis (el @MessagePattern de NestJS).
 * RetentionPolicy.RUNTIME es imprescindible: sin él no se podría leer por reflexión al arrancar.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MessagePattern {
    String value();
}
