package com.example.repair.web;

import com.example.repair.domain.TicketPriority;
import jakarta.validation.constraints.NotBlank;

public class CreateTicketRequest {

    @NotBlank
    private String deviceName;

    @NotBlank
    private String issueDescription;

    private TicketPriority priority;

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
}
