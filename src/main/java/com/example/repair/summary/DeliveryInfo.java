package com.example.repair.summary;

public class DeliveryInfo {

    private int days;
    private String details;

    public DeliveryInfo() {
    }

    public DeliveryInfo(int days, String details) {
        this.days = days;
        this.details = details;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
