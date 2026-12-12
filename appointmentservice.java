
package com.example.smartclinic.service;

import com.example.smartclinic.model.Appointment;
import com.example.smartclinic.model.Doctor;
import com.example.smartclinic.model.Patient;
import com.example.smartclinic.repository.AppointmentRepository;
import com.example.smartclinic.repository.DoctorRepository;
import com.example.smartclinic.repository.PatientRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository) {

        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // Get all appointments
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // Get appointment by ID
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));
    }

    // Book a new appointment
    public Appointment bookAppointment(
            Long doctorId,
            Long patientId,
            LocalDateTime appointmentTime,
            Integer duration) {

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found"));

        if (appointmentTime == null || duration == null || duration <= 0) {
            throw new IllegalArgumentException(
                    "Valid appointment time and duration are required");
        }

        if (!appointmentTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Appointment must be in the future");
        }

        LocalDateTime endTime = appointmentTime.plusMinutes(duration);

        // Check for overlapping appointments with the doctor
        List<Appointment> doctorAppointments =
                appointmentRepository.findByDoctorId(doctorId);

        boolean doctorUnavailable = doctorAppointments.stream()
                .anyMatch(existing ->
                        appointmentTime.isBefore(existing.getEndTime())
                        && endTime.isAfter(existing.getAppointmentTime()));

        if (doctorUnavailable) {
            throw new IllegalArgumentException(
                    "Doctor already has an appointment during this time");
        }

        Appointment appointment = new Appointment(
                doctor, patient, appointmentTime, duration);

        return appointmentRepository.save(appointment);
    }

    // Cancel appointment
    public void cancelAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new RuntimeException("Appointment not found");
        }

        appointmentRepository.deleteById(id);
    }
}
