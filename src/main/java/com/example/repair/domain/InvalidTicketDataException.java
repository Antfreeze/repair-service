package com.example.repair.domain;

public class InvalidTicketDataException extends RuntimeException {

    public InvalidTicketDataException(String message) {
        super(message);
    }
}
