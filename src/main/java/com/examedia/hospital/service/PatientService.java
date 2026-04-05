package com.examedia.hospital.service;

import com.examedia.hospital.dto.PatientDTO;
import com.examedia.hospital.dto.PagedResponse;
import com.examedia.hospital.exception.ResourceNotFoundException;
import com.examedia.hospital.exception.DuplicateResourceException;
import com.examedia.hospital.model.Patient;
import com.examedia.hospital.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    /**
     * Create a new patient
     */
    public PatientDTO createPatient(PatientDTO patientDTO) {
        log.info("Creating new patient: {}", patientDTO.getFirstName());

        // Check for duplicate phone number
        if (patientRepository.findByPhoneNumber(patientDTO.getPhoneNumber()).isPresent()) {
            throw new DuplicateResourceException(
                    "A patient with phone number " + patientDTO.getPhoneNumber() + " already exists");
        }

        // Check for duplicate email if provided
        if (patientDTO.getEmail() != null && !patientDTO.getEmail().isEmpty()) {
            boolean emailExists = patientRepository.existsByEmailAndIdNot(patientDTO.getEmail(), 0L);
            if (emailExists) {
                throw new DuplicateResourceException("A patient with email " + patientDTO.getEmail() + " already exists");
            }
        }

        Patient patient = Patient.builder()
                .firstName(patientDTO.getFirstName())
                .lastName(patientDTO.getLastName())
                .dateOfBirth(patientDTO.getDateOfBirth())
                .phoneNumber(patientDTO.getPhoneNumber())
                .email(patientDTO.getEmail())
                .address(patientDTO.getAddress())
                .emergencyContact(patientDTO.getEmergencyContact())
                .bloodType(patientDTO.getBloodType())
                .isActive(true)
                .build();

        Patient savedPatient = patientRepository.save(patient);
        log.info("Patient created successfully with ID: {}", savedPatient.getId());

        return convertToDTO(savedPatient);
    }

    /**
     * Get patient by ID
     */
    @Transactional(readOnly = true)
    public PatientDTO getPatientById(Long id) {
        log.info("Fetching patient with ID: {}", id);

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID " + id + " not found"));

        if (!patient.getIsActive()) {
            throw new ResourceNotFoundException("Patient with ID " + id + " is inactive");
        }

        return convertToDTO(patient);
    }

    /**
     * List all active patients with pagination
     */
    @Transactional(readOnly = true)
    public PagedResponse<PatientDTO> getAllPatients(Pageable pageable) {
        log.info("Fetching all patients with pagination: page {}, size {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Patient> patientPage = patientRepository.findAllByIsActiveTrue(pageable);

        return PagedResponse.from(patientPage.map(this::convertToDTO));
    }

    /**
     * Search patients by name with pagination
     */
    @Transactional(readOnly = true)
    public PagedResponse<PatientDTO> searchPatientsByName(String searchTerm, Pageable pageable) {
        log.info("Searching patients by name: {}", searchTerm);

        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            throw new IllegalArgumentException("Search term cannot be empty");
        }

        Page<Patient> patientPage = patientRepository.searchByName(searchTerm.trim(), pageable);

        return PagedResponse.from(patientPage.map(this::convertToDTO));
    }

    /**
     * Update patient information
     */
    public PatientDTO updatePatient(Long id, PatientDTO patientDTO) {
        log.info("Updating patient with ID: {}", id);

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID " + id + " not found"));

        if (!patient.getIsActive()) {
            throw new ResourceNotFoundException("Cannot update an inactive patient");
        }

        // Check for duplicate phone number if changed
        if (!patient.getPhoneNumber().equals(patientDTO.getPhoneNumber())) {
            if (patientRepository.findByPhoneNumber(patientDTO.getPhoneNumber()).isPresent()) {
                throw new DuplicateResourceException(
                        "A patient with phone number " + patientDTO.getPhoneNumber() + " already exists");
            }
            patient.setPhoneNumber(patientDTO.getPhoneNumber());
        }

        // Check for duplicate email if changed and provided
        if (patientDTO.getEmail() != null && !patientDTO.getEmail().isEmpty()) {
            if (patient.getEmail() == null || !patient.getEmail().equals(patientDTO.getEmail())) {
                if (patientRepository.existsByEmailAndIdNot(patientDTO.getEmail(), id)) {
                    throw new DuplicateResourceException("A patient with email " + patientDTO.getEmail() + " already exists");
                }
            }
            patient.setEmail(patientDTO.getEmail());
        }

        // Update patient fields
        patient.setFirstName(patientDTO.getFirstName());
        patient.setLastName(patientDTO.getLastName());
        patient.setDateOfBirth(patientDTO.getDateOfBirth());
        patient.setAddress(patientDTO.getAddress());
        patient.setEmergencyContact(patientDTO.getEmergencyContact());
        patient.setBloodType(patientDTO.getBloodType());
        patient.setUpdatedAt(LocalDateTime.now());

        Patient updatedPatient = patientRepository.save(patient);
        log.info("Patient with ID {} updated successfully", id);

        return convertToDTO(updatedPatient);
    }

    /**
     * Soft delete patient
     */
    public void deletePatient(Long id) {
        log.info("Deleting patient with ID: {}", id);

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID " + id + " not found"));

        if (!patient.getIsActive()) {
            throw new ResourceNotFoundException("Patient with ID " + id + " is already inactive");
        }

        patient.setIsActive(false);
        patient.setUpdatedAt(LocalDateTime.now());
        patientRepository.save(patient);

        log.info("Patient with ID {} deleted successfully (soft delete)", id);
    }

    /**
     * Convert Patient entity to DTO
     */
    private PatientDTO convertToDTO(Patient patient) {
        return PatientDTO.builder()
                .id(patient.getId())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .dateOfBirth(patient.getDateOfBirth())
                .phoneNumber(patient.getPhoneNumber())
                .email(patient.getEmail())
                .address(patient.getAddress())
                .emergencyContact(patient.getEmergencyContact())
                .bloodType(patient.getBloodType())
                .isActive(patient.getIsActive())
                .createdAt(patient.getCreatedAt())
                .updatedAt(patient.getUpdatedAt())
                .build();
    }
}
