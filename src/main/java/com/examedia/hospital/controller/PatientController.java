package com.examedia.hospital.controller;

import com.examedia.hospital.dto.PatientDTO;
import com.examedia.hospital.dto.PagedResponse;
import com.examedia.hospital.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Slf4j
public class PatientController {

    private final PatientService patientService;

    /**
     * Register a new patient
     * POST /api/patients
     */
    @PostMapping
    public ResponseEntity<PatientDTO> createPatient(@Valid @RequestBody PatientDTO patientDTO) {
        log.info("POST /api/patients - Creating new patient");
        PatientDTO createdPatient = patientService.createPatient(patientDTO);
        return new ResponseEntity<>(createdPatient, HttpStatus.CREATED);
    }

    /**
     * Retrieve patient by ID
     * GET /api/patients/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PatientDTO> getPatientById(@PathVariable Long id) {
        log.info("GET /api/patients/{} - Retrieving patient", id);
        PatientDTO patient = patientService.getPatientById(id);
        return new ResponseEntity<>(patient, HttpStatus.OK);
    }

    /**
     * List all patients with pagination and sorting
     * GET /api/patients
     */
    @GetMapping
    public ResponseEntity<PagedResponse<PatientDTO>> getAllPatients(
            @PageableDefault(size = 10, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /api/patients - Listing all patients");
        PagedResponse<PatientDTO> patients = patientService.getAllPatients(pageable);
        return new ResponseEntity<>(patients, HttpStatus.OK);
    }

    /**
     * Search patients by name
     * GET /api/patients/search?q=John
     */
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<PatientDTO>> searchPatients(
            @RequestParam(name = "q", required = true) String searchTerm,
            @PageableDefault(size = 10, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /api/patients/search - Searching patients with term: {}", searchTerm);
        PagedResponse<PatientDTO> patients = patientService.searchPatientsByName(searchTerm, pageable);
        return new ResponseEntity<>(patients, HttpStatus.OK);
    }

    /**
     * Update patient information
     * PUT /api/patients/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<PatientDTO> updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody PatientDTO patientDTO) {
        log.info("PUT /api/patients/{} - Updating patient", id);
        PatientDTO updatedPatient = patientService.updatePatient(id, patientDTO);
        return new ResponseEntity<>(updatedPatient, HttpStatus.OK);
    }

    /**
     * Soft delete a patient record
     * DELETE /api/patients/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable Long id) {
        log.info("DELETE /api/patients/{} - Deleting patient", id);
        patientService.deletePatient(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
