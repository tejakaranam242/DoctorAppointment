package com.spring.doctorAppointment.dto;

import lombok.Data;

@Data
public class FilterRequest {
    private String specialization;
    private String mode;
    private boolean isAvailable;
}
