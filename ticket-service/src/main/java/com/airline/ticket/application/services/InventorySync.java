package com.airline.ticket.application.services;

import com.airline.ticket.domain.entities.InventoryChange;
import com.airline.ticket.domain.ports.InventoryGateway;
import com.airline.ticket.domain.ports.TicketRepository;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Patrón outbox: el estado de entrega vive en el propio ticket, así que cambiarlo y dejar el aviso
 * pendiente es una sola escritura. Si flight-service está caído, se reintenta.
 * Es un "service" y no un caso de uso porque lo comparten la reserva, la cancelación y el relevo.
 */
@Service
public class InventorySync {

    private static final Logger log = LoggerFactory.getLogger(InventorySync.class);

    private final TicketRepository tickets;
    private final InventoryGateway inventory;
    private final Executor executor;
    /** Singleton: este campo lo comparten todos los hilos; AtomicBoolean evita la condición de carrera. */
    private final AtomicBoolean running = new AtomicBoolean();

    public InventorySync(TicketRepository tickets, InventoryGateway inventory,
                         @Qualifier("backgroundExecutor") Executor executor) {
        this.tickets = tickets;
        this.inventory = inventory;
        this.executor = executor;
    }

    /** Entrega lo pendiente. Devuelve cuántos avisos se confirmaron. */
    public int deliverPending() {
        if (!running.compareAndSet(false, true)) {
            return 0;
        }
        int delivered = 0;
        try {
            for (InventoryChange change : tickets.findPendingInventoryChanges(50)) {
                try {
                    inventory.deliver(change);
                } catch (RuntimeException exception) {
                    log.warn("Inventory {} for ticket {} not delivered: {}", change.action(), change.ticketId(),
                            exception.getMessage());
                    break; // se conserva el orden y se reintenta en la próxima vuelta
                }
                tickets.markInventorySynced(change.ticketId(), change.action());
                delivered++;
            }
        } finally {
            running.set(false);
        }
        return delivered;
    }

    /** Intento inmediato en otro hilo tras reservar o cancelar. Nunca hace fallar la petición. */
    public void trigger() {
        executor.execute(() -> {
            try {
                deliverPending();
            } catch (RuntimeException exception) {
                log.warn("Inventory sync failed: {}", exception.getMessage());
            }
        });
    }
}
