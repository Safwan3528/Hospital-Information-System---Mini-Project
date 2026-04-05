package com.examedia.hospital.repository;

import com.examedia.hospital.model.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Search patients by first name or last name
     */
    @Query("SELECT p FROM Patient p WHERE (LOWER(p.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(p.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND p.isActive = true")
    Page<Patient> searchByName(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Search patients by phone number
     */
    @Query("SELECT p FROM Patient p WHERE p.phoneNumber LIKE CONCAT('%', :phoneNumber, '%') AND p.isActive = true")
    Optional<Patient> findByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    /**
     * Find all active patients
     */
    Page<Patient> findAllByIsActiveTrue(Pageable pageable);

    /**
     * Check if email already exists
     */
    boolean existsByEmailAndIdNot(String email, Long id);

    /**
     * Check if phone number already exists
     */
    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);
}
