
package com.example.smartclinic.repository;

import com.example.smartclinic.model.Patient;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Find patient by email
    Patient findByEmail(String email);

    // Check whether patient email already exists
    boolean existsByEmail(String email);
}
