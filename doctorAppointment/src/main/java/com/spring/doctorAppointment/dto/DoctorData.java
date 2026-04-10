package com.spring.doctorAppointment.dto;

import lombok.Data;

@Data
public class DoctorData {

    private Integer doctorId;
    private String doctorName;
    private String doctorEmail;
    private String availabilityMode;
    private String specialization;
    private Integer pricePerSlot;
    private String contactMode;
}
