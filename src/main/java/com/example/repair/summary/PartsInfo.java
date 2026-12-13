package com.example.repair.summary;

public class PartsInfo {

    private boolean available;
    private String details;

    public PartsInfo() {
    }

    public PartsInfo(boolean available, String details) {
        this.available = available;
        this.details = details;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
