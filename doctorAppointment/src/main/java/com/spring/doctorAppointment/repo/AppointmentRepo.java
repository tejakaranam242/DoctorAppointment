package com.spring.doctorAppointment.repo;

import com.spring.doctorAppointment.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepo extends JpaRepository<Appointment,Integer> {
    Optional<List<Appointment>> findByDoctor_DoctorIdAndSlotDate(Integer doctorId, LocalDate slotDate);
    Optional<List<Appointment>> findByPatient_PatientIdAndAppointmentStatus(Integer patientId, String appointmentStatus);
}
