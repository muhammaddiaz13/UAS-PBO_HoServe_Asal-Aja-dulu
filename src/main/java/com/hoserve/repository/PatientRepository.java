package com.hoserve.repository;

import com.hoserve.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * PatientRepository - Spring Data JPA Repository Interface
 * Menyediakan metode untuk operasi CRUD dan query custom ke database H2
 * Menerapkan Inheritance dan Abstraction dengan extend JpaRepository
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Find patient by email (unique field)
     */
    Optional<Patient> findByEmail(String email);

    /**
     * Find patient by identity number (unique field)
     */
    Optional<Patient> findByIdentityNumber(String identityNumber);

    /**
     * Find patient by phone number
     */
    List<Patient> findByPhoneNumber(String phoneNumber);

    /**
     * Find all active patients
     */
    List<Patient> findByStatus(String status);

    /**
     * Search patients by full name (case-insensitive, LIKE query)
     */
    @Query("SELECT p FROM Patient p WHERE LOWER(p.fullName) LIKE LOWER(CONCAT('%', :fullName, '%'))")
    List<Patient> searchByFullName(@Param("fullName") String fullName);

    /**
     * Search patients by email (case-insensitive)
     */
    @Query("SELECT p FROM Patient p WHERE LOWER(p.email) LIKE LOWER(CONCAT('%', :email, '%'))")
    List<Patient> searchByEmail(@Param("email") String email);

    /**
     * Search patients by multiple criteria (fullName, email, atau phoneNumber)
     */
    @Query("SELECT p FROM Patient p WHERE " +
           "LOWER(p.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "p.phoneNumber LIKE CONCAT('%', :keyword, '%')")
    List<Patient> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Count total active patients
     */
    long countByStatus(String status);

    /**
     * Find patient dengan gender tertentu
     */
    List<Patient> findByGender(String gender);
}
