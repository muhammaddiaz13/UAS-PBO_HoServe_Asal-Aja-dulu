package com.hoserve.javafx;

import com.hoserve.dto.PatientDTO;
import com.hoserve.javafx.service.HttpClientService;
import com.hoserve.model.Patient;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * PatientDashboardController - Controller untuk UI JavaFX Dashboard
 * Menangani semua interaksi user dengan patient management system
 * Menerapkan Polymorphism dengan multiple event handlers
 */
@Slf4j
public class PatientDashboardController {

    private final HttpClientService httpClientService = new HttpClientService();
    private final ObservableList<Patient> patientData = FXCollections.observableArrayList();
    private List<Patient> allPatients;

    // FXML Components
    @FXML private BorderPane mainBorderPane;
    @FXML private Label welcomeLabel;
    @FXML private TableView<Patient> patientTable;
    @FXML private TextField searchTextField;
    @FXML private HBox searchBox;
    @FXML private Label statusLabel;
    @FXML private Label totalPatientLabel;

    /**
     * Initialize - dipanggil otomatis saat FXML loaded
     */
    @FXML
    public void initialize() {
        try {
            log.info("Initializing PatientDashboardController");
            setupWelcomeMessage();
            loadAllPatients();
            setupTableView();
        } catch (Exception e) {
            log.error("Error initializing controller: {}", e.getMessage());
            showErrorAlert("Initialization Error", "Gagal menginisialisasi aplikasi");
        }
    }

    /**
     * Setup welcome message dengan username
     */
    private void setupWelcomeMessage() {
        String username = System.getProperty("user.name", "User");
        welcomeLabel.setText("Selamat datang, " + username + "!");
    }

    /**
     * Load semua pasien dari backend
     */
    private void loadAllPatients() {
        new Thread(() -> {
            try {
                log.info("Loading all patients from backend");
                allPatients = httpClientService.getAllPatients();
                Platform.runLater(() -> {
                    patientData.clear();
                    patientData.addAll(allPatients);
                    patientTable.setItems(patientData);
                    updateStatus("Data pasien berhasil diload", 3000);
                    updateTotalPatientCount();
                });
            } catch (Exception e) {
                log.error("Error loading patients: {}", e.getMessage());
                Platform.runLater(() -> showErrorAlert("Loading Error", e.getMessage()));
            }
        }).start();
    }

    /**
     * Setup TableView dengan columns dan action buttons
     */
    private void setupTableView() {
        // Setup table columns (auto-binding via PropertyValueFactory)
        patientTable.setItems(patientData);

        // Add action column (Edit & Delete buttons)
        TableColumn<Patient, Void> actionColumn = new TableColumn<>("Aksi");
        actionColumn.setPrefWidth(150);
        actionColumn.setCellFactory(column -> new TableCell<Patient, Void>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Hapus");
            private final HBox actionBox = new HBox(5, editBtn, deleteBtn);

            {
                actionBox.setAlignment(Pos.CENTER);
                editBtn.setStyle("-fx-font-size: 10; -fx-padding: 5;");
                deleteBtn.setStyle("-fx-font-size: 10; -fx-padding: 5;");
                deleteBtn.setStyle(deleteBtn.getStyle() + "; -fx-text-fill: white; -fx-background-color: #e74c3c;");

                editBtn.setOnAction(event -> {
                    Patient patient = getTableView().getItems().get(getIndex());
                    handleEditPatient(patient);
                });

                deleteBtn.setOnAction(event -> {
                    Patient patient = getTableView().getItems().get(getIndex());
                    handleDeletePatient(patient);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionBox);
            }
        });

        patientTable.getColumns().add(actionColumn);
    }

    /**
     * Handle: Show all patients (Menu click)
     */
    @FXML
    private void handleShowAllPatients(ActionEvent event) {
        try {
            log.info("Showing all patients");
            loadAllPatients();
            statusLabel.setText("Menampilkan semua pasien");
        } catch (Exception e) {
            showErrorAlert("Error", "Gagal memload pasien");
        }
    }

    /**
     * Handle: Show active patients only
     */
    @FXML
    private void handleShowActivePatients(ActionEvent event) {
        new Thread(() -> {
            try {
                log.info("Loading active patients");
                List<Patient> activePatients = httpClientService.getActivePatients();
                Platform.runLater(() -> {
                    patientData.clear();
                    patientData.addAll(activePatients);
                    updateStatus("Menampilkan " + activePatients.size() + " pasien aktif", 3000);
                    updateTotalPatientCount();
                });
            } catch (Exception e) {
                log.error("Error loading active patients: {}", e.getMessage());
                Platform.runLater(() -> showErrorAlert("Error", e.getMessage()));
            }
        }).start();
    }

    /**
     * Handle: Toggle search box visibility
     */
    @FXML
    private void handleToggleSearch(ActionEvent event) {
        boolean isVisible = searchBox.isVisible();
        searchBox.setVisible(!isVisible);
        searchBox.setManaged(!isVisible);
        if (!isVisible) {
            searchTextField.requestFocus();
        }
    }

    /**
     * Handle: Search pasien dengan keyword
     */
    @FXML
    private void handleSearch(ActionEvent event) {
        String keyword = searchTextField.getText().trim();
        if (keyword.isEmpty()) {
            showWarningAlert("Warning", "Masukkan keyword pencarian");
            return;
        }

        new Thread(() -> {
            try {
                log.info("Searching patients with keyword: {}", keyword);
                List<Patient> searchResults = httpClientService.searchPatients(keyword);
                Platform.runLater(() -> {
                    patientData.clear();
                    patientData.addAll(searchResults);
                    updateStatus("Hasil pencarian: " + searchResults.size() + " pasien ditemukan", 3000);
                    updateTotalPatientCount();
                });
            } catch (Exception e) {
                log.error("Error searching: {}", e.getMessage());
                Platform.runLater(() -> showErrorAlert("Error", e.getMessage()));
            }
        }).start();
    }

    /**
     * Handle: Reset search ke semua pasien
     */
    @FXML
    private void handleResetSearch(ActionEvent event) {
        searchTextField.clear();
        loadAllPatients();
    }

    /**
     * Handle: Open form untuk tambah pasien baru
     */
    @FXML
    private void handleOpenAddPatientForm(ActionEvent event) {
        try {
            log.info("Opening add patient form");
            openPatientFormDialog(null);
        } catch (Exception e) {
            log.error("Error opening form: {}", e.getMessage());
            showErrorAlert("Error", "Gagal membuka form");
        }
    }

    /**
     * Handle: Edit pasien
     */
    private void handleEditPatient(Patient patient) {
        try {
            log.info("Editing patient with ID: {}", patient.getId());
            openPatientFormDialog(patient);
        } catch (Exception e) {
            log.error("Error editing patient: {}", e.getMessage());
            showErrorAlert("Error", "Gagal membuka form edit");
        }
    }

    /**
     * Handle: Delete pasien dengan konfirmasi
     */
    private void handleDeletePatient(Patient patient) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Konfirmasi Hapus");
        confirmAlert.setHeaderText("Hapus Pasien?");
        confirmAlert.setContentText("Apakah Anda yakin ingin menghapus pasien: " + patient.getFullName() + "?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            new Thread(() -> {
                try {
                    log.info("Deleting patient with ID: {}", patient.getId());
                    httpClientService.deletePatient(patient.getId());
                    Platform.runLater(() -> {
                        showSuccessAlert("Success", "Pasien berhasil dihapus");
                        loadAllPatients();
                    });
                } catch (Exception e) {
                    log.error("Error deleting patient: {}", e.getMessage());
                    Platform.runLater(() -> showErrorAlert("Error", e.getMessage()));
                }
            }).start();
        }
    }

    /**
     * Handle: Show statistics
     */
    @FXML
    private void handleShowStatistics(ActionEvent event) {
        new Thread(() -> {
            try {
                long activeCount = httpClientService.countActivePatients();
                Platform.runLater(() -> {
                    Alert statsAlert = new Alert(Alert.AlertType.INFORMATION);
                    statsAlert.setTitle("Statistik Pasien");
                    statsAlert.setHeaderText("Statistik Manajemen Pasien");
                    statsAlert.setContentText("Total Pasien Aktif: " + activeCount);
                    statsAlert.showAndWait();
                });
            } catch (Exception e) {
                Platform.runLater(() -> showErrorAlert("Error", e.getMessage()));
            }
        }).start();
    }

    /**
     * Handle: Logout
     */
    @FXML
    private void handleLogout(ActionEvent event) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Logout");
        confirmAlert.setHeaderText("Logout dari Aplikasi?");
        confirmAlert.setContentText("Apakah Anda yakin ingin keluar?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Platform.exit();
        }
    }

    /**
     * Open dialog form untuk add/edit pasien
     * Polymorphism: method overload dengan nullable parameter
     */
    private void openPatientFormDialog(Patient existingPatient) throws IOException {
        log.info("Opening patient form dialog");

        // Create dialog
        Dialog<PatientDTO> dialog = new Dialog<>();
        dialog.setTitle(existingPatient == null ? "Tambah Pasien Baru" : "Edit Pasien");
        dialog.setHeaderText(existingPatient == null ? "Masukkan data pasien baru" : "Ubah data pasien");

        // Create form fields
        TextField nameField = new TextField();
        nameField.setPromptText("Nama lengkap");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Nomor telepon");
        TextField addressField = new TextField();
        addressField.setPromptText("Alamat");
        ComboBox<String> genderCombo = new ComboBox<>();
        genderCombo.setItems(FXCollections.observableArrayList("MALE", "FEMALE", "OTHER"));
        TextField idNumberField = new TextField();
        idNumberField.setPromptText("Nomor identitas");
        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Catatan medis (optional)");
        notesArea.setPrefRowCount(3);

        // Populate fields jika edit
        if (existingPatient != null) {
            nameField.setText(existingPatient.getFullName());
            emailField.setText(existingPatient.getEmail());
            phoneField.setText(existingPatient.getPhoneNumber());
            addressField.setText(existingPatient.getAddress());
            genderCombo.setValue(existingPatient.getGender());
            idNumberField.setText(existingPatient.getIdentityNumber());
            notesArea.setText(existingPatient.getMedicalNotes() != null ? existingPatient.getMedicalNotes() : "");
            idNumberField.setDisable(true); // ID number tidak bisa diubah
        }

        // Layout form
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setPadding(new javafx.geometry.Insets(10));

        formGrid.add(new Label("Nama Lengkap:"), 0, 0);
        formGrid.add(nameField, 1, 0);
        formGrid.add(new Label("Email:"), 0, 1);
        formGrid.add(emailField, 1, 1);
        formGrid.add(new Label("Telepon:"), 0, 2);
        formGrid.add(phoneField, 1, 2);
        formGrid.add(new Label("Alamat:"), 0, 3);
        formGrid.add(addressField, 1, 3);
        formGrid.add(new Label("Jenis Kelamin:"), 0, 4);
        formGrid.add(genderCombo, 1, 4);
        formGrid.add(new Label("Nomor Identitas:"), 0, 5);
        formGrid.add(idNumberField, 1, 5);
        formGrid.add(new Label("Catatan Medis:"), 0, 6);
        formGrid.add(notesArea, 1, 6);

        dialog.getDialogPane().setContent(formGrid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Handle submit
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                // Validasi
                if (nameField.getText().trim().isEmpty() || 
                    emailField.getText().trim().isEmpty() || 
                    phoneField.getText().trim().isEmpty() ||
                    genderCombo.getValue() == null) {
                    showWarningAlert("Validasi", "Semua field harus diisi");
                    return null;
                }

                PatientDTO dto = new PatientDTO();
                dto.setFullName(nameField.getText().trim());
                dto.setEmail(emailField.getText().trim());
                dto.setPhoneNumber(phoneField.getText().trim());
                dto.setAddress(addressField.getText().trim());
                dto.setGender(genderCombo.getValue());
                dto.setIdentityNumber(idNumberField.getText().trim());
                dto.setMedicalNotes(notesArea.getText().trim());
                dto.setDateOfBirth(LocalDateTime.now().minusYears(30)); // Default 30 tahun
                return dto;
            }
            return null;
        });

        Optional<PatientDTO> result = dialog.showAndWait();
        result.ifPresent(patientDTO -> {
            new Thread(() -> {
                try {
                    if (existingPatient == null) {
                        log.info("Adding new patient");
                        httpClientService.addPatient(patientDTO);
                    } else {
                        log.info("Updating patient with ID: {}", existingPatient.getId());
                        httpClientService.updatePatient(existingPatient.getId(), patientDTO);
                    }
                    Platform.runLater(() -> {
                        showSuccessAlert("Success", 
                            existingPatient == null ? "Pasien berhasil ditambahkan" : "Pasien berhasil diupdate");
                        loadAllPatients();
                    });
                } catch (Exception e) {
                    log.error("Error saving patient: {}", e.getMessage());
                    Platform.runLater(() -> showErrorAlert("Error", e.getMessage()));
                }
            }).start();
        });
    }

    /**
     * Helper: Update status message
     */
    private void updateStatus(String message, long clearAfterMs) {
        statusLabel.setText(message);
        if (clearAfterMs > 0) {
            new Thread(() -> {
                try {
                    Thread.sleep(clearAfterMs);
                    Platform.runLater(() -> statusLabel.setText("Ready"));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }

    /**
     * Helper: Update total patient count
     */
    private void updateTotalPatientCount() {
        totalPatientLabel.setText("Total: " + patientData.size());
    }

    /**
     * Helper: Show success alert
     */
    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Helper: Show warning alert
     */
    private void showWarningAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Helper: Show error alert
     */
    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
