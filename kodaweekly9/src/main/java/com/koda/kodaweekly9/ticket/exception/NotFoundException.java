package com.koda.kodaweekly9.ticket.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(long id) {
        super("Ticket with ID" + id + " was not found");
    }
}
