package com.example.minihelpdesk.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.minihelpdesk.entity.TicketEntity;

public interface TicketRepository extends JpaRepository<TicketEntity, Long> {

}
