package com.example.repair.domain;

import java.time.Duration;
import java.time.Instant;

public class RepairTicket {

    private Long id;
    private String deviceName;
    private String issueDescription;
    private TicketPriority priority;
    private TicketStatus status;
    private Instant receivedAt;
    private Instant dueAt;
    private Long technicianId;
    private String resolution;

    private RepairTicket() {
    }

    public static RepairTicket create(String deviceName, String issueDescription, TicketPriority priority,
                                      Instant receivedAt, Duration normalSla, Duration urgentSla) {
        if (deviceName == null || deviceName.isBlank()) {
            throw new InvalidTicketDataException("deviceName must not be blank");
        }
        if (issueDescription == null || issueDescription.isBlank()) {
            throw new InvalidTicketDataException("issueDescription must not be blank");
        }
        TicketPriority actualPriority = priority == null ? TicketPriority.NORMAL : priority;
        RepairTicket ticket = new RepairTicket();
        ticket.deviceName = deviceName;
        ticket.issueDescription = issueDescription;
        ticket.priority = actualPriority;
        ticket.status = TicketStatus.RECEIVED;
        ticket.receivedAt = receivedAt;
        ticket.dueAt = TicketRules.calculateDueAt(receivedAt, actualPriority, normalSla, urgentSla);
        return ticket;
    }

    public void startRepair(Long technicianId) {
        TicketRules.checkTransition(status, TicketStatus.IN_PROGRESS);
        if (technicianId == null) {
            throw new InvalidTransitionException("technicianId is required to start repair");
        }
        this.technicianId = technicianId;
        this.status = TicketStatus.IN_PROGRESS;
    }

    public void markReady(String resolution) {
        TicketRules.checkTransition(status, TicketStatus.READY);
        if (resolution == null || resolution.isBlank()) {
            throw new InvalidTicketDataException("resolution must not be blank");
        }
        this.resolution = resolution;
        this.status = TicketStatus.READY;
    }

    public void issue() {
        TicketRules.checkTransition(status, TicketStatus.ISSUED);
        this.status = TicketStatus.ISSUED;
    }

    public boolean isTransitionAllowedTo(TicketStatus target) {
        return TicketRules.isTransitionAllowed(status, target);
    }

    public boolean isOverdue(Instant now) {
        return TicketRules.isOverdue(this, now);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Instant receivedAt) {
        this.receivedAt = receivedAt;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public void setDueAt(Instant dueAt) {
        this.dueAt = dueAt;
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
