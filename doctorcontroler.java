
package com.example.smartclinic.controller;

import com.example.smartclinic.model.Doctor;
import com.example.smartclinic.repository.DoctorRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepository;

    public DoctorController(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    // Get all doctors
    @GetMapping
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return ResponseEntity.ok(doctorRepository.findAll());
    }

    // Get doctor by ID
    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable Long id) {
        return doctorRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Add a new doctor
    @PostMapping
    public ResponseEntity<Doctor> addDoctor(
            @Valid @RequestBody Doctor doctor) {

        Doctor savedDoctor = doctorRepository.save(doctor);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedDoctor);
    }

    // Update doctor
    @PutMapping("/{id}")
    public ResponseEntity<Doctor> updateDoctor(
            @PathVariable Long id,
            @Valid @RequestBody Doctor updatedDoctor) {

        return doctorRepository.findById(id)
                .map(existingDoctor -> {
                    existingDoctor.setName(updatedDoctor.getName());
                    existingDoctor.setSpecialty(updatedDoctor.getSpecialty());
                    existingDoctor.setAvailableTimes(
                            updatedDoctor.getAvailableTimes());

                    Doctor savedDoctor =
                            doctorRepository.save(existingDoctor);

                    return ResponseEntity.ok(savedDoctor);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete doctor
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long id) {

        if (!doctorRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        doctorRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
