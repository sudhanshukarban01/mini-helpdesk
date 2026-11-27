


package com.example.minihelpdesk.model;

import  java.time.Instant;

public record Ticket (
    Long id,
    String title,
    String description,
    TicketStatus status,
    Instant createdAt
){

}
// use record otherwise we have to write class, contructor
// get method of variable manully
