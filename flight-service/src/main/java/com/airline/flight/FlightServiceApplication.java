package com.airline.flight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** scanBasePackages reemplaza el paquete por defecto: se listan el propio y el común. */
@SpringBootApplication(scanBasePackages = {"com.airline.flight", "com.airline.common"})
public class FlightServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FlightServiceApplication.class, args);
    }
}
