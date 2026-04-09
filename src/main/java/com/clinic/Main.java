package com.clinic;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.Doctor;
import com.clinic.model.DoctorSchedule;
import com.clinic.model.Patient;
import com.clinic.util.DataStore;
import com.clinic.util.IDGenerator;
import com.clinic.util.SlotGenerator;
import com.clinic.util.Validator;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Entry point for the Clinic Management System application.
 */
public class Main extends Application {

    /**
     * Starts the JavaFX application.
     *
     * @param stage the primary stage
     */
    @Override
    public void start(Stage stage) {
        DataStore dataStore = DataStore.getInstance();
        dataStore.loadAllData();

        runTemporaryTests(dataStore);

        Label label = new Label("Clinic Management System");
        StackPane root = new StackPane(label);

        Scene scene = new Scene(root, 900, 600);

        stage.setTitle("Clinic Management System");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Runs temporary test logic for the model, repository, and utility layers.
     *
     * @param dataStore the shared application data store
     */
    private void runTemporaryTests(DataStore dataStore) {
        System.out.println("===== TEMPORARY SYSTEM TESTS =====");

        if (dataStore.getDoctors().isEmpty()) {
            String doctorId = IDGenerator.getNextId(
                    "D",
                    dataStore.getDoctors().stream().map(Doctor::getId).toList()
            );

            Doctor doctor = new Doctor(
                    doctorId,
                    "John",
                    "Smith",
                    "Cardiology",
                    "2101234567",
                    "john.smith@clinic.com",
                    30
            );

            dataStore.getDoctors().add(doctor);
            System.out.println("Added doctor: " + doctor);
        }

        if (dataStore.getPatients().isEmpty()) {
            String patientId = IDGenerator.getNextId(
                    "P",
                    dataStore.getPatients().stream().map(Patient::getId).toList()
            );

            Patient patient = new Patient(
                    patientId,
                    "Alex",
                    "Maniateas",
                    LocalDate.of(2000, 1, 15),
                    "6900000000",
                    "alex@email.com"
            );

            dataStore.getPatients().add(patient);
            System.out.println("Added patient: " + patient);
        }

        Doctor firstDoctor = dataStore.getDoctors().get(0);
        Patient firstPatient = dataStore.getPatients().get(0);

        boolean hasMondaySchedule = dataStore.getSchedules().stream().anyMatch(schedule ->
                schedule.getDoctorId().equals(firstDoctor.getId())
                        && schedule.getDayOfWeek() == DayOfWeek.MONDAY
        );

        if (!hasMondaySchedule) {
            DoctorSchedule schedule = new DoctorSchedule(
                    firstDoctor.getId(),
                    DayOfWeek.MONDAY,
                    LocalTime.of(9, 0),
                    LocalTime.of(13, 0)
            );

            dataStore.getSchedules().add(schedule);
            System.out.println("Added doctor schedule: " + schedule);
        }

        LocalDate nextMonday = LocalDate.now().with(java.time.temporal.TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));

        List<LocalTime> availableSlots = SlotGenerator.getAvailableSlots(firstDoctor, nextMonday);
        System.out.println("Available slots before booking: " + availableSlots);

        if (!availableSlots.isEmpty()) {
            LocalTime selectedSlot = availableSlots.get(0);

            String validationMessage = Validator.validateAppointmentBooking(
                    firstPatient.getId(),
                    firstDoctor,
                    nextMonday,
                    selectedSlot
            );

            if (validationMessage == null) {
                boolean appointmentAlreadyExists = dataStore.getAppointments().stream().anyMatch(appointment ->
                        appointment.getDoctorId().equals(firstDoctor.getId())
                                && appointment.getPatientId().equals(firstPatient.getId())
                                && appointment.getDate().equals(nextMonday)
                                && appointment.getStartTime().equals(selectedSlot)
                                && appointment.getStatus() == AppointmentStatus.SCHEDULED
                );

                if (!appointmentAlreadyExists) {
                    String appointmentId = IDGenerator.getNextId(
                            "A",
                            dataStore.getAppointments().stream().map(Appointment::getId).toList()
                    );

                    Appointment appointment = new Appointment(
                            appointmentId,
                            firstPatient.getId(),
                            firstDoctor.getId(),
                            nextMonday,
                            selectedSlot,
                            selectedSlot.plusMinutes(firstDoctor.getSlotDurationMinutes()),
                            AppointmentStatus.SCHEDULED,
                            "Temporary test appointment",
                            LocalDateTime.now().withSecond(0).withNano(0)
                    );

                    dataStore.getAppointments().add(appointment);
                    System.out.println("Added appointment: " + appointment.getId());
                } else {
                    System.out.println("Test appointment already exists. Skipping creation.");
                }
            } else {
                System.out.println("Validation failed: " + validationMessage);
            }
        }

        dataStore.saveAllData();

        List<LocalTime> updatedSlots = SlotGenerator.getAvailableSlots(firstDoctor, nextMonday);
        System.out.println("Available slots after booking: " + updatedSlots);

        String duplicateValidation = Validator.validateAppointmentBooking(
                firstPatient.getId(),
                firstDoctor,
                nextMonday,
                LocalTime.of(9, 0)
        );

        System.out.println("Duplicate booking validation result: " + duplicateValidation);
        System.out.println("===== END OF TEMPORARY TESTS =====");
    }

    /**
     * Main method that launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}