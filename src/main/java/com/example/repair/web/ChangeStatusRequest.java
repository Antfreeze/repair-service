package com.example.repair.web;

import com.example.repair.domain.TicketStatus;

public class ChangeStatusRequest {

    private TicketStatus status;
    private Long technicianId;
    private String resolution;

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public Long getTechnicianId() {
        return technicianId;
    }

    public void setTechnicianId(Long technicianId) {
        this.technicianId = technicianId;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }
}
