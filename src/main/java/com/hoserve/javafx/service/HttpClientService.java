package com.hoserve.javafx.service;

import com.google.gson.*;
import java.lang.reflect.Type;
import java.time.format.DateTimeFormatter;

import com.google.gson.reflect.TypeToken;
import com.hoserve.dto.PatientDTO;
import com.hoserve.model.Patient;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * HttpClientService - Service untuk komunikasi HTTP ke Spring Boot Backend
 * Menggunakan Java built-in HttpURLConnection (tanpa external library)
 * Menerapkan Encapsulation dengan private methods dan public API
 */
@Slf4j
public class HttpClientService {

    private static final String BASE_URL = "http://localhost:8080/api/patients";
    private final Gson gson;
    private String authUsername = "user";
    private String authPassword = "user123";

    public HttpClientService() {
     this.gson = new GsonBuilder()
         .registerTypeAdapter(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
             @Override
             public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
                 return new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
             }
         })
         .registerTypeAdapter(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
             @Override
             public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                 return LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
             }
         })
         .setPrettyPrinting()
         .create();
 }

    /**
     * Set authentication credentials
     */
    public void setCredentials(String username, String password) {
        this.authUsername = username;
        this.authPassword = password;
        log.info("Credentials set for user: {}", username);
    }

    /**
     * GET: Ambil semua pasien
     */
    public List<Patient> getAllPatients() {
        try {
            log.info("Fetching all patients from {}", BASE_URL);
            String response = sendRequest("GET", BASE_URL, null);
            Map<String, Object> responseMap = gson.fromJson(response, 
                    new TypeToken<Map<String, Object>>(){}.getType());

            if (responseMap != null && (boolean) responseMap.get("success")) {
                List<Map<String, Object>> dataList = (List<Map<String, Object>>) responseMap.get("data");
                List<Patient> patients = new ArrayList<>();
                for (Map<String, Object> item : dataList) {
                    patients.add(gson.fromJson(gson.toJson(item), Patient.class));
                }
                log.info("Successfully fetched {} patients", patients.size());
                return patients;
            }
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("Error fetching patients: {}", e.getMessage());
            throw new RuntimeException("Gagal mengambil data pasien: " + e.getMessage());
        }
    }

    /**
     * GET: Ambil pasien aktif
     */
    public List<Patient> getActivePatients() {
        try {
            log.info("Fetching active patients");
            String response = sendRequest("GET", BASE_URL + "/active", null);
            Map<String, Object> responseMap = gson.fromJson(response, 
                    new TypeToken<Map<String, Object>>(){}.getType());

            if (responseMap != null && (boolean) responseMap.get("success")) {
                List<Map<String, Object>> dataList = (List<Map<String, Object>>) responseMap.get("data");
                List<Patient> patients = new ArrayList<>();
                for (Map<String, Object> item : dataList) {
                    patients.add(gson.fromJson(gson.toJson(item), Patient.class));
                }
                return patients;
            }
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("Error fetching active patients: {}", e.getMessage());
            throw new RuntimeException("Gagal mengambil data pasien aktif: " + e.getMessage());
        }
    }

    /**
     * GET: Search pasien berdasarkan keyword
     */
    public List<Patient> searchPatients(String keyword) {
        try {
            log.info("Searching patients with keyword: {}", keyword);
            String url = BASE_URL + "/search/" + keyword;
            String response = sendRequest("GET", url, null);
            Map<String, Object> responseMap = gson.fromJson(response, 
                    new TypeToken<Map<String, Object>>(){}.getType());

            if (responseMap != null && (boolean) responseMap.get("success")) {
                List<Map<String, Object>> dataList = (List<Map<String, Object>>) responseMap.get("data");
                List<Patient> patients = new ArrayList<>();
                for (Map<String, Object> item : dataList) {
                    patients.add(gson.fromJson(gson.toJson(item), Patient.class));
                }
                return patients;
            }
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("Error searching patients: {}", e.getMessage());
            throw new RuntimeException("Gagal mencari pasien: " + e.getMessage());
        }
    }

    /**
     * POST: Tambah pasien baru
     */
    public Patient addPatient(PatientDTO patientDTO) {
        try {
            log.info("Adding new patient: {}", patientDTO.getFullName());
            String requestBody = gson.toJson(patientDTO);
            String response = sendRequest("POST", BASE_URL, requestBody);
            
            Map<String, Object> responseMap = gson.fromJson(response, 
                    new TypeToken<Map<String, Object>>(){}.getType());

            if (responseMap != null && (boolean) responseMap.get("success")) {
                Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
                return gson.fromJson(gson.toJson(data), Patient.class);
            }
            throw new RuntimeException("Gagal menambahkan pasien");
        } catch (Exception e) {
            log.error("Error adding patient: {}", e.getMessage());
            throw new RuntimeException("Gagal menambahkan pasien: " + e.getMessage());
        }
    }

    /**
     * PUT: Update pasien
     */
    public Patient updatePatient(Long patientId, PatientDTO patientDTO) {
        try {
            log.info("Updating patient with ID: {}", patientId);
            String url = BASE_URL + "/" + patientId;
            String requestBody = gson.toJson(patientDTO);
            String response = sendRequest("PUT", url, requestBody);
            
            Map<String, Object> responseMap = gson.fromJson(response, 
                    new TypeToken<Map<String, Object>>(){}.getType());

            if (responseMap != null && (boolean) responseMap.get("success")) {
                Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
                return gson.fromJson(gson.toJson(data), Patient.class);
            }
            throw new RuntimeException("Gagal mengupdate pasien");
        } catch (Exception e) {
            log.error("Error updating patient: {}", e.getMessage());
            throw new RuntimeException("Gagal mengupdate pasien: " + e.getMessage());
        }
    }

    /**
     * DELETE: Hapus pasien
     */
    public void deletePatient(Long patientId) {
        try {
            log.info("Deleting patient with ID: {}", patientId);
            String url = BASE_URL + "/" + patientId;
            sendRequest("DELETE", url, null);
            log.info("Patient deleted successfully");
        } catch (Exception e) {
            log.error("Error deleting patient: {}", e.getMessage());
            throw new RuntimeException("Gagal menghapus pasien: " + e.getMessage());
        }
    }

    /**
     * PATCH: Update status pasien
     */
    public Patient updatePatientStatus(Long patientId, String status) {
        try {
            log.info("Updating patient status - ID: {}, Status: {}", patientId, status);
            String url = BASE_URL + "/" + patientId + "/status?status=" + status;
            String response = sendRequest("PATCH", url, null);
            
            Map<String, Object> responseMap = gson.fromJson(response, 
                    new TypeToken<Map<String, Object>>(){}.getType());

            if (responseMap != null && (boolean) responseMap.get("success")) {
                Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
                return gson.fromJson(gson.toJson(data), Patient.class);
            }
            throw new RuntimeException("Gagal mengupdate status pasien");
        } catch (Exception e) {
            log.error("Error updating patient status: {}", e.getMessage());
            throw new RuntimeException("Gagal mengupdate status pasien: " + e.getMessage());
        }
    }

    /**
     * GET: Hitung total pasien aktif
     */
    public long countActivePatients() {
        try {
            log.info("Counting active patients");
            String response = sendRequest("GET", BASE_URL + "/count/active", null);
            Map<String, Object> responseMap = gson.fromJson(response, 
                    new TypeToken<Map<String, Object>>(){}.getType());

            if (responseMap != null && (boolean) responseMap.get("success")) {
                Object countObj = responseMap.get("count");
                if (countObj instanceof Number) {
                    return ((Number) countObj).longValue();
                }
            }
            return 0;
        } catch (Exception e) {
            log.error("Error counting active patients: {}", e.getMessage());
            return 0;
        }
    }

    /**
     * Private helper: Send HTTP request dengan Basic Authentication
     */
    private String sendRequest(String method, String urlString, String requestBody) throws Exception {
        log.debug("Sending {} request to: {}", method, urlString);
        
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        // Set request method
        connection.setRequestMethod(method);
        
        // Set headers
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        
        // Set Basic Authentication
        String auth = authUsername + ":" + authPassword;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        connection.setRequestProperty("Authorization", "Basic " + encodedAuth);
        
        // Send request body if present
        if (requestBody != null && !requestBody.isEmpty()) {
            connection.setDoOutput(true);
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
        }
        
        // Read response
        int responseCode = connection.getResponseCode();
        log.debug("Response Code: {}", responseCode);
        
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
        } catch (Exception e) {
            // Handle error response
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8))) {
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
            }
        }
        
        connection.disconnect();
        log.debug("Response: {}", response.toString());
        return response.toString();
    }
}
