package com.clinic.controller;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
import com.clinic.util.DataStore;
import com.clinic.util.IDGenerator;
import com.clinic.util.SlotGenerator;
import com.clinic.util.Validator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the appointments screen.
 */
public class AppointmentsController {

    @FXML
    private TableView<Appointment> appointmentsTable;

    @FXML
    private TableColumn<Appointment, String> idColumn;

    @FXML
    private TableColumn<Appointment, String> patientColumn;

    @FXML
    private TableColumn<Appointment, String> doctorColumn;

    @FXML
    private TableColumn<Appointment, String> dateColumn;

    @FXML
    private TableColumn<Appointment, String> timeColumn;

    @FXML
    private TableColumn<Appointment, String> statusColumn;

    @FXML
    private TableColumn<Appointment, String> notesColumn;

    @FXML
    private DatePicker dateFilterPicker;

    @FXML
    private ComboBox<Doctor> doctorFilterComboBox;

    @FXML
    private ComboBox<String> statusFilterComboBox;

    private final DataStore dataStore = DataStore.getInstance();
    private FilteredList<Appointment> filteredAppointments;

    /**
     * Initializes the appointments screen.
     */
    @FXML
    private void initialize() {
        appointmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setupTableColumns();
        setupFilters();
        setupFilteredData();
    }

    /**
     * Sets up table columns.
     */
    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getId()));

        patientColumn.setCellValueFactory(cellData -> {
            Patient patient = dataStore.findPatientById(cellData.getValue().getPatientId());
            String name = patient == null
                    ? "Unknown Patient"
                    : patient.getFirstName() + " " + patient.getLastName();
            return new SimpleStringProperty(name);
        });

        doctorColumn.setCellValueFactory(cellData -> {
            Doctor doctor = dataStore.findDoctorById(cellData.getValue().getDoctorId());
            String name = doctor == null
                    ? "Unknown Doctor"
                    : "Dr. " + doctor.getFirstName() + " " + doctor.getLastName();
            return new SimpleStringProperty(name);
        });

        dateColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDate().toString()));

        timeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getStartTime() + " - " + cellData.getValue().getEndTime()
                ));

        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus().name()));

        notesColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNotes() == null ? "" : cellData.getValue().getNotes()));
    }

    /**
     * Sets up filter controls.
     */
    private void setupFilters() {
        dateFilterPicker.setValue(LocalDate.now());

        doctorFilterComboBox.setItems(FXCollections.observableArrayList());
        doctorFilterComboBox.getItems().add(null);
        doctorFilterComboBox.getItems().addAll(dataStore.getDoctors());

        statusFilterComboBox.setItems(FXCollections.observableArrayList());
        statusFilterComboBox.getItems().add("ALL");
        for (AppointmentStatus status : AppointmentStatus.values()) {
            statusFilterComboBox.getItems().add(status.name());
        }
        statusFilterComboBox.setValue("ALL");
    }

    /**
     * Sets up filtered appointment data and listeners.
     */
    private void setupFilteredData() {
        filteredAppointments = new FilteredList<>(dataStore.getAppointments(), appointment -> true);
        appointmentsTable.setItems(filteredAppointments);

        dateFilterPicker.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters());
        doctorFilterComboBox.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters());
        statusFilterComboBox.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters());

        applyFilters();
    }

    /**
     * Applies current filters to the appointments table.
     */
    private void applyFilters() {
        LocalDate selectedDate = dateFilterPicker.getValue();
        Doctor selectedDoctor = doctorFilterComboBox.getValue();
        String selectedStatus = statusFilterComboBox.getValue();

        filteredAppointments.setPredicate(appointment -> {
            boolean matchesDate = selectedDate == null || appointment.getDate().equals(selectedDate);

            boolean matchesDoctor = selectedDoctor == null
                    || appointment.getDoctorId().equals(selectedDoctor.getId());

            boolean matchesStatus = selectedStatus == null
                    || selectedStatus.equals("ALL")
                    || appointment.getStatus().name().equals(selectedStatus);

            return matchesDate && matchesDoctor && matchesStatus;
        });
    }

    /**
     * Clears all filters.
     */
    @FXML
    private void handleClearFilters() {
        dateFilterPicker.setValue(LocalDate.now());
        doctorFilterComboBox.setValue(null);
        statusFilterComboBox.setValue("ALL");
        applyFilters();
    }

    /**
     * Opens the new appointment booking dialog.
     */
    @FXML
    private void handleNewAppointment() {
        Dialog<Appointment> dialog = new Dialog<>();
        dialog.setTitle("New Appointment");
        dialog.setHeaderText("Book a new appointment");

        ButtonType saveButtonType = new ButtonType("Book", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        ComboBox<Doctor> doctorComboBox = new ComboBox<>(dataStore.getDoctors());
        doctorComboBox.setPromptText("Select doctor");

        DatePicker datePicker = new DatePicker(LocalDate.now());

        ComboBox<LocalTime> slotComboBox = new ComboBox<>();
        slotComboBox.setPromptText("Select available slot");

        ComboBox<Patient> patientComboBox = new ComboBox<>(dataStore.getPatients());
        patientComboBox.setPromptText("Select patient");

        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Optional notes");
        notesArea.setPrefRowCount(3);

        doctorComboBox.valueProperty().addListener((obs, oldValue, newValue) ->
                refreshAvailableSlots(doctorComboBox, datePicker, slotComboBox));

        datePicker.valueProperty().addListener((obs, oldValue, newValue) ->
                refreshAvailableSlots(doctorComboBox, datePicker, slotComboBox));

        VBox content = new VBox(10,
                new Label("Doctor"), doctorComboBox,
                new Label("Date"), datePicker,
                new Label("Available Slots"), slotComboBox,
                new Label("Patient"), patientComboBox,
                new Label("Notes"), notesArea
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Doctor selectedDoctor = doctorComboBox.getValue();
                LocalDate selectedDate = datePicker.getValue();
                LocalTime selectedSlot = slotComboBox.getValue();
                Patient selectedPatient = patientComboBox.getValue();

                if (selectedDoctor == null) {
                    showError("Please select a doctor.");
                    return null;
                }

                if (selectedDate == null) {
                    showError("Please select a date.");
                    return null;
                }

                if (selectedSlot == null) {
                    showError("Please select an available slot.");
                    return null;
                }

                if (selectedPatient == null) {
                    showError("Please select a patient.");
                    return null;
                }

                String validationMessage = Validator.validateAppointmentBooking(
                        selectedPatient.getId(),
                        selectedDoctor,
                        selectedDate,
                        selectedSlot
                );

                if (validationMessage != null) {
                    showError(validationMessage);
                    return null;
                }

                String nextAppointmentId = IDGenerator.getNextId(
                        "A",
                        dataStore.getAppointments().stream().map(Appointment::getId).toList()
                );

                return new Appointment(
                        nextAppointmentId,
                        selectedPatient.getId(),
                        selectedDoctor.getId(),
                        selectedDate,
                        selectedSlot,
                        selectedSlot.plusMinutes(selectedDoctor.getSlotDurationMinutes()),
                        AppointmentStatus.SCHEDULED,
                        notesArea.getText().trim(),
                        LocalDateTime.now().withSecond(0).withNano(0)
                );
            }
            return null;
        });

        Optional<Appointment> result = dialog.showAndWait();

        result.ifPresent(appointment -> {
            dataStore.getAppointments().add(appointment);
            dataStore.saveAllData();
            applyFilters();
            showInformation("Appointment booked successfully.");
        });
    }

    /**
     * Refreshes available slots based on selected doctor and date.
     *
     * @param doctorComboBox the doctor combo box
     * @param datePicker the date picker
     * @param slotComboBox the slot combo box
     */
    private void refreshAvailableSlots(ComboBox<Doctor> doctorComboBox,
                                       DatePicker datePicker,
                                       ComboBox<LocalTime> slotComboBox) {
        Doctor selectedDoctor = doctorComboBox.getValue();
        LocalDate selectedDate = datePicker.getValue();

        slotComboBox.getItems().clear();

        if (selectedDoctor != null && selectedDate != null) {
            List<LocalTime> slots = SlotGenerator.getAvailableSlots(selectedDoctor, selectedDate);
            slotComboBox.getItems().addAll(slots);
        }
    }

    /**
     * Cancels the selected appointment by updating its status.
     */
    @FXML
    private void handleCancelAppointment() {
        Appointment selectedAppointment = appointmentsTable.getSelectionModel().getSelectedItem();

        if (selectedAppointment == null) {
            showError("Please select an appointment to cancel.");
            return;
        }

        if (selectedAppointment.getStatus() != AppointmentStatus.SCHEDULED) {
            showError("Only scheduled appointments can be cancelled.");
            return;
        }

        ChoiceDialog<AppointmentStatus> dialog = new ChoiceDialog<>(
                AppointmentStatus.CANCELLED_BY_PATIENT,
                AppointmentStatus.CANCELLED_BY_PATIENT,
                AppointmentStatus.CANCELLED_BY_CLINIC
        );

        dialog.setTitle("Cancel Appointment");
        dialog.setHeaderText("Choose cancellation type");
        dialog.setContentText("Cancellation status:");

        Optional<AppointmentStatus> result = dialog.showAndWait();

        result.ifPresent(status -> {
            selectedAppointment.setStatus(status);
            dataStore.saveAllData();
            appointmentsTable.refresh();
            applyFilters();
            showInformation("Appointment cancelled successfully.");
        });
    }

    /**
     * Shows an information alert.
     *
     * @param message the message to display
     */
    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Appointments");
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
        alert.setTitle("Appointments");
        alert.setHeaderText("Action Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}