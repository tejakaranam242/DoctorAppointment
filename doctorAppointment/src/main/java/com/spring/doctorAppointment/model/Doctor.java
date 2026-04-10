package com.spring.doctorAppointment.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.stereotype.Repository;

@Entity
@Data
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer doctorId;

    private String doctorName;

    @NotBlank(message = "Enter valid email")
    @Column(unique = true)
    private String doctorEmail;

    @NotBlank(message = "Enter password")
    private String password;

    private String availabilityMode;

    private String specialization;

    private boolean isAvailable=true;

    private Integer pricePerSlot;

    private String contactMode;
    private String role = "DOCTOR";

}
