package com.spring.doctorAppointment.service;

import com.spring.doctorAppointment.model.Doctor;
import com.spring.doctorAppointment.model.Patient;
import com.spring.doctorAppointment.repo.DoctorRepo;
import com.spring.doctorAppointment.repo.PatientRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private DoctorRepo doctorRepo;

    @Autowired
    private PatientRepo patientRepo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // Check Doctor
        Optional<Doctor> doctor = doctorRepo.findByDoctorEmail(email);
        if (doctor.isPresent()) {
            Doctor d = doctor.get();
            return User.builder()
                    .username(d.getDoctorEmail())
                    .password(d.getPassword())
                    .roles("DOCTOR")
                    .build();
        }

        // Check Patient
        Optional<Patient> patient = patientRepo.findByPatientEmail(email);
        if (patient.isPresent()) {
            Patient p = patient.get();
            return User.builder()
                    .username(p.getPatientEmail())
                    .password(p.getPassword())
                    .roles("PATIENT")
                    .build();
        }

        throw new UsernameNotFoundException("User not found");
    }
}