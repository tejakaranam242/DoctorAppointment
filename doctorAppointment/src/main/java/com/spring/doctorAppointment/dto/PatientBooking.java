package com.spring.doctorAppointment.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PatientBooking {

    private Integer appointmentId;
    private Integer doctorId;
    private String doctorEmail;
    private String appointmentMode;
    private String contactMode;
    private Integer slotNumber;
    private LocalDate slotDate;

}
