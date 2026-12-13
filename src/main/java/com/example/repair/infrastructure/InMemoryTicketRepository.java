package com.example.repair.infrastructure;

import com.example.repair.application.TicketRepository;
import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.TicketStatus;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryTicketRepository implements TicketRepository {

    private final Map<Long, RepairTicket> tickets = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public RepairTicket save(RepairTicket ticket) {
        if (ticket.getId() == null) {
            ticket.setId(sequence.incrementAndGet());
        }
        tickets.put(ticket.getId(), ticket);
        return ticket;
    }

    @Override
    public Optional<RepairTicket> findById(Long id) {
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public List<RepairTicket> findAll() {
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
