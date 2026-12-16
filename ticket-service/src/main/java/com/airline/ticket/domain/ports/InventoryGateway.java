package com.airline.ticket.domain.ports;

import com.airline.ticket.domain.entities.InventoryChange;

public interface InventoryGateway {
    /** Entrega el aviso y espera confirmación; lanza si no se pudo entregar. */
    void deliver(InventoryChange change);
}
