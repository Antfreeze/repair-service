package com.example.repair.summary;

import com.example.repair.domain.TicketStatus;

public class SummaryResponse {

    private Long ticketId;
    private TicketStatus status;
    private PartsInfo parts;
    private String partsError;
    private DeliveryInfo delivery;
    private String deliveryError;

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public PartsInfo getParts() {
        return parts;
    }

    public void setParts(PartsInfo parts) {
        this.parts = parts;
    }

    public String getPartsError() {
        return partsError;
    }

    public void setPartsError(String partsError) {
        this.partsError = partsError;
    }

    public DeliveryInfo getDelivery() {
        return delivery;
    }

    public void setDelivery(DeliveryInfo delivery) {
        this.delivery = delivery;
    }

    public String getDeliveryError() {
        return deliveryError;
    }

    public void setDeliveryError(String deliveryError) {
        this.deliveryError = deliveryError;
    }
}
