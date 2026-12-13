package com.example.repair.web;

import com.example.repair.domain.TicketStatus;

import java.util.Map;

public class WorkloadReportDto {

    private Map<TicketStatus, Long> byStatus;
    private long overdueCount;

    public Map<TicketStatus, Long> getByStatus() {
        return byStatus;
    }

    public void setByStatus(Map<TicketStatus, Long> byStatus) {
        this.byStatus = byStatus;
    }

    public long getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(long overdueCount) {
        this.overdueCount = overdueCount;
    }
}
