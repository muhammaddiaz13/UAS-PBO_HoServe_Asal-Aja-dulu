package com.hoserve.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * PatientDTO (Data Transfer Object)
 * Digunakan untuk request/response API, memisahkan data dari Entity
 * Menerapkan prinsip Encapsulation dengan Lombok
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientDTO {

    /**
     * ID pasien (hanya untuk response)
     */
    private Long id;

    /**
     * Nama lengkap pasien
     */
    @NotBlank(message = "Nama pasien tidak boleh kosong")
    @Size(min = 3, max = 100, message = "Nama harus antara 3-100 karakter")
    private String fullName;

    /**
     * Email pasien
     */
    @NotBlank(message = "Email tidak boleh kosong")
    @Email(message = "Format email tidak valid")
    private String email;

    /**
     * Nomor telepon pasien
     */
    @NotBlank(message = "Nomor telepon tidak boleh kosong")
    @Pattern(regexp = "^[0-9]+$", message = "Nomor telepon hanya boleh berisi angka")
    @Size(min = 10, max = 15, message = "Nomor telepon harus antara 10-15 digit")
    private String phoneNumber;

    /**
     * Alamat lengkap pasien
     */
    @NotBlank(message = "Alamat tidak boleh kosong")
    @Size(min = 5, max = 255, message = "Alamat harus antara 5-255 karakter")
    private String address;

    /**
     * Tanggal lahir pasien
     */
    @NotNull(message = "Tanggal lahir tidak boleh kosong")
    private LocalDateTime dateOfBirth;

    /**
     * Jenis kelamin pasien (MALE, FEMALE, OTHER)
     */
    @NotBlank(message = "Jenis kelamin tidak boleh kosong")
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Jenis kelamin harus MALE, FEMALE, atau OTHER")
    private String gender;

    /**
     * Nomor identitas pasien
     */
    @NotBlank(message = "Nomor identitas tidak boleh kosong")
    private String identityNumber;

    /**
     * Status kesehatan pasien
     */
    private String status;

    /**
     * Catatan medis tambahan
     */
    private String medicalNotes;

    /**
     * Timestamp pembuatan (hanya untuk response)
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp update terakhir (hanya untuk response)
     */
    private LocalDateTime updatedAt;
}
