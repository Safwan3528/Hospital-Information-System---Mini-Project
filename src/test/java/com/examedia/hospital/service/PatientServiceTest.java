package com.examedia.hospital.service;

import com.examedia.hospital.dto.PatientDTO;
import com.examedia.hospital.dto.PagedResponse;
import com.examedia.hospital.exception.DuplicateResourceException;
import com.examedia.hospital.exception.ResourceNotFoundException;
import com.examedia.hospital.model.BloodType;
import com.examedia.hospital.model.Patient;
import com.examedia.hospital.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PatientService Test Suite")
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private PatientDTO patientDTO;
    private Patient patient;

    @BeforeEach
    void setUp() {
        patientDTO = PatientDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .dateOfBirth(LocalDate.of(1985, 5, 15))
                .phoneNumber("+1234567890")
                .email("john.doe@email.com")
                .address("123 Main St, City, State")
                .emergencyContact("Jane Doe - +0987654321")
                .bloodType(BloodType.O_POSITIVE)
                .build();

        patient = Patient.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .dateOfBirth(LocalDate.of(1985, 5, 15))
                .phoneNumber("+1234567890")
                .email("john.doe@email.com")
                .address("123 Main St, City, State")
                .emergencyContact("Jane Doe - +0987654321")
                .bloodType(BloodType.O_POSITIVE)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create a new patient successfully")
    void testCreatePatient_Success() {
        // Arrange
        when(patientRepository.findByPhoneNumber(patientDTO.getPhoneNumber()))
                .thenReturn(Optional.empty());
        when(patientRepository.existsByEmailAndIdNot(patientDTO.getEmail(), 0L))
                .thenReturn(false);
        when(patientRepository.save(any(Patient.class)))
                .thenReturn(patient);

        // Act
        PatientDTO result = patientService.createPatient(patientDTO);

        // Assert
        assertNotNull(result);
        assertEquals(patient.getId(), result.getId());
        assertEquals(patientDTO.getFirstName(), result.getFirstName());
        assertEquals(patientDTO.getLastName(), result.getLastName());
        assertTrue(result.getIsActive());
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when phone number already exists")
    void testCreatePatient_DuplicatePhoneNumber() {
        // Arrange
        when(patientRepository.findByPhoneNumber(patientDTO.getPhoneNumber()))
                .thenReturn(Optional.of(patient));

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> patientService.createPatient(patientDTO));
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when email already exists")
    void testCreatePatient_DuplicateEmail() {
        // Arrange
        when(patientRepository.findByPhoneNumber(patientDTO.getPhoneNumber()))
                .thenReturn(Optional.empty());
        when(patientRepository.existsByEmailAndIdNot(patientDTO.getEmail(), 0L))
                .thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> patientService.createPatient(patientDTO));
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    @DisplayName("Should get patient by ID successfully")
    void testGetPatientById_Success() {
        // Arrange
        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        // Act
        PatientDTO result = patientService.getPatientById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(patient.getId(), result.getId());
        assertEquals(patientDTO.getFirstName(), result.getFirstName());
        verify(patientRepository).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when patient not found")
    void testGetPatientById_NotFound() {
        // Arrange
        when(patientRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> patientService.getPatientById(999L));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when patient is inactive")
    void testGetPatientById_InactivePatient() {
        // Arrange
        patient.setIsActive(false);
        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> patientService.getPatientById(1L));
    }

    @Test
    @DisplayName("Should get all patients with pagination")
    void testGetAllPatients_Success() {
        // Arrange
        List<Patient> patients = List.of(patient);
        Page<Patient> page = new PageImpl<>(patients, PageRequest.of(0, 10, Sort.by(Sort.Order.desc("createdAt"))), 1);
        when(patientRepository.findAllByIsActiveTrue(any(Pageable.class)))
                .thenReturn(page);

        // Act
        Pageable pageable = PageRequest.of(0, 10);
        PagedResponse<PatientDTO> result = patientService.getAllPatients(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(1, result.getTotalElements());
    }

    @Test
    @DisplayName("Should search patients by name successfully")
    void testSearchPatientsByName_Success() {
        // Arrange
        List<Patient> patients = List.of(patient);
        Page<Patient> page = new PageImpl<>(patients, PageRequest.of(0, 10), 1);
        when(patientRepository.searchByName("John", PageRequest.of(0, 10)))
                .thenReturn(page);

        // Act
        PagedResponse<PatientDTO> result = patientService.searchPatientsByName("John", PageRequest.of(0, 10));

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("John", result.getContent().get(0).getFirstName());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when search term is empty")
    void testSearchPatientsByName_EmptySearchTerm() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, 
                () -> patientService.searchPatientsByName("", pageable));
    }

    @Test
    @DisplayName("Should update patient successfully")
    void testUpdatePatient_Success() {
        // Arrange
        PatientDTO updateDTO = PatientDTO.builder()
                .firstName("John Updated")
                .lastName("Doe")
                .dateOfBirth(LocalDate.of(1985, 5, 15))
                .phoneNumber("+1234567890")
                .email("john.updated@email.com")
                .address("456 New St, City, State")
                .emergencyContact("Jane Doe - +0987654321")
                .bloodType(BloodType.O_POSITIVE)
                .build();

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));
        when(patientRepository.findByPhoneNumber(updateDTO.getPhoneNumber()))
                .thenReturn(Optional.of(patient));
        when(patientRepository.existsByEmailAndIdNot(updateDTO.getEmail(), 1L))
                .thenReturn(false);
        when(patientRepository.save(any(Patient.class)))
                .thenReturn(patient);

        // Act
        PatientDTO result = patientService.updatePatient(1L, updateDTO);

        // Assert
        assertNotNull(result);
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent patient")
    void testUpdatePatient_NotFound() {
        // Arrange
        when(patientRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, 
                () -> patientService.updatePatient(999L, patientDTO));
    }

    @Test
    @DisplayName("Should soft delete patient successfully")
    void testDeletePatient_Success() {
        // Arrange
        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class)))
                .thenReturn(patient);

        // Act
        patientService.deletePatient(1L);

        // Assert
        verify(patientRepository).findById(1L);
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent patient")
    void testDeletePatient_NotFound() {
        // Arrange
        when(patientRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, 
                () -> patientService.deletePatient(999L));
    }
}
