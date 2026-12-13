package com.example.repair.application;

public class TechnicianNotFoundException extends RuntimeException {

    public TechnicianNotFoundException(Long id) {
        super("Technician " + id + " was not found");
    }
}
