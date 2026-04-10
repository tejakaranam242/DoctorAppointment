package com.spring.doctorAppointment.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class SlotAddRequest {
    private Integer doctorId;
    private Integer patientId;
    private LocalDate slotDate;
    private Integer slotNumber;
}
