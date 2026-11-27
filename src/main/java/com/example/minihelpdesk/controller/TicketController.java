package com.example.minihelpdesk.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.minihelpdesk.dto.CreateTicketRequest;
import com.example.minihelpdesk.dto.UpdateTicketRequest;
import com.example.minihelpdesk.model.Ticket;
import com.example.minihelpdesk.service.TicketService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<Ticket> create(@Valid @RequestBody CreateTicketRequest request) {
        Ticket createdTicket = ticketService.create(request);
        URI location = URI.create("/api/tickets/" + createdTicket.id());
        return ResponseEntity.created(location).body(createdTicket);
    }

    @GetMapping
    public List<Ticket> findAll() {
        return ticketService.findAll();
    }
    @GetMapping("/{id}")
    public Ticket findById(@PathVariable("id") Long id) {
        return ticketService.findById(id);
    }

    @PutMapping("/{id}")
    public Ticket update(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateTicketRequest request) {
        return ticketService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        ticketService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
