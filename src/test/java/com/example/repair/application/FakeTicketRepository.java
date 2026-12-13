package com.example.repair.application;

import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.TicketStatus;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FakeTicketRepository implements TicketRepository {

    private final Map<Long, RepairTicket> tickets = new LinkedHashMap<>();
    private long nextId = 0;

    @Override
    public synchronized RepairTicket save(RepairTicket ticket) {
        if (ticket.getId() == null) {
            nextId = nextId + 1;
            ticket.setId(nextId);
        }
        tickets.put(ticket.getId(), ticket);
        return ticket;
    }

    @Override
    public synchronized Optional<RepairTicket> findById(Long id) {
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public synchronized List<RepairTicket> findAll() {
        return new ArrayList<>(tickets.values());
    }

    @Override
    public synchronized boolean tryAssignTechnician(Long ticketId, Long technicianId) {
        RepairTicket ticket = tickets.get(ticketId);
        if (ticket == null || ticket.getStatus() != TicketStatus.RECEIVED) {
            return false;
        }
        ticket.startRepair(technicianId);
        return true;
    }
}
