package com.example.repair.application;

import com.example.repair.domain.InvalidTransitionException;
import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.TicketPriority;
import com.example.repair.domain.TicketStatus;

import java.time.Clock;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TicketService {

    private final TicketRepository ticketRepository;
    private final TechnicianRepository technicianRepository;
    private final Clock clock;
    private final Duration normalSla;
    private final Duration urgentSla;

    public TicketService(TicketRepository ticketRepository, TechnicianRepository technicianRepository,
                         Clock clock, Duration normalSla, Duration urgentSla) {
        this.ticketRepository = ticketRepository;
        this.technicianRepository = technicianRepository;
        this.clock = clock;
        this.normalSla = normalSla;
        this.urgentSla = urgentSla;
    }

    public RepairTicket create(String deviceName, String issueDescription, TicketPriority priority) {
        RepairTicket ticket = RepairTicket.create(deviceName, issueDescription, priority, clock.instant(), normalSla, urgentSla);
        return ticketRepository.save(ticket);
    }

    public RepairTicket getById(Long id) {
        return ticketRepository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }

    public List<RepairTicket> findAll(TicketStatus status, TicketPriority priority) {
        Comparator<RepairTicket> comparator = Comparator
                .comparingInt((RepairTicket ticket) -> ticket.getPriority() == TicketPriority.URGENT ? 0 : 1)
                .thenComparing(RepairTicket::getReceivedAt)
                .thenComparing(RepairTicket::getId);

        return ticketRepository.findAll().stream()
                .filter(ticket -> status == null || ticket.getStatus() == status)
                .filter(ticket -> priority == null || ticket.getPriority() == priority)
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    public RepairTicket changeStatus(Long id, TicketStatus targetStatus, Long technicianId, String resolution) {
        validateStatusRequest(targetStatus, technicianId, resolution);

        RepairTicket ticket = ticketRepository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));

        if (!ticket.isTransitionAllowedTo(targetStatus)) {
            throw new InvalidTransitionException(
                    "Transition from " + ticket.getStatus() + " to " + targetStatus + " is not allowed");
        }

        if (targetStatus == TicketStatus.IN_PROGRESS) {
            technicianRepository.findById(technicianId).orElseThrow(() -> new TechnicianNotFoundException(technicianId));
            boolean assigned = ticketRepository.tryAssignTechnician(id, technicianId);
            if (!assigned) {
                throw new InvalidTransitionException("Ticket " + id + " has already been assigned");
            }
            return ticketRepository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
        }

        if (targetStatus == TicketStatus.READY) {
            ticket.markReady(resolution);
            return ticketRepository.save(ticket);
        }

        ticket.issue();
        return ticketRepository.save(ticket);
    }

    private void validateStatusRequest(TicketStatus targetStatus, Long technicianId, String resolution) {
        if (targetStatus == null) {
            throw new InvalidRequestException("status is required");
        }
        if (targetStatus == TicketStatus.IN_PROGRESS && technicianId == null) {
            throw new InvalidRequestException("technicianId is required for IN_PROGRESS");
        }
        if (targetStatus == TicketStatus.READY && (resolution == null || resolution.isBlank())) {
            throw new InvalidRequestException("resolution is required for READY");
        }
    }
}
