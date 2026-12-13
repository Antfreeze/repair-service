package com.example.repair.application;

import com.example.repair.domain.TicketStatus;

import java.util.Map;

public class WorkloadReport {

    private final Map<TicketStatus, Long> byStatus;
    private final long overdueCount;

    public WorkloadReport(Map<TicketStatus, Long> byStatus, long overdueCount) {
        this.byStatus = byStatus;
        this.overdueCount = overdueCount;
    }

    public Map<TicketStatus, Long> getByStatus() {
        return byStatus;
    }

    public long getOverdueCount() {
        return overdueCount;
    }
}
