package com.example.repair.application;

import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.TicketStatus;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {

    private final TicketRepository ticketRepository;
    private final Clock clock;

    public ReportService(TicketRepository ticketRepository, Clock clock) {
        this.ticketRepository = ticketRepository;
        this.clock = clock;
    }

    public WorkloadReport buildWorkloadReport() {
        List<RepairTicket> tickets = ticketRepository.findAll();
        Instant now = clock.instant();

        Map<TicketStatus, Long> counts = tickets.stream()
                .collect(Collectors.groupingBy(RepairTicket::getStatus, Collectors.counting()));

        Map<TicketStatus, Long> byStatus = new EnumMap<>(TicketStatus.class);
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.put(status, counts.getOrDefault(status, 0L));
        }

        long overdueCount = tickets.stream()
                .filter(ticket -> ticket.isOverdue(now))
                .count();

        return new WorkloadReport(byStatus, overdueCount);
    }
}
