package com.airline.flight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.airline.flight.application.usecases.ChangeFlightSeats;
import com.airline.flight.domain.entities.SeatChangeResult;
import com.airline.flight.domain.ports.FlightRepository;
import com.airline.flight.domain.ports.ProcessedEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Prueba unitaria con Mockito: los puertos se sustituyen por dobles. */
@ExtendWith(MockitoExtension.class)
class ChangeFlightSeatsTest {

    @Mock
    private FlightRepository flights;
    @Mock
    private ProcessedEventRepository events;
    @InjectMocks
    private ChangeFlightSeats changeSeats;

    @Test
    void reservingSubtractsSeats() {
        when(events.register("reserve:T1")).thenReturn(true);
        when(flights.addAvailableSeats("F1", -2)).thenReturn(true);

        assertEquals(SeatChangeResult.APPLIED,
                changeSeats.execute(ChangeFlightSeats.Action.RESERVE, "T1", "F1", 2));
    }

    @Test
    void repeatedEventDoesNothing() {
        when(events.register("release:T1")).thenReturn(false);

        assertEquals(SeatChangeResult.DUPLICATE,
                changeSeats.execute(ChangeFlightSeats.Action.RELEASE, "T1", "F1", 2));
        verify(flights, never()).addAvailableSeats(any(), anyInt());
    }
}
