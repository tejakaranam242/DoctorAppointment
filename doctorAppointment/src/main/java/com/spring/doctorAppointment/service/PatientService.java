package com.spring.doctorAppointment.service;

import com.spring.doctorAppointment.dto.*;
import com.spring.doctorAppointment.exception.*;
import com.spring.doctorAppointment.model.Appointment;
import com.spring.doctorAppointment.model.Doctor;
import com.spring.doctorAppointment.model.Patient;
import com.spring.doctorAppointment.repo.AppointmentRepo;
import com.spring.doctorAppointment.repo.DoctorRepo;
import com.spring.doctorAppointment.repo.PatientRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PatientService {

    @Autowired
    private PatientRepo patientRepo;

    @Autowired
    private DoctorRepo doctorRepo;

    @Autowired
    private AppointmentRepo appointmentRepo;

    @Autowired
    private EmailService emailService;

    public List<Integer> getSlotsForDay(LocalDate day, Integer doctorId) {
        if(day.isEqual(null))
        {
            throw new InvalidDayException("Please select valid day");
        }

        List<Appointment> appointmentDetails =
                appointmentRepo.findByDoctor_DoctorIdAndSlotDate(doctorId, day).orElse(null);
        if(appointmentDetails.size()==0){
            return new ArrayList<>();
        }

        List<Integer> slots = new ArrayList<>();

        for (Appointment appointment : appointmentDetails) {
            slots.add(appointment.getSlotNumber());
        }

        return slots;
    }

    public void addSlot(SlotAddRequest slotAddRequest1) {

        if(slotAddRequest1.equals(null)){
            throw new InvalidAddingException("Please provide full details for adding the slot details");
        }

        Appointment appointment = new Appointment();
        Doctor doctor= doctorRepo.findById(slotAddRequest1.getDoctorId())
                .orElseThrow(()->new DoctorNotFoundException("Doctor Not Found"));
        Patient patient=patientRepo.findById(slotAddRequest1.getPatientId())
                .orElseThrow(()->new PatientNotFoundException("Doctor Not Found"));
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setSlotDate(slotAddRequest1.getSlotDate());
        appointment.setSlotNumber(slotAddRequest1.getSlotNumber());
        appointment.setAppointmentStatus("Booked");
        try {
            appointmentRepo.save(appointment);

            // Send confirmation email to patient
            String patientEmailBody = "Your appointment has been booked successfully!\n\n" +
                    "Doctor: " + doctor.getDoctorName() + "\n" +
                    "Specialization: " + doctor.getSpecialization() + "\n" +
                    "Date: " + slotAddRequest1.getSlotDate() + "\n" +
                    "Slot: " + slotAddRequest1.getSlotNumber() + ":00\n" +
                    "Mode: " + doctor.getAvailabilityMode() + "\n" +
                    "Doctor Contact: " + doctor.getDoctorEmail();
            emailService.sendSimpleMail(patient.getPatientEmail(), "Appointment Booked", patientEmailBody);

            // Send confirmation email to doctor
            String doctorEmailBody = "A new appointment has been booked!\n\n" +
                    "Patient: " + patient.getPatientName() + "\n" +
                    "Patient Email: " + patient.getPatientEmail() + "\n" +
                    "Date: " + slotAddRequest1.getSlotDate() + "\n" +
                    "Slot: " + slotAddRequest1.getSlotNumber() + ":00";
            emailService.sendSimpleMail(doctor.getDoctorEmail(), "New Appointment Scheduled", doctorEmailBody);
        }
        catch (Exception e){
            throw new SomethingWentWrongException("Something went wrong");
        }
    }

    public List<DoctorData> getAllDoctors() {
        List<Doctor> doctors=doctorRepo.findByIsAvailableTrue().get();
        List<DoctorData> doctorData=new ArrayList<>();
        for (Doctor doctor : doctors) {
            DoctorData doctorData1=new DoctorData();
            doctorData1.setDoctorId(doctor.getDoctorId());
            doctorData1.setDoctorName(doctor.getDoctorName());
            doctorData1.setDoctorEmail(doctor.getDoctorEmail());
            doctorData1.setAvailabilityMode(doctor.getAvailabilityMode());
            doctorData1.setSpecialization( doctor.getSpecialization());
            doctorData1.setPricePerSlot( doctor.getPricePerSlot());
            doctorData1.setContactMode(doctor.getContactMode());
            doctorData.add(doctorData1);
        }
        return doctorData;
    }

    public List<DoctorData> searchFilter(FilterRequest filterRequest) {

        String specialization = filterRequest.getSpecialization();
        String mode = filterRequest.getMode();
        boolean isAvailable = filterRequest.isAvailable();

        if (specialization == null || specialization.isEmpty()) {
            return getAllDoctors();
        }

        List<Doctor> doctors;
        if (mode == null || mode.isEmpty() || mode.equalsIgnoreCase("All")) {
            doctors = doctorRepo.findBySpecializationAndIsAvailable(specialization, isAvailable);
        } else {
            doctors = doctorRepo.findBySpecializationAndAvailabilityModeAndIsAvailable(
                    specialization, mode, isAvailable
            );
        }

        List<DoctorData> result = new ArrayList<>();

        for (Doctor doctor : doctors) {
            DoctorData dto = new DoctorData();

            dto.setDoctorId(doctor.getDoctorId());
            dto.setDoctorName(doctor.getDoctorName());
            dto.setDoctorEmail(doctor.getDoctorEmail());
            dto.setAvailabilityMode(doctor.getAvailabilityMode());
            dto.setSpecialization(doctor.getSpecialization());
            dto.setPricePerSlot(doctor.getPricePerSlot());
            dto.setContactMode(doctor.getContactMode());

            result.add(dto);
        }

        return result;
    }

    public List<PatientBooking> getMyBookings(Integer id) {
        if(id==null)
        {
            throw new PatientNotFoundException("Patient Not Found");
        }
        List<Appointment> appointments = appointmentRepo.findByPatient_PatientIdAndAppointmentStatus(id,"Booked").get();
        List<PatientBooking> result = new ArrayList<>();
        for (Appointment appointment : appointments) {
            PatientBooking patientBooking = new PatientBooking();
            patientBooking.setDoctorId(appointment.getDoctor().getDoctorId());
            patientBooking.setSlotDate(appointment.getSlotDate());
            patientBooking.setSlotNumber(appointment.getSlotNumber());

            Doctor doctor = doctorRepo.findById(appointment.getDoctor().getDoctorId()).get();
            patientBooking.setAppointmentMode(doctor.getAvailabilityMode());
            patientBooking.setContactMode(doctor.getContactMode());
            patientBooking.setDoctorEmail(doctor.getDoctorEmail());
            patientBooking.setAppointmentId(appointment.getApppointmentId());
            result.add(patientBooking);
        }

        return result;

    }

    public String deleteAppointment(Integer id) {
        appointmentRepo.deleteById(id);
        return "Succesfully cancelled";
    }

    public String addPatient(PatientData patientData) {
        Patient patient=new Patient();
        patient.setPatientName(patientData.getPatientName());
        patient.setPatientEmail(patientData.getPatientEmail());
        patient.setPassword(patientData.getPassword());
        try {
            patientRepo.save(patient);
            
            // Send welcome email to patient
            String emailBody = "Welcome to Doctor Appointment System!\n\n" +
                    "Dear " + patientData.getPatientName() + ",\n\n" +
                    "Your account has been created successfully.\n" +
                    "You can now login and book appointments with doctors.\n\n" +
                    "Email: " + patientData.getPatientEmail() + "\n" +
                    "Password: (As you set during registration)\n\n" +
                    "Thank you for registering!";
            emailService.sendSimpleMail(patientData.getPatientEmail(), "Welcome to Doctor Appointment System", emailBody);
        }
        catch(Exception e){
            throw new SomethingWentWrongException("Something went wrong");
        }
        return "Patient Registered successfully";
    }


    public String addDoctor(DoctorInput doctorInput) {

        Doctor doctor=new Doctor();
        doctor.setDoctorName(doctorInput.getDoctorName());
        doctor.setDoctorEmail(doctorInput.getDoctorEmail());
        doctor.setPassword(doctorInput.getPassword());
        doctor.setAvailabilityMode(doctorInput.getAvailabilityMode());
        doctor.setContactMode(doctorInput.getContactMode());
        doctor.setAvailable(true);
        doctor.setSpecialization(doctorInput.getSpecialization());
        doctor.setPricePerSlot(doctorInput.getPricePerSlot());
        try {
            doctorRepo.save(doctor);
            
            // Send welcome email to doctor
            String emailBody = "Welcome to Doctor Appointment System!\n\n" +
                    "Dear Dr. " + doctorInput.getDoctorName() + ",\n\n" +
                    "Your doctor account has been created successfully.\n\n" +
                    "Account Details:\n" +
                    "Specialization: " + doctorInput.getSpecialization() + "\n" +
                    "Availability Mode: " + doctorInput.getAvailabilityMode() + "\n" +
                    "Contact Mode: " + doctorInput.getContactMode() + "\n" +
                    "Price Per Slot: ₹" + doctorInput.getPricePerSlot() + "\n\n" +
                    "You can now login and manage your appointments.\n\n" +
                    "Thank you for registering!";
            emailService.sendSimpleMail(doctorInput.getDoctorEmail(), "Welcome to Doctor Appointment System", emailBody);
        } catch (Exception e){
            throw new SomethingWentWrongException("Something went wrong");
        }
        return "Succcessfully registered";
    }


    public void changeStatus(String status,Integer id) {
        Appointment appointment = appointmentRepo.findById(id).orElseThrow(()->new NoSuchAppointmentException("No such appointment found"));
        appointment.setAppointmentStatus(status);
        try {
            appointmentRepo.save(appointment);
        } catch (Exception e){
            throw new SomethingWentWrongException("Something went wrong");
        }
    }

    public List<MyAppointments> getMyAppointments(Integer doctorId) {
        List<Appointment> appointments =
                appointmentRepo.findByDoctor_DoctorIdAndSlotDate(doctorId, LocalDate.now()).get();

        List<MyAppointments> result = new ArrayList<>();

        for (Appointment appointment : appointments) {

            MyAppointments myAppointments = new MyAppointments();

            // Set patient name
            myAppointments.setPatientName(
                    appointment.getPatient().getPatientName()
            );

            Patient patient = patientRepo.findById(appointment.getPatient().getPatientId()).get();

            // Set other useful fields
            myAppointments.setPatientMail(patient.getPatientEmail());
            myAppointments.setAppointmentTime(appointment.getSlotNumber());
            myAppointments.setAppointmentId(appointment.getApppointmentId());

            result.add(myAppointments);
        }

        return result;
    }
}
