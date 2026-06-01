package com.hoserve.service;

import com.hoserve.dto.PatientDTO;
import com.hoserve.model.Patient;

import java.util.List;
import java.util.Optional;

/**
 * PatientService Interface - Abstraction Layer
 * Mendefinisikan kontrak untuk semua operasi bisnis pasien
 * Menerapkan Abstraction dari PBO dengan interface
 */
public interface PatientService {

    /**
     * Tambah pasien baru
     * Validasi dilakukan di layer ini sebelum save
     */
    Patient addPatient(PatientDTO patientDTO);

    /**
     * Update data pasien
     */
    Patient updatePatient(Long patientId, PatientDTO patientDTO);

    /**
     * Hapus pasien berdasarkan ID
     */
    void deletePatient(Long patientId);

    /**
     * Get pasien berdasarkan ID
     */
    Optional<Patient> getPatientById(Long patientId);

    /**
     * Get pasien berdasarkan email
     */
    Optional<Patient> getPatientByEmail(String email);

    /**
     * Get pasien berdasarkan nomor identitas
     */
    Optional<Patient> getPatientByIdentityNumber(String identityNumber);

    /**
     * Get semua pasien dengan paginasi
     */
    List<Patient> getAllPatients();

    /**
     * Get semua pasien aktif
     */
    List<Patient> getActivePatients();

    /**
     * Search pasien berdasarkan keyword (nama, email, atau telepon)
     */
    List<Patient> searchPatients(String keyword);

    /**
     * Search pasien berdasarkan nama
     */
    List<Patient> searchPatientsByName(String fullName);

    /**
     * Get pasien berdasarkan jenis kelamin
     */
    List<Patient> getPatientsByGender(String gender);

    /**
     * Update status pasien
     */
    Patient updatePatientStatus(Long patientId, String status);

    /**
     * Count total pasien aktif
     */
    long countActivePatients();

    /**
     * Validate email tidak duplikat
     */
    boolean isEmailExists(String email);

    /**
     * Validate nomor identitas tidak duplikat
     */
    boolean isIdentityNumberExists(String identityNumber);
}
