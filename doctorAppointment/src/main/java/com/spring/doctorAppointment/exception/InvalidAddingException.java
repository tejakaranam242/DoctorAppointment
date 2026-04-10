package com.spring.doctorAppointment.exception;

public class InvalidAddingException extends RuntimeException {
    public InvalidAddingException(String message) {
        super(message);
    }
}
