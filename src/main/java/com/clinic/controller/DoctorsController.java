package com.clinic.controller;

import com.clinic.model.Doctor;
import com.clinic.model.DoctorSchedule;
import com.clinic.util.DataStore;
import com.clinic.util.IDGenerator;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller for the doctors screen.
 */
public class DoctorsController {

    @FXML
    private TableView<Doctor> doctorsTable;

    @FXML
    private TableColumn<Doctor, String> idColumn;

    @FXML
    private TableColumn<Doctor, String> firstNameColumn;

    @FXML
    private TableColumn<Doctor, String> lastNameColumn;

    @FXML
    private TableColumn<Doctor, String> specialtyColumn;

    @FXML
    private TableColumn<Doctor, String> phoneColumn;

    @FXML
    private TableColumn<Doctor, String> emailColumn;

    @FXML
    private TableColumn<Doctor, String> slotDurationColumn;

    @FXML
    private TextField searchField;

    private final DataStore dataStore = DataStore.getInstance();
    private FilteredList<Doctor> filteredDoctors;

    /**
     * Initializes the doctors screen.
     */
    @FXML
    private void initialize() {
        doctorsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setupTableColumns();
        setupFiltering();
        setupRowDoubleClick();
    }

    /**
     * Sets up the doctors table columns.
     */
    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getId()));

        firstNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFirstName()));

        lastNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getLastName()));

        specialtyColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getSpecialty()));

        phoneColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPhone()));

        emailColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEmail()));

        slotDurationColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getSlotDurationMinutes())));
    }

    /**
     * Sets up real-time filtering for doctors.
     */
    private void setupFiltering() {
        filteredDoctors = new FilteredList<>(dataStore.getDoctors(), doctor -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String searchText = newValue == null ? "" : newValue.trim().toLowerCase();

            filteredDoctors.setPredicate(doctor -> {
                if (searchText.isEmpty()) {
                    return true;
                }

                return doctor.getId().toLowerCase().contains(searchText)
                        || doctor.getFirstName().toLowerCase().contains(searchText)
                        || doctor.getLastName().toLowerCase().contains(searchText)
                        || doctor.getSpecialty().toLowerCase().contains(searchText);
            });
        });

        doctorsTable.setItems(filteredDoctors);
    }

    /**
     * Sets up double-click behavior to view a doctor's weekly schedule.
     */
    private void setupRowDoubleClick() {
        doctorsTable.setRowFactory(table -> {
            TableRow<Doctor> row = new TableRow<>();

            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()
                        && event.getButton() == MouseButton.PRIMARY
                        && event.getClickCount() == 2) {
                    showDoctorSchedule(row.getItem());
                }
            });

            return row;
        });
    }

    /**
     * Opens a dialog to add a new doctor.
     */
    @FXML
    private void handleNewDoctor() {
        Dialog<Doctor> dialog = new Dialog<>();
        dialog.setTitle("New Doctor");
        dialog.setHeaderText("Enter doctor details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First Name");

        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");

        TextField specialtyField = new TextField();
        specialtyField.setPromptText("Specialty");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        TextField slotDurationField = new TextField();
        slotDurationField.setPromptText("Slot Duration in Minutes");

        VBox content = new VBox(10,
                new Label("First Name"), firstNameField,
                new Label("Last Name"), lastNameField,
                new Label("Specialty"), specialtyField,
                new Label("Phone"), phoneField,
                new Label("Email"), emailField,
                new Label("Slot Duration (minutes)"), slotDurationField
        );

        dialog.getDialogPane().setContent(content);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.disableProperty().bind(
                Bindings.createBooleanBinding(() ->
                                firstNameField.getText().trim().isEmpty()
                                        || lastNameField.getText().trim().isEmpty()
                                        || specialtyField.getText().trim().isEmpty()
                                        || phoneField.getText().trim().isEmpty()
                                        || emailField.getText().trim().isEmpty()
                                        || slotDurationField.getText().trim().isEmpty(),
                        firstNameField.textProperty(),
                        lastNameField.textProperty(),
                        specialtyField.textProperty(),
                        phoneField.textProperty(),
                        emailField.textProperty(),
                        slotDurationField.textProperty()
                )
        );

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String email = emailField.getText().trim();
                    String phone = phoneField.getText().trim();
                    int slotDuration = Integer.parseInt(slotDurationField.getText().trim());

                    if (!email.contains("@")) {
                        showError("Please enter a valid email address.");
                        return null;
                    }

                    if (phone.length() < 6) {
                        showError("Phone number must be at least 6 characters long.");
                        return null;
                    }

                    if (slotDuration <= 0) {
                        showError("Slot duration must be greater than 0.");
                        return null;
                    }

                    String nextDoctorId = IDGenerator.getNextId(
                            "D",
                            dataStore.getDoctors().stream().map(Doctor::getId).toList()
                    );

                    return new Doctor(
                            nextDoctorId,
                            firstNameField.getText().trim(),
                            lastNameField.getText().trim(),
                            specialtyField.getText().trim(),
                            phone,
                            email,
                            slotDuration
                    );
                } catch (NumberFormatException e) {
                    showError("Slot duration must be a valid number.");
                }
            }
            return null;
        });

        Optional<Doctor> result = dialog.showAndWait();

        result.ifPresent(doctor -> {
            dataStore.getDoctors().add(doctor);
            dataStore.saveAllData();
            showInformation("Doctor added successfully.");
        });
    }

    /**
     * Shows a doctor's weekly schedule in an alert dialog.
     *
     * @param doctor the selected doctor
     */
    private void showDoctorSchedule(Doctor doctor) {
        String scheduleText = dataStore.getSchedules().stream()
                .filter(schedule -> schedule.getDoctorId().equals(doctor.getId()))
                .map(this::formatScheduleLine)
                .collect(Collectors.joining("\n"));

        if (scheduleText.isBlank()) {
            scheduleText = "No weekly schedule found for this doctor.";
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Doctor Schedule");
        alert.setHeaderText("Dr. " + doctor.getFirstName() + " " + doctor.getLastName());
        alert.setContentText(scheduleText);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }

    /**
     * Formats one weekly schedule line.
     *
     * @param schedule the schedule entry
     * @return formatted schedule string
     */
    private String formatScheduleLine(DoctorSchedule schedule) {
        return schedule.getDayOfWeek()
                + " | "
                + schedule.getStartTime()
                + " - "
                + schedule.getEndTime();
    }

    /**
     * Shows an information alert.
     *
     * @param message the message to display
     */
    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Doctors");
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
        alert.setTitle("Doctors");
        alert.setHeaderText("Input Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}