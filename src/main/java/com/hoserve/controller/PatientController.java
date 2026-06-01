package com.hoserve.controller;

import com.hoserve.dto.PatientDTO;
import com.hoserve.model.Patient;
import com.hoserve.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * PatientController - REST API Controller
 * Menyediakan endpoint untuk operasi CRUD pasien
 * Menerapkan Polymorphism dengan method overloading untuk berbagai operasi
 * Path: /api/patients
 */
@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class PatientController {

    private final PatientService patientService;

    /**
     * GET /api/patients - Get semua pasien
     * @return ResponseEntity dengan list semua pasien
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPatients() {
        try {
            log.info("Fetching all patients");
            List<Patient> patients = patientService.getAllPatients();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Data pasien berhasil diambil");
            response.put("data", patients);
            response.put("total", patients.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching patients: {}", e.getMessage());
            return buildErrorResponse("Gagal mengambil data pasien", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /api/patients/{id} - Get pasien berdasarkan ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPatientById(@PathVariable Long id) {
        try {
            log.info("Fetching patient with ID: {}", id);
            Optional<Patient> patient = patientService.getPatientById(id);

            if (patient.isEmpty()) {
                return buildErrorResponse("Pasien tidak ditemukan", HttpStatus.NOT_FOUND);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Data pasien berhasil diambil");
            response.put("data", patient.get());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching patient: {}", e.getMessage());
            return buildErrorResponse("Gagal mengambil data pasien", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /api/patients/search - Search pasien berdasarkan keyword
     */
    @GetMapping("/search/{keyword}")
    public ResponseEntity<Map<String, Object>> searchPatients(@PathVariable String keyword) {
        try {
            log.info("Searching patients with keyword: {}", keyword);
            List<Patient> patients = patientService.searchPatients(keyword);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Hasil pencarian pasien");
            response.put("data", patients);
            response.put("total", patients.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error searching patients: {}", e.getMessage());
            return buildErrorResponse("Gagal mencari pasien", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /api/patients/active - Get semua pasien aktif
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getActivePatients() {
        try {
            log.info("Fetching active patients");
            List<Patient> patients = patientService.getActivePatients();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Data pasien aktif berhasil diambil");
            response.put("data", patients);
            response.put("total", patients.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching active patients: {}", e.getMessage());
            return buildErrorResponse("Gagal mengambil data pasien aktif", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * POST /api/patients - Tambah pasien baru
     * @param patientDTO - Data pasien dari request body
     * @return ResponseEntity dengan data pasien yang baru dibuat
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> addPatient(
            @Valid @RequestBody PatientDTO patientDTO,
            BindingResult bindingResult) {
        try {
            // Validasi request body
            if (bindingResult.hasErrors()) {
                String errorMessage = bindingResult.getAllErrors().get(0).getDefaultMessage();
                return buildErrorResponse("Validasi gagal: " + errorMessage, HttpStatus.BAD_REQUEST);
            }

            log.info("Adding new patient: {}", patientDTO.getFullName());
            Patient savedPatient = patientService.addPatient(patientDTO);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Pasien berhasil ditambahkan");
            response.put("data", savedPatient);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.warn("Validation error: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Error adding patient: {}", e.getMessage());
            return buildErrorResponse("Gagal menambahkan pasien", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * PUT /api/patients/{id} - Update data pasien
     * Polymorphism: overload dari addPatient dengan path parameter id
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody PatientDTO patientDTO,
            BindingResult bindingResult) {
        try {
            // Validasi request body
            if (bindingResult.hasErrors()) {
                String errorMessage = bindingResult.getAllErrors().get(0).getDefaultMessage();
                return buildErrorResponse("Validasi gagal: " + errorMessage, HttpStatus.BAD_REQUEST);
            }

            log.info("Updating patient with ID: {}", id);
            Patient updatedPatient = patientService.updatePatient(id, patientDTO);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Pasien berhasil diupdate");
            response.put("data", updatedPatient);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.warn("Validation error: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Error updating patient: {}", e.getMessage());
            return buildErrorResponse("Gagal mengupdate pasien", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * DELETE /api/patients/{id} - Hapus pasien
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePatient(@PathVariable Long id) {
        try {
            log.info("Deleting patient with ID: {}", id);
            patientService.deletePatient(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Pasien berhasil dihapus");

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.warn("Patient not found: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            log.error("Error deleting patient: {}", e.getMessage());
            return buildErrorResponse("Gagal menghapus pasien", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * PATCH /api/patients/{id}/status - Update status pasien
     * Polymorphism: method overload untuk operasi spesifik status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updatePatientStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        try {
            log.info("Updating patient status - ID: {}, Status: {}", id, status);
            Patient updatedPatient = patientService.updatePatientStatus(id, status);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Status pasien berhasil diupdate");
            response.put("data", updatedPatient);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.warn("Validation error: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Error updating patient status: {}", e.getMessage());
            return buildErrorResponse("Gagal mengupdate status pasien", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /api/patients/gender/{gender} - Get pasien berdasarkan jenis kelamin
     */
    @GetMapping("/gender/{gender}")
    public ResponseEntity<Map<String, Object>> getPatientsByGender(@PathVariable String gender) {
        try {
            log.info("Fetching patients with gender: {}", gender);
            List<Patient> patients = patientService.getPatientsByGender(gender);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Data pasien berdasarkan jenis kelamin");
            response.put("data", patients);
            response.put("total", patients.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching patients by gender: {}", e.getMessage());
            return buildErrorResponse("Gagal mengambil data pasien", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /api/patients/count/active - Hitung total pasien aktif
     */
    @GetMapping("/count/active")
    public ResponseEntity<Map<String, Object>> countActivePatients() {
        try {
            log.info("Counting active patients");
            long count = patientService.countActivePatients();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Total pasien aktif");
            response.put("count", count);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error counting active patients: {}", e.getMessage());
            return buildErrorResponse("Gagal menghitung pasien aktif", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Helper method untuk build error response
     */
    private ResponseEntity<Map<String, Object>> buildErrorResponse(String message, HttpStatus status) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return ResponseEntity.status(status).body(response);
    }
}
