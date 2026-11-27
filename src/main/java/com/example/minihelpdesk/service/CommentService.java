package com.example.minihelpdesk.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.minihelpdesk.dto.CommentResponse;
import com.example.minihelpdesk.dto.CreateCommentRequest;
import com.example.minihelpdesk.entity.CommentEntity;
import com.example.minihelpdesk.entity.TicketEntity;
import com.example.minihelpdesk.exception.TicketNotFoundException;
import com.example.minihelpdesk.repository.CommentRepository;
import com.example.minihelpdesk.repository.TicketRepository;

@Service
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;

    public CommentService(
            CommentRepository commentRepository,
            TicketRepository ticketRepository) {

        this.commentRepository = commentRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public CommentResponse create(
            Long ticketId,
            CreateCommentRequest request) {

        TicketEntity ticket = getTicketOrThrow(ticketId);

        CommentEntity comment = new CommentEntity(
                request.body(),
                ticket
        );

        return toResponse(commentRepository.save(comment));
    }

    public List<CommentResponse> findAllByTicketId(Long ticketId) {
        getTicketOrThrow(ticketId);

        return commentRepository.findByTicket_IdOrderByIdAsc(ticketId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TicketEntity getTicketOrThrow(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
    }

    private CommentResponse toResponse(CommentEntity entity) {
        return new CommentResponse(
                entity.getId(),
                entity.getTicket().getId(),
                entity.getBody(),
                entity.getCreatedAt()
        );
    }
}
