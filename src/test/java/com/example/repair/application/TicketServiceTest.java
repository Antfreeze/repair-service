package com.example.repair.application;

import com.example.repair.domain.InvalidTransitionException;
import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.Technician;
import com.example.repair.domain.TicketPriority;
import com.example.repair.domain.TicketStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-10T10:00:00Z");

    private FakeTicketRepository ticketRepository;
    private FakeTechnicianRepository technicianRepository;
    private Technician firstTechnician;
    private Technician secondTechnician;
    private TicketService service;

    @BeforeEach
    void setUp() {
        ticketRepository = new FakeTicketRepository();
        technicianRepository = new FakeTechnicianRepository();
        firstTechnician = technicianRepository.save(new Technician(null, "Ivan"));
        secondTechnician = technicianRepository.save(new Technician(null, "Anna"));
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        service = new TicketService(ticketRepository, technicianRepository, clock,
                Duration.ofHours(48), Duration.ofHours(8));
    }

    @Test
    void calculatesNormalAndUrgentDueDates() {
        RepairTicket normal = service.create("Phone", "Broken screen", null);
        RepairTicket urgent = service.create("Laptop", "Does not start", TicketPriority.URGENT);

        assertEquals(TicketPriority.NORMAL, normal.getPriority());
        assertEquals(NOW.plus(Duration.ofHours(48)), normal.getDueAt());
        assertEquals(NOW.plus(Duration.ofHours(8)), urgent.getDueAt());
    }

    @Test
    void overdueStartsStrictlyAfterDueDate() {
        RepairTicket ticket = service.create("Phone", "Broken screen", TicketPriority.NORMAL);

        assertFalse(ticket.isOverdue(NOW.plus(Duration.ofHours(48))));
        assertTrue(ticket.isOverdue(NOW.plus(Duration.ofHours(48)).plusMillis(1)));
    }

    @Test
    void readyTicketIsNotOverdue() {
        RepairTicket ticket = service.create("Phone", "Broken screen", TicketPriority.NORMAL);
        service.changeStatus(ticket.getId(), TicketStatus.IN_PROGRESS, firstTechnician.getId(), null);
        service.changeStatus(ticket.getId(), TicketStatus.READY, null, "Screen replaced");

        assertFalse(ticket.isOverdue(NOW.plus(Duration.ofHours(100))));
    }

    @Test
    void completesFullTicketCycle() {
        RepairTicket ticket = service.create("Phone", "Broken screen", TicketPriority.URGENT);

        RepairTicket inProgress = service.changeStatus(ticket.getId(), TicketStatus.IN_PROGRESS, firstTechnician.getId(), null);
        assertEquals(TicketStatus.IN_PROGRESS, inProgress.getStatus());
        assertEquals(firstTechnician.getId(), inProgress.getTechnicianId());

        RepairTicket ready = service.changeStatus(ticket.getId(), TicketStatus.READY, null, "Screen replaced");
        assertEquals(TicketStatus.READY, ready.getStatus());
        assertEquals("Screen replaced", ready.getResolution());
        assertEquals(firstTechnician.getId(), ready.getTechnicianId());

        RepairTicket issued = service.changeStatus(ticket.getId(), TicketStatus.ISSUED, null, null);
        assertEquals(TicketStatus.ISSUED, issued.getStatus());
        assertEquals("Screen replaced", issued.getResolution());
    }

    @Test
    void rejectsForbiddenTransitions() {
        RepairTicket ticket = service.create("Phone", "Broken screen", TicketPriority.NORMAL);

        assertThrows(InvalidTransitionException.class,
                () -> service.changeStatus(ticket.getId(), TicketStatus.READY, null, "Fixed"));
        assertThrows(InvalidTransitionException.class,
                () -> service.changeStatus(ticket.getId(), TicketStatus.ISSUED, null, null));
    }

    @Test
    void rejectsRepeatedTransition() {
        RepairTicket ticket = service.create("Phone", "Broken screen", TicketPriority.NORMAL);
        service.changeStatus(ticket.getId(), TicketStatus.IN_PROGRESS, firstTechnician.getId(), null);

        assertThrows(InvalidTransitionException.class,
                () -> service.changeStatus(ticket.getId(), TicketStatus.IN_PROGRESS, secondTechnician.getId(), null));
    }

    @Test
    void combinesStatusAndPriorityFilters() {
        RepairTicket normal = service.create("Normal device", "Problem", TicketPriority.NORMAL);
        RepairTicket urgentInProgress = service.create("Urgent device", "Problem", TicketPriority.URGENT);
        service.changeStatus(urgentInProgress.getId(), TicketStatus.IN_PROGRESS, firstTechnician.getId(), null);
        RepairTicket urgentReady = service.create("Another urgent device", "Problem", TicketPriority.URGENT);
        service.changeStatus(urgentReady.getId(), TicketStatus.IN_PROGRESS, secondTechnician.getId(), null);
        service.changeStatus(urgentReady.getId(), TicketStatus.READY, null, "Fixed");

        List<RepairTicket> inProgressAndUrgent = service.findAll(TicketStatus.IN_PROGRESS, TicketPriority.URGENT);
        assertEquals(1, inProgressAndUrgent.size());
        assertEquals(urgentInProgress.getId(), inProgressAndUrgent.get(0).getId());

        List<RepairTicket> receivedAndNormal = service.findAll(TicketStatus.RECEIVED, TicketPriority.NORMAL);
        assertEquals(1, receivedAndNormal.size());
        assertEquals(normal.getId(), receivedAndNormal.get(0).getId());

        List<RepairTicket> all = service.findAll(null, null);
        assertEquals(3, all.size());
        assertEquals(urgentInProgress.getId(), all.get(0).getId());
        assertEquals(urgentReady.getId(), all.get(1).getId());
        assertEquals(normal.getId(), all.get(2).getId());
    }
}
