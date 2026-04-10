package com.spring.doctorAppointment.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Data
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer patientId;

    private String patientName;

    @NotNull(message = "Enter Mail")
    @Column(unique = true)
    private String patientEmail;

    private String password;
    private String role = "PATIENT";
}
