package com.airline.ticket.domain.ports;

import com.airline.ticket.domain.entities.InventoryAction;
import com.airline.ticket.domain.entities.InventoryChange;
import com.airline.ticket.domain.entities.PageResult;
import com.airline.ticket.domain.entities.PaymentState;
import com.airline.ticket.domain.entities.Ticket;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TicketRepository {
    /** Guarda el ticket Pending. Lanza SeatUnavailableException si algún asiento ya está tomado. */
    Ticket createPending(Ticket ticket);

    Optional<Ticket> findById(String id);

    PageResult<Ticket> findPage(int page, int size);

    /** Marca el ticket Booked con el pago completado. */
    Ticket confirm(String id);

    /** Marca el ticket Canceled y libera sus asientos. */
    void cancel(String id);

    /** Cancela los Pending anteriores a `olderThan`. Devuelve cuántos. */
    int cancelStalePending(Instant olderThan);

    List<String> findOccupiedSeats(String flightId);

    /** Tickets no cancelados en los que viaja ese documento. */
    List<Ticket> findActiveByDocument(String document);

    /** Cambios de asientos que flight-service aún no confirmó. */
    List<InventoryChange> findPendingInventoryChanges(int limit);

    void markInventorySynced(String ticketId, InventoryAction action);

    /** Tickets cancelados cuyo cobro sigue sin devolverse. */
    List<String> findPendingRefunds(int limit);

    void setPaymentState(String ticketId, PaymentState state);
}
