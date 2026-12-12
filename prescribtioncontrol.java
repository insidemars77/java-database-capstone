
package com.example.smartclinic.controller;

import com.example.smartclinic.model.Prescription;
import com.example.smartclinic.repository.PrescriptionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionRepository prescriptionRepository;

    public PrescriptionController(
            PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    // Get all prescriptions
    @GetMapping
    public ResponseEntity<List<Prescription>> getAllPrescriptions() {
        return ResponseEntity.ok(prescriptionRepository.findAll());
    }

    // Get prescription by ID
    @GetMapping("/{id}")
    public ResponseEntity<Prescription> getPrescriptionById(
            @PathVariable String id) {

        return prescriptionRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get prescriptions by appointment ID
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<List<Prescription>> getByAppointmentId(
            @PathVariable String appointmentId) {

        return ResponseEntity.ok(
                prescriptionRepository.findByAppointmentId(appointmentId));
    }

    // Create prescription
    @PostMapping
    public ResponseEntity<Prescription> createPrescription(
            @RequestBody Prescription prescription) {

        Prescription savedPrescription =
                prescriptionRepository.save(prescription);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedPrescription);
    }

    // Update prescription
    @PutMapping("/{id}")
    public ResponseEntity<Prescription> updatePrescription(
            @PathVariable String id,
            @RequestBody Prescription updatedPrescription) {

        return prescriptionRepository.findById(id)
                .map(existingPrescription -> {
                    existingPrescription.setPatientName(
                            updatedPrescription.getPatientName());

                    existingPrescription.setMedication(
                            updatedPrescription.getMedication());

                    existingPrescription.setAppointmentId(
                            updatedPrescription.getAppointmentId());

                    Prescription saved =
                            prescriptionRepository.save(existingPrescription);

                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete prescription
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrescription(
            @PathVariable String id) {

        if (!prescriptionRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        prescriptionRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
