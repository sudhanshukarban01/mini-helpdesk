package com.example.minihelpdesk.exception;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(Long id){
        super("Ticket not found with id: "+id);
    }
}
