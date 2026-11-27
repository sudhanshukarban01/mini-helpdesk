package com.example.minihelpdesk.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.minihelpdesk.entity.CommentEntity;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    List<CommentEntity> findByTicket_IdOrderByIdAsc(Long ticketId);

    void deleteByTicket_Id(Long ticketId);
}
