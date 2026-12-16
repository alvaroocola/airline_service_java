package com.airline.ticket.domain.constants;

public final class TicketConstants {
    /** Sin los caracteres que se confunden al leerlos o dictarlos (0/O, 1/I/L). */
    public static final String BOOKING_CODE_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    public static final int BOOKING_CODE_LENGTH = 8;
    public static final int DEFAULT_PAGE_SIZE = 50;
    public static final int MAX_PAGE_SIZE = 200;
    public static final String CURRENCY = "PEN";

    private TicketConstants() {
    }
}
