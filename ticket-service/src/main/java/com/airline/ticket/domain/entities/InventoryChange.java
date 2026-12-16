package com.airline.ticket.domain.entities;

public record InventoryChange(String ticketId, String flightId, int amount, InventoryAction action) {
}
