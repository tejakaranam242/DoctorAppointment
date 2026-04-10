package com.spring.doctorAppointment.repo;

import com.spring.doctorAppointment.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepo extends JpaRepository<Doctor,Integer> {
    Optional<List<Doctor>> findByIsAvailableTrue();

    List<Doctor> findBySpecializationAndAvailabilityModeAndIsAvailable(
            String specialization,
            String availabilityMode,
            boolean isAvailable
    );

    List<Doctor> findBySpecializationAndIsAvailable(String specialization, boolean isAvailable);

    Optional<Doctor> findByDoctorEmail(String email);
}

