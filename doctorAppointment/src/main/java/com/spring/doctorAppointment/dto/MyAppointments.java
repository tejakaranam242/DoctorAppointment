package com.spring.doctorAppointment.dto;

import lombok.Data;

@Data
public class MyAppointments {
    private Integer appointmentId;
    private String patientName;
    private String patientMail;
    private Integer appointmentTime;
}
