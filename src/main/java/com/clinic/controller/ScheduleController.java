package com.clinic.controller;

import com.clinic.model.Doctor;
import com.clinic.model.DoctorSchedule;
import com.clinic.util.DataStore;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Optional;

/**
 * Controller for the schedules screen.
 */
public class ScheduleController {

    @FXML
    private ComboBox<Doctor> doctorComboBox;

    @FXML
    private TableView<DoctorSchedule> scheduleTable;

    @FXML
    private TableColumn<DoctorSchedule, String> dayColumn;

    @FXML
    private TableColumn<DoctorSchedule, String> startTimeColumn;

    @FXML
    private TableColumn<DoctorSchedule, String> endTimeColumn;

    @FXML
    private TableColumn<DoctorSchedule, String> slotDurationColumn;

    private final DataStore dataStore = DataStore.getInstance();
    private final ObservableList<DoctorSchedule> doctorSchedules = FXCollections.observableArrayList();

    /**
     * Initializes the schedules screen.
     */
    @FXML
    private void initialize() {
        scheduleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setupTableColumns();
        setupDoctorSelection();
        doctorComboBox.setItems(dataStore.getDoctors());
    }

    /**
     * Sets up table columns.
     */
    private void setupTableColumns() {
        dayColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDayOfWeek().toString()));

        startTimeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStartTime().toString()));

        endTimeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEndTime().toString()));

        slotDurationColumn.setCellValueFactory(cellData -> {
            Doctor doctor = dataStore.findDoctorById(cellData.getValue().getDoctorId());
            String duration = doctor == null ? "-" : String.valueOf(doctor.getSlotDurationMinutes());
            return new SimpleStringProperty(duration);
        });

        scheduleTable.setItems(doctorSchedules);
    }

    /**
     * Sets up doctor selection behavior.
     */
    private void setupDoctorSelection() {
        doctorComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldDoctor, newDoctor) -> {
            refreshScheduleTable();
        });
    }

    /**
     * Refreshes the table with schedules for the selected doctor.
     */
    private void refreshScheduleTable() {
        Doctor selectedDoctor = doctorComboBox.getValue();
        doctorSchedules.clear();

        if (selectedDoctor != null) {
            dataStore.getSchedules().stream()
                    .filter(schedule -> schedule.getDoctorId().equals(selectedDoctor.getId()))
                    .sorted((a, b) -> Integer.compare(a.getDayOfWeek().getValue(), b.getDayOfWeek().getValue()))
                    .forEach(doctorSchedules::add);
        }
    }

    /**
     * Handles adding a new working day for the selected doctor.
     */
    @FXML
    private void handleAddSchedule() {
        Doctor selectedDoctor = doctorComboBox.getValue();

        if (selectedDoctor == null) {
            showError("Please select a doctor first.");
            return;
        }

        Optional<DoctorSchedule> result = showScheduleDialog(selectedDoctor, null);

        result.ifPresent(schedule -> {
            boolean alreadyExists = dataStore.getSchedules().stream().anyMatch(existing ->
                    existing.getDoctorId().equals(schedule.getDoctorId())
                            && existing.getDayOfWeek().equals(schedule.getDayOfWeek())
            );

            if (alreadyExists) {
                showError("This doctor already has a schedule for that day.");
                return;
            }

            dataStore.getSchedules().add(schedule);
            dataStore.saveAllData();
            refreshScheduleTable();
            showInformation("Working day added successfully.");
        });
    }

    /**
     * Handles editing the selected schedule.
     */
    @FXML
    private void handleEditSchedule() {
        Doctor selectedDoctor = doctorComboBox.getValue();
        DoctorSchedule selectedSchedule = scheduleTable.getSelectionModel().getSelectedItem();

        if (selectedDoctor == null) {
            showError("Please select a doctor first.");
            return;
        }

        if (selectedSchedule == null) {
            showError("Please select a schedule row to edit.");
            return;
        }

        Optional<DoctorSchedule> result = showScheduleDialog(selectedDoctor, selectedSchedule);

        result.ifPresent(updatedSchedule -> {
            boolean duplicateDayExists = dataStore.getSchedules().stream().anyMatch(existing ->
                    existing != selectedSchedule
                            && existing.getDoctorId().equals(updatedSchedule.getDoctorId())
                            && existing.getDayOfWeek().equals(updatedSchedule.getDayOfWeek())
            );

            if (duplicateDayExists) {
                showError("This doctor already has another schedule for that day.");
                return;
            }

            selectedSchedule.setDayOfWeek(updatedSchedule.getDayOfWeek());
            selectedSchedule.setStartTime(updatedSchedule.getStartTime());
            selectedSchedule.setEndTime(updatedSchedule.getEndTime());

            dataStore.saveAllData();
            refreshScheduleTable();
            showInformation("Schedule updated successfully.");
        });
    }

    /**
     * Handles removing the selected schedule.
     */
    @FXML
    private void handleRemoveSchedule() {
        DoctorSchedule selectedSchedule = scheduleTable.getSelectionModel().getSelectedItem();

        if (selectedSchedule == null) {
            showError("Please select a schedule row to remove.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Remove Schedule");
        confirmAlert.setHeaderText("Confirm removal");
        confirmAlert.setContentText("Are you sure you want to remove this working day?");

        Optional<ButtonType> confirmation = confirmAlert.showAndWait();

        if (confirmation.isPresent() && confirmation.get() == ButtonType.OK) {
            dataStore.getSchedules().remove(selectedSchedule);
            dataStore.saveAllData();
            refreshScheduleTable();
            showInformation("Schedule removed successfully.");
        }
    }

    /**
     * Shows the schedule dialog for adding or editing a working day.
     *
     * @param doctor the selected doctor
     * @param existingSchedule the existing schedule or null for a new one
     * @return an optional schedule result
     */
    private Optional<DoctorSchedule> showScheduleDialog(Doctor doctor, DoctorSchedule existingSchedule) {
        Dialog<DoctorSchedule> dialog = new Dialog<>();
        dialog.setTitle(existingSchedule == null ? "Add Working Day" : "Edit Working Day");
        dialog.setHeaderText("Doctor: " + doctor.getFirstName() + " " + doctor.getLastName());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        ComboBox<DayOfWeek> dayComboBox = new ComboBox<>();
        dayComboBox.getItems().addAll(DayOfWeek.values());

        TextField startTimeField = new TextField();
        startTimeField.setPromptText("HH:mm");

        TextField endTimeField = new TextField();
        endTimeField.setPromptText("HH:mm");

        if (existingSchedule != null) {
            dayComboBox.setValue(existingSchedule.getDayOfWeek());
            startTimeField.setText(existingSchedule.getStartTime().toString());
            endTimeField.setText(existingSchedule.getEndTime().toString());
        }

        VBox content = new VBox(10,
                new Label("Day of Week"), dayComboBox,
                new Label("Start Time (HH:mm)"), startTimeField,
                new Label("End Time (HH:mm)"), endTimeField
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    DayOfWeek day = dayComboBox.getValue();
                    LocalTime startTime = LocalTime.parse(startTimeField.getText().trim());
                    LocalTime endTime = LocalTime.parse(endTimeField.getText().trim());

                    if (day == null) {
                        showError("Please select a day of the week.");
                        return null;
                    }

                    if (!endTime.isAfter(startTime)) {
                        showError("End time must be after start time.");
                        return null;
                    }

                    return new DoctorSchedule(
                            doctor.getId(),
                            day,
                            startTime,
                            endTime
                    );

                } catch (Exception e) {
                    showError("Please enter valid values. Time format must be HH:mm.");
                }
            }
            return null;
        });

        return dialog.showAndWait();
    }

    /**
     * Shows an information alert.
     *
     * @param message the message to display
     */
    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Schedules");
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
        alert.setTitle("Schedules");
        alert.setHeaderText("Input Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}