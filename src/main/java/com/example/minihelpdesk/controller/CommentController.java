package com.example.minihelpdesk.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.minihelpdesk.dto.CommentResponse;
import com.example.minihelpdesk.dto.CreateCommentRequest;
import com.example.minihelpdesk.service.CommentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<CommentResponse> create(
            @PathVariable("ticketId") Long ticketId,
            @Valid @RequestBody CreateCommentRequest request) {

        CommentResponse response = commentService.create(ticketId, request);

        URI location = URI.create(
                "/api/tickets/" + ticketId + "/comments"
        );

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<CommentResponse> findAll(
            @PathVariable("ticketId") Long ticketId) {

        return commentService.findAllByTicketId(ticketId);
    }
}
