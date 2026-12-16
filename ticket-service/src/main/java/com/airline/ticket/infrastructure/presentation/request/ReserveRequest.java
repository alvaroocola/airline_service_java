package com.airline.ticket.infrastructure.presentation.request;

import com.airline.ticket.application.dto.ReserveCommand;
import com.airline.ticket.domain.entities.Fare;
import com.airline.ticket.domain.entities.Passenger;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

/**
 * El estado, el estado de pago y las fechas los decide el servidor: si el cliente los envía, se ignoran.
 * Tampoco hay campos de tarjeta: solo el token.
 */
public record ReserveRequest(
        @NotNull @Pattern(regexp = "^[a-fA-F0-9]{24}$", message = "flightId must be a valid id") String flightId,
        // @Valid dentro de la lista: sin él no se validan los elementos.
        @NotEmpty List<@Valid @NotNull PassengerRequest> passengers,
        @Positive @DecimalMax("1000000") BigDecimal price,
        @Pattern(regexp = "^(normal|club)$") String fare,
        @NotBlank String paymentMethod,
        @NotNull @Pattern(regexp = "^[a-f0-9]{48}$", message = "cardToken is not a valid token") String cardToken,
        @NotBlank @Email String email,
        @NotBlank @JsonProperty("class") String travelClass,
        @NotEmpty List<@NotNull @Pattern(regexp = "^[A-Z]\\d{1,3}$", message = "each seat must look like A12") String> seats,
        @NotNull Integer baggageAllowance) {

    public ReserveCommand toCommand() {
        List<Passenger> travellers = passengers.stream()
                .map(p -> new Passenger(p.name(), p.lastName(), p.document(), p.typeOfDocument()))
                .toList();
        return new ReserveCommand(flightId, travellers, seats, price,
                "club".equals(fare) ? Fare.CLUB : Fare.NORMAL, paymentMethod, cardToken, travelClass,
                baggageAllowance);
    }
}
