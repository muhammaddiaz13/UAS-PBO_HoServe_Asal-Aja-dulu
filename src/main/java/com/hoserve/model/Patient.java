package com.hoserve.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * Patient Entity Class - Merepresentasikan data pasien di klinik HoServe
 * Menerapkan Encapsulation dengan private attributes dan getter/setter via Lombok
 */
@Entity
@Table(name = "patients")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Patient {

    /**
     * ID unik pasien (Primary Key, Auto-generated)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nama lengkap pasien
     * Validasi: Tidak boleh kosong, minimal 3 karakter, maksimal 100 karakter
     */
    @NotBlank(message = "Nama pasien tidak boleh kosong")
    @Size(min = 3, max = 100, message = "Nama harus antara 3-100 karakter")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    /**
     * Email pasien
     * Validasi: Harus format email yang valid
     */
    @NotBlank(message = "Email tidak boleh kosong")
    @Email(message = "Format email tidak valid")
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    /**
     * Nomor telepon pasien
     * Validasi: Hanya angka, minimal 10 karakter, maksimal 15 karakter
     */
    @NotBlank(message = "Nomor telepon tidak boleh kosong")
    @Pattern(regexp = "^[0-9]+$", message = "Nomor telepon hanya boleh berisi angka")
    @Size(min = 10, max = 15, message = "Nomor telepon harus antara 10-15 digit")
    @Column(name = "phone_number", nullable = false, length = 15)
    private String phoneNumber;

    /**
     * Alamat lengkap pasien
     */
    @NotBlank(message = "Alamat tidak boleh kosong")
    @Size(min = 5, max = 255, message = "Alamat harus antara 5-255 karakter")
    @Column(name = "address", nullable = false, columnDefinition = "TEXT")
    private String address;

    /**
     * Tanggal lahir pasien
     * Validasi: Tidak boleh kosong
     */
    @NotNull(message = "Tanggal lahir tidak boleh kosong")
    @Column(name = "date_of_birth", nullable = false)
    private LocalDateTime dateOfBirth;

    /**
     * Jenis kelamin pasien (MALE, FEMALE, OTHER)
     */
    @NotBlank(message = "Jenis kelamin tidak boleh kosong")
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Jenis kelamin harus MALE, FEMALE, atau OTHER")
    @Column(name = "gender", nullable = false, length = 10)
    private String gender;

    /**
     * Nomor identitas pasien (KTP/SIM/Paspor, dll)
     */
    @NotBlank(message = "Nomor identitas tidak boleh kosong")
    @Column(name = "identity_number", nullable = false, unique = true, length = 50)
    private String identityNumber;

    /**
     * Status kesehatan pasien (ACTIVE, INACTIVE)
     */
    @Column(name = "status", nullable = false, length = 20)
    private String status = "ACTIVE";

    /**
     * Catatan medis tambahan
     */
    @Column(name = "medical_notes", columnDefinition = "TEXT")
    private String medicalNotes;

    /**
     * Timestamp pembuatan record
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp update terakhir
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Pre-persist: Set created_at dan updated_at sebelum record disimpan
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Pre-update: Update updated_at sebelum record diubah
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Override toString untuk debugging (optional, Lombok bisa handle ini)
     */
    @Override
    public String toString() {
        return "Patient{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
