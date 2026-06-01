package com.hoserve.service.impl;

import com.hoserve.dto.PatientDTO;
import com.hoserve.model.Patient;
import com.hoserve.repository.PatientRepository;
import com.hoserve.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * PatientServiceImpl - Implementasi PatientService
 * Mengandung seluruh logika bisnis untuk manajemen pasien
 * Menerapkan Polymorphism dengan mengimplementasikan interface PatientService
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    /**
     * Tambah pasien baru
     * Validasi: email dan nomor identitas harus unik
     */
    @Override
    public Patient addPatient(PatientDTO patientDTO) {
        log.info("Adding new patient: {}", patientDTO.getFullName());

        // Validasi email tidak duplikat
        if (isEmailExists(patientDTO.getEmail())) {
            throw new IllegalArgumentException("Email sudah terdaftar");
        }

        // Validasi nomor identitas tidak duplikat
        if (isIdentityNumberExists(patientDTO.getIdentityNumber())) {
            throw new IllegalArgumentException("Nomor identitas sudah terdaftar");
        }

        // Convert DTO ke Entity
        Patient patient = new Patient();
        patient.setFullName(patientDTO.getFullName());
        patient.setEmail(patientDTO.getEmail());
        patient.setPhoneNumber(patientDTO.getPhoneNumber());
        patient.setAddress(patientDTO.getAddress());
        patient.setDateOfBirth(patientDTO.getDateOfBirth());
        patient.setGender(patientDTO.getGender());
        patient.setIdentityNumber(patientDTO.getIdentityNumber());
        patient.setStatus("ACTIVE");
        patient.setMedicalNotes(patientDTO.getMedicalNotes());

        Patient savedPatient = patientRepository.save(patient);
        log.info("Patient added successfully with ID: {}", savedPatient.getId());
        return savedPatient;
    }

    /**
     * Update data pasien
     */
    @Override
    public Patient updatePatient(Long patientId, PatientDTO patientDTO) {
        log.info("Updating patient with ID: {}", patientId);

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient tidak ditemukan dengan ID: " + patientId));

        // Validasi email tidak duplikat (kecuali email pasien sendiri)
        if (!patient.getEmail().equals(patientDTO.getEmail()) && isEmailExists(patientDTO.getEmail())) {
            throw new IllegalArgumentException("Email sudah terdaftar");
        }

        // Update field-field pasien
        patient.setFullName(patientDTO.getFullName());
        patient.setEmail(patientDTO.getEmail());
        patient.setPhoneNumber(patientDTO.getPhoneNumber());
        patient.setAddress(patientDTO.getAddress());
        patient.setDateOfBirth(patientDTO.getDateOfBirth());
        patient.setGender(patientDTO.getGender());
        patient.setMedicalNotes(patientDTO.getMedicalNotes());

        Patient updatedPatient = patientRepository.save(patient);
        log.info("Patient updated successfully with ID: {}", patientId);
        return updatedPatient;
    }

    /**
     * Hapus pasien berdasarkan ID
     */
    @Override
    public void deletePatient(Long patientId) {
        log.info("Deleting patient with ID: {}", patientId);

        if (!patientRepository.existsById(patientId)) {
            throw new IllegalArgumentException("Patient tidak ditemukan dengan ID: " + patientId);
        }

        patientRepository.deleteById(patientId);
        log.info("Patient deleted successfully with ID: {}", patientId);
    }

    /**
     * Get pasien berdasarkan ID
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Patient> getPatientById(Long patientId) {
        log.info("Getting patient with ID: {}", patientId);
        return patientRepository.findById(patientId);
    }

    /**
     * Get pasien berdasarkan email
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Patient> getPatientByEmail(String email) {
        log.info("Getting patient with email: {}", email);
        return patientRepository.findByEmail(email);
    }

    /**
     * Get pasien berdasarkan nomor identitas
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Patient> getPatientByIdentityNumber(String identityNumber) {
        log.info("Getting patient with identity number: {}", identityNumber);
        return patientRepository.findByIdentityNumber(identityNumber);
    }

    /**
     * Get semua pasien
     */
    @Override
    @Transactional(readOnly = true)
    public List<Patient> getAllPatients() {
        log.info("Getting all patients");
        return patientRepository.findAll();
    }

    /**
     * Get semua pasien aktif
     */
    @Override
    @Transactional(readOnly = true)
    public List<Patient> getActivePatients() {
        log.info("Getting all active patients");
        return patientRepository.findByStatus("ACTIVE");
    }

    /**
     * Search pasien berdasarkan keyword (nama, email, atau telepon)
     */
    @Override
    @Transactional(readOnly = true)
    public List<Patient> searchPatients(String keyword) {
        log.info("Searching patients with keyword: {}", keyword);
        return patientRepository.searchByKeyword(keyword);
    }

    /**
     * Search pasien berdasarkan nama
     */
    @Override
    @Transactional(readOnly = true)
    public List<Patient> searchPatientsByName(String fullName) {
        log.info("Searching patients with name: {}", fullName);
        return patientRepository.searchByFullName(fullName);
    }

    /**
     * Get pasien berdasarkan jenis kelamin
     */
    @Override
    @Transactional(readOnly = true)
    public List<Patient> getPatientsByGender(String gender) {
        log.info("Getting patients with gender: {}", gender);
        return patientRepository.findByGender(gender);
    }

    /**
     * Update status pasien
     * Overload method - menunjukkan Polymorphism
     */
    @Override
    public Patient updatePatientStatus(Long patientId, String status) {
        log.info("Updating patient status: {} -> {}", patientId, status);

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient tidak ditemukan dengan ID: " + patientId));

        // Validasi status harus ACTIVE atau INACTIVE
        if (!status.matches("^(ACTIVE|INACTIVE)$")) {
            throw new IllegalArgumentException("Status harus ACTIVE atau INACTIVE");
        }

        patient.setStatus(status);
        Patient updatedPatient = patientRepository.save(patient);
        log.info("Patient status updated successfully");
        return updatedPatient;
    }

    /**
     * Count total pasien aktif
     */
    @Override
    @Transactional(readOnly = true)
    public long countActivePatients() {
        log.info("Counting active patients");
        return patientRepository.countByStatus("ACTIVE");
    }

    /**
     * Validate email tidak duplikat
     */
    @Override
    @Transactional(readOnly = true)
    public boolean isEmailExists(String email) {
        return patientRepository.findByEmail(email).isPresent();
    }

    /**
     * Validate nomor identitas tidak duplikat
     */
    @Override
    @Transactional(readOnly = true)
    public boolean isIdentityNumberExists(String identityNumber) {
        return patientRepository.findByIdentityNumber(identityNumber).isPresent();
    }
}
