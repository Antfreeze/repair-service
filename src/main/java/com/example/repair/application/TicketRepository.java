package com.example.repair.application;

import com.example.repair.domain.RepairTicket;

import java.util.List;
import java.util.Optional;

public interface TicketRepository {

    RepairTicket save(RepairTicket ticket);

    Optional<RepairTicket> findById(Long id);

    List<RepairTicket> findAll();

    boolean tryAssignTechnician(Long ticketId, Long technicianId);
}
