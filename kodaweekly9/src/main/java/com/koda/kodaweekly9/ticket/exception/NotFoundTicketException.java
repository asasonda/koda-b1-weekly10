package com.koda.kodaweekly9.ticket.exception;

public class NotFoundTicketException extends RuntimeException {
    public NotFoundTicketException(long id) {
        super("Ticket with ID" + id + " was not found");
    }
}
