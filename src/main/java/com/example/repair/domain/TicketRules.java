package com.example.repair.domain;

import java.time.Duration;
import java.time.Instant;

public final class TicketRules {

    private TicketRules() {
    }

    public static Instant calculateDueAt(Instant receivedAt, TicketPriority priority, Duration normalSla, Duration urgentSla) {
        Duration sla = priority == TicketPriority.URGENT ? urgentSla : normalSla;
        return receivedAt.plus(sla);
    }

    public static boolean isTransitionAllowed(TicketStatus from, TicketStatus to) {
        if (from == TicketStatus.RECEIVED && to == TicketStatus.IN_PROGRESS) {
            return true;
        }
        if (from == TicketStatus.IN_PROGRESS && to == TicketStatus.READY) {
            return true;
        }
        return from == TicketStatus.READY && to == TicketStatus.ISSUED;
    }

    public static void checkTransition(TicketStatus from, TicketStatus to) {
        if (!isTransitionAllowed(from, to)) {
            throw new InvalidTransitionException("Transition from " + from + " to " + to + " is not allowed");
        }
    }

    public static boolean isOverdue(RepairTicket ticket, Instant now) {
        if (ticket.getStatus() != TicketStatus.RECEIVED && ticket.getStatus() != TicketStatus.IN_PROGRESS) {
            return false;
        }
        return now.isAfter(ticket.getDueAt());
    }
}
