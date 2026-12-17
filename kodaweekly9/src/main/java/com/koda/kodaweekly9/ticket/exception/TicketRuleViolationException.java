package com.koda.kodaweekly9.ticket.exception;

public class TicketRuleViolationException extends RuntimeException {
    public TicketRuleViolationException(String message){
        super(message);
    }
}
