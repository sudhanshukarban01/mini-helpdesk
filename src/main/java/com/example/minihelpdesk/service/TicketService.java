package com.example.minihelpdesk.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.minihelpdesk.dto.CreateTicketRequest;
import com.example.minihelpdesk.dto.UpdateTicketRequest;
import com.example.minihelpdesk.entity.TicketEntity;
import com.example.minihelpdesk.exception.TicketNotFoundException;
import com.example.minihelpdesk.model.Ticket;
import com.example.minihelpdesk.repository.TicketRepository;
import com.example.minihelpdesk.repository.CommentRepository;

@Service
@Transactional(readOnly = true)
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;

    public TicketService(
            TicketRepository ticketRepository,
            CommentRepository commentRepository) {

        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional
    public Ticket create(CreateTicketRequest request) {
        TicketEntity entity = new TicketEntity(
                request.title(),
                request.description());

        TicketEntity savedEntity = ticketRepository.save(entity);

        return toResponse(savedEntity);
    }

    public List<Ticket> findAll() {
        return ticketRepository.findAll(Sort.by("id").ascending())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Ticket findById(Long id) {
        return toResponse(getTicketOrThrow(id));
    }

    @Transactional
    public Ticket update(Long id, UpdateTicketRequest request) {
        TicketEntity entity = getTicketOrThrow(id);

        entity.update(
                request.title(),
                request.description(),
                request.status());

        return toResponse(entity);
    }

    @Transactional
    public void delete(Long id) {
        TicketEntity entity = getTicketOrThrow(id);

        commentRepository.deleteByTicket_Id(id);
        ticketRepository.delete(entity);
    }

    private TicketEntity getTicketOrThrow(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }

    private Ticket toResponse(TicketEntity entity) {
        return new Ticket(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getCreatedAt());
    }
}
