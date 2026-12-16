package com.airline.ticket.infrastructure.adapters;

import com.airline.ticket.application.services.InventorySync;
import com.airline.ticket.application.services.Refunds;
import com.airline.ticket.application.usecases.ExpireStaleTickets;
import com.airline.ticket.domain.ports.LeaseRepository;
import java.time.Duration;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;

@Component
public class BookingSchedulers {

    private static final Logger log = LoggerFactory.getLogger(BookingSchedulers.class);

    private final InventorySync inventory;
    private final Refunds refunds;
    private final ExpireStaleTickets expireStaleTickets;
    private final LeaseRepository lease;
    private final Duration pendingTtl;
    private final Duration syncEvery;
    private final String instanceId = UUID.randomUUID().toString();

    public BookingSchedulers(InventorySync inventory, Refunds refunds, ExpireStaleTickets expireStaleTickets,
                             LeaseRepository lease,
                             @Value("${airline.pending-ticket-ttl-ms}") long pendingTtlMs,
                             @Value("${airline.inventory-sync-every-ms}") long syncEveryMs) {
        this.inventory = inventory;
        this.refunds = refunds;
        this.expireStaleTickets = expireStaleTickets;
        this.lease = lease;
        this.pendingTtl = Duration.ofMillis(pendingTtlMs);
        this.syncEvery = Duration.ofMillis(syncEveryMs);
    }

    /** Reintenta lo que flight-service o payment-service no confirmaron. Solo una réplica a la vez. */
    @Scheduled(fixedDelayString = "${airline.inventory-sync-every-ms}")
    public void relay() {
        if (!lease.acquire("booking-sync", instanceId, syncEvery.multipliedBy(3))) {
            return;
        }
        int seats = inventory.deliverPending();
        int refunded = refunds.processPending();
        if (seats > 0 || refunded > 0) {
            log.info("{} pending seat change(s) delivered, {} refund(s) completed", seats, refunded);
        }
    }

    @Scheduled(fixedDelayString = "PT1M")
    public void expirePending() {
        int expired = expireStaleTickets.execute(pendingTtl);
        if (expired > 0) {
            log.info("{} pending ticket(s) expired and their seats were released", expired);
        }
    }
}
