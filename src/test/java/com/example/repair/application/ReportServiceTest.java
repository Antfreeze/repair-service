package com.example.repair.application;

import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.TicketPriority;
import com.example.repair.domain.TicketStatus;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-10T10:00:00Z");

    @Test
    void reportContainsAllStatusesWithZeroValues() {
        FakeTicketRepository repository = new FakeTicketRepository();
        ReportService service = new ReportService(repository, Clock.fixed(NOW, ZoneOffset.UTC));

        WorkloadReport report = service.buildWorkloadReport();

        assertEquals(4, report.getByStatus().size());
        assertEquals(0L, report.getByStatus().get(TicketStatus.RECEIVED));
        assertEquals(0L, report.getByStatus().get(TicketStatus.IN_PROGRESS));
        assertEquals(0L, report.getByStatus().get(TicketStatus.READY));
        assertEquals(0L, report.getByStatus().get(TicketStatus.ISSUED));
        assertEquals(0L, report.getOverdueCount());
    }

    @Test
    void reportCountsStatusesAndOverdueTickets() {
        FakeTicketRepository repository = new FakeTicketRepository();
        RepairTicket overdue = RepairTicket.create("Phone", "Broken", TicketPriority.NORMAL,
                NOW.minus(Duration.ofHours(49)), Duration.ofHours(48), Duration.ofHours(8));
        repository.save(overdue);

        RepairTicket ready = RepairTicket.create("Laptop", "Broken", TicketPriority.NORMAL,
                NOW.minus(Duration.ofHours(60)), Duration.ofHours(48), Duration.ofHours(8));
        ready.startRepair(1L);
        ready.markReady("Fixed");
        repository.save(ready);

        ReportService service = new ReportService(repository, Clock.fixed(NOW, ZoneOffset.UTC));
        WorkloadReport report = service.buildWorkloadReport();

        assertEquals(1L, report.getByStatus().get(TicketStatus.RECEIVED));
        assertEquals(0L, report.getByStatus().get(TicketStatus.IN_PROGRESS));
        assertEquals(1L, report.getByStatus().get(TicketStatus.READY));
        assertEquals(0L, report.getByStatus().get(TicketStatus.ISSUED));
        assertEquals(1L, report.getOverdueCount());
    }
}
