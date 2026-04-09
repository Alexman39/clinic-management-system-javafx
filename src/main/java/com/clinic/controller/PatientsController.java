package com.clinic.controller;

import com.clinic.model.Appointment;
import com.clinic.model.Patient;
import com.clinic.util.DataStore;
import com.clinic.util.IDGenerator;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller for the patients screen.
 */
public class PatientsController {

    @FXML
    private TableView<Patient> patientsTable;

    @FXML
    private TableColumn<Patient, String> idColumn;

    @FXML
    private TableColumn<Patient, String> firstNameColumn;

    @FXML
    private TableColumn<Patient, String> lastNameColumn;

    @FXML
    private TableColumn<Patient, String> dobColumn;

    @FXML
    private TableColumn<Patient, String> phoneColumn;

    @FXML
    private TableColumn<Patient, String> emailColumn;

    @FXML
    private TextField searchField;

    private final DataStore dataStore = DataStore.getInstance();
    private FilteredList<Patient> filteredPatients;

    /**
     * Initializes the patients table and search behavior.
     */
    @FXML
    private void initialize() {
        patientsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setupTableColumns();
        setupFiltering();
        setupRowDoubleClick();
    }

    /**
     * Sets up the table columns.
     */
    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getId()));

        firstNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFirstName()));

        lastNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getLastName()));

        dobColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDateOfBirth().toString()));

        phoneColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPhone()));

        emailColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEmail()));
    }

    /**
     * Sets up real-time search filtering for patients.
     */
    private void setupFiltering() {
        filteredPatients = new FilteredList<>(dataStore.getPatients(), patient -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String searchText = newValue == null ? "" : newValue.trim().toLowerCase();

            filteredPatients.setPredicate(patient -> {
                if (searchText.isEmpty()) {
                    return true;
                }

                return patient.getId().toLowerCase().contains(searchText)
                        || patient.getFirstName().toLowerCase().contains(searchText)
                        || patient.getLastName().toLowerCase().contains(searchText);
            });
        });

        patientsTable.setItems(filteredPatients);
    }

    /**
     * Sets up double-click behavior to view patient appointment history.
     */
    private void setupRowDoubleClick() {
        patientsTable.setRowFactory(table -> {
            TableRow<Patient> row = new TableRow<>();

            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()
                        && event.getButton() == MouseButton.PRIMARY
                        && event.getClickCount() == 2) {
                    showPatientHistory(row.getItem());
                }
            });

            return row;
        });
    }

    /**
     * Opens the new patient dialog.
     */
    @FXML
    private void handleNewPatient() {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle("New Patient");
        dialog.setHeaderText("Enter patient details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First Name");

        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");

        DatePicker dobPicker = new DatePicker();
        dobPicker.setPromptText("Date of Birth");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(10,
                new Label("First Name"), firstNameField,
                new Label("Last Name"), lastNameField,
                new Label("Date of Birth"), dobPicker,
                new Label("Phone"), phoneField,
                new Label("Email"), emailField
        );

        dialog.getDialogPane().setContent(content);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.disableProperty().bind(
                Bindings.createBooleanBinding(() ->
                                firstNameField.getText().trim().isEmpty()
                                        || lastNameField.getText().trim().isEmpty()
                                        || dobPicker.getValue() == null
                                        || phoneField.getText().trim().isEmpty()
                                        || emailField.getText().trim().isEmpty(),
                        firstNameField.textProperty(),
                        lastNameField.textProperty(),
                        dobPicker.valueProperty(),
                        phoneField.textProperty(),
                        emailField.textProperty()
                )
        );

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                LocalDate dob = dobPicker.getValue();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();

                if (dob.isAfter(LocalDate.now())) {
                    showError("Date of birth cannot be in the future.");
                    return null;
                }

                if (!email.contains("@")) {
                    showError("Please enter a valid email address.");
                    return null;
                }

                if (phone.length() < 6) {
                    showError("Phone number must be at least 6 characters long.");
                    return null;
                }

                String nextPatientId = IDGenerator.getNextId(
                        "P",
                        dataStore.getPatients().stream().map(Patient::getId).toList()
                );

                return new Patient(
                        nextPatientId,
                        firstNameField.getText().trim(),
                        lastNameField.getText().trim(),
                        dob,
                        phone,
                        email
                );
            }
            return null;
        });

        Optional<Patient> result = dialog.showAndWait();

        result.ifPresent(patient -> {
            dataStore.getPatients().add(patient);
            dataStore.saveAllData();
            showInformation("Patient added successfully.");
        });
    }

    /**
     * Shows appointment history for the selected patient.
     *
     * @param patient the selected patient
     */
    private void showPatientHistory(Patient patient) {
        String historyText = dataStore.getAppointments().stream()
                .filter(appointment -> appointment.getPatientId().equals(patient.getId()))
                .map(this::formatAppointmentHistoryLine)
                .collect(Collectors.joining("\n"));

        if (historyText.isBlank()) {
            historyText = "No appointment history found for this patient.";
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Patient History");
        alert.setHeaderText(patient.getFirstName() + " " + patient.getLastName());
        alert.setContentText(historyText);
        alert.getDialogPane().setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        alert.showAndWait();
    }

    /**
     * Formats one appointment line for the history dialog.
     *
     * @param appointment the appointment to format
     * @return formatted appointment string
     */
    private String formatAppointmentHistoryLine(Appointment appointment) {
        String doctorName = "Unknown Doctor";

        if (dataStore.findDoctorById(appointment.getDoctorId()) != null) {
            doctorName = dataStore.findDoctorById(appointment.getDoctorId()).getFirstName()
                    + " "
                    + dataStore.findDoctorById(appointment.getDoctorId()).getLastName();
        }

        return appointment.getDate()
                + " | "
                + appointment.getStartTime()
                + " | Dr. "
                + doctorName
                + " | "
                + appointment.getStatus();
    }

    /**
     * Shows an information alert.
     *
     * @param message the message to display
     */
    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Patients");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Shows an error alert.
     *
     * @param message the message to display
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Patients");
        alert.setHeaderText("Input Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}