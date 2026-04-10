package com.spring.doctorAppointment.controller;

import com.spring.doctorAppointment.dto.*;
import com.spring.doctorAppointment.service.PatientService;
import com.spring.doctorAppointment.model.Doctor;
import com.spring.doctorAppointment.model.Patient;
import com.spring.doctorAppointment.repo.DoctorRepo;
import com.spring.doctorAppointment.repo.PatientRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

@RestController
public class PatientController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorRepo doctorRepo;

    @Autowired
    private PatientRepo patientRepo;


    @PostMapping("/addSlot")
    public ResponseEntity<?> addSlot(@RequestBody SlotAddRequest slotAddRequest) {
        patientService.addSlot(slotAddRequest);
        return ResponseEntity.ok().body("Slot added successfully");
    }

    @GetMapping("/getSlots")
    public ResponseEntity<?> getSlotsForDay(@RequestParam LocalDate day,@RequestParam Integer doctorId){
        List<Integer> bookedSlots = patientService.getSlotsForDay(day,doctorId);
        return ResponseEntity.ok().body(bookedSlots);
    }

    @RequestMapping(value = "/searchFilter", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<?> searchFilter(
            @RequestBody(required = false) FilterRequest filterRequest,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String mode,
            @RequestParam(required = false, defaultValue = "true") boolean isAvailable
    ) {
        if (filterRequest == null) {
            filterRequest = new FilterRequest();
        }
        if (specialization != null) {
            filterRequest.setSpecialization(specialization);
        }
        if (mode != null) {
            filterRequest.setMode(mode);
        }
        filterRequest.setAvailable(isAvailable);

        if (filterRequest.getSpecialization() == null || filterRequest.getSpecialization().equals("")) {
            return ResponseEntity.ok().body(patientService.getAllDoctors());
        }
        List<DoctorData> doctors = patientService.searchFilter(filterRequest);
        return ResponseEntity.ok().body(doctors);
    }

    @GetMapping("/getAllDoctors")
    public ResponseEntity<List<DoctorData>> getAllDoctors(){
        return ResponseEntity.ok().body(patientService.getAllDoctors());
    }

    @GetMapping("/myBookings/{id}")
    public ResponseEntity<?> getMyBookings(@PathVariable Integer id){

        List<PatientBooking> result = patientService.getMyBookings(id);
        if(result.size()==0)
            return ResponseEntity.ok().body("No bookings available at present");
        else
            return ResponseEntity.ok().body(patientService.getMyBookings(id));
    }



    @DeleteMapping("/cancelSlot/{id}")
    public ResponseEntity<?> cancelSlot(@PathVariable Integer id){
        return ResponseEntity.ok().body(patientService.deleteAppointment(id));
    }

    @PostMapping("auth/addPatient")
    public ResponseEntity<String> addPatient(@RequestBody PatientData patientData){
        return ResponseEntity.ok().body(patientService.addPatient(patientData));
    }

    @PostMapping("auth/addDoctor")
    public ResponseEntity<String> addDoctor(@RequestBody DoctorInput doctorInput){
        return ResponseEntity.ok().body(patientService.addDoctor(doctorInput));
    }


    @PostMapping("auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");

        // Check Doctor
        Optional<Doctor> doctor = doctorRepo.findByDoctorEmail(email);
        if (doctor.isPresent() && doctor.get().getPassword().equals(password)) {
            Map<String, Object> response = new HashMap<>();
            response.put("role", "DOCTOR");
            response.put("id", doctor.get().getDoctorId());
            response.put("name", doctor.get().getDoctorName());
            return ResponseEntity.ok(response);
        }

        // Check Patient
        Optional<Patient> patient = patientRepo.findByPatientEmail(email);
        if (patient.isPresent() && patient.get().getPassword().equals(password)) {
            Map<String, Object> response = new HashMap<>();
            response.put("role", "PATIENT");
            response.put("id", patient.get().getPatientId());
            response.put("name", patient.get().getPatientName());
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(401).body("Invalid credentials");
    }

    @PutMapping("/noShow/{id}")
    public ResponseEntity<String> changeStatus(@RequestParam String status, @PathVariable Integer id){
        patientService.changeStatus(status,id);
        return ResponseEntity.ok().body("Successfully Updated the status");
    }


    @GetMapping("/myAppointments/{id}")
    public ResponseEntity<List<MyAppointments>> getMyAppointments(@PathVariable Integer id){
        return ResponseEntity.ok().body(patientService.getMyAppointments(id));
    }
}
