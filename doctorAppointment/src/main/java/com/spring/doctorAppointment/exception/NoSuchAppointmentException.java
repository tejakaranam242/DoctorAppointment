package com.spring.doctorAppointment.exception;

public class NoSuchAppointmentException extends RuntimeException {
    public NoSuchAppointmentException(String message) {
        super(message);
    }
}
