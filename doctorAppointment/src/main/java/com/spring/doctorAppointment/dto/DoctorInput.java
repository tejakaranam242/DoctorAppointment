package com.spring.doctorAppointment.dto;

import lombok.Data;

@Data
public class DoctorInput {
    private String doctorName;
    private String doctorEmail;
    private String password;
    private String availabilityMode;
    private String specialization;
    private Integer pricePerSlot;
    private String contactMode;
}
