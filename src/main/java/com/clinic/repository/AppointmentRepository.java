package com.clinic.repository;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository responsible for reading and writing appointment data to CSV.
 */
public class AppointmentRepository {

    private static final Path FILE_PATH = Paths.get("data", "appointments.csv");
    private static final String HEADER = "id;patientId;doctorId;date;startTime;endTime;status;notes;createdAt";

    /**
     * Creates the CSV file with header row if it does not already exist.
     */
    public void ensureFileExists() {
        try {
            if (Files.notExists(FILE_PATH.getParent())) {
                Files.createDirectories(FILE_PATH.getParent());
            }

            if (Files.notExists(FILE_PATH)) {
                Files.writeString(FILE_PATH, HEADER + System.lineSeparator(),
                        StandardOpenOption.CREATE);
            }
        } catch (IOException e) {
            System.out.println("Error creating appointments.csv: " + e.getMessage());
        }
    }

    /**
     * Reads all appointments from the CSV file.
     *
     * @return a list of appointments
     */
    public List<Appointment> findAll() {
        ensureFileExists();
        List<Appointment> appointments = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(FILE_PATH);

            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);

                try {
                    String[] parts = line.split(";", -1);

                    if (parts.length != 9) {
                        throw new IllegalArgumentException("Invalid appointment row length");
                    }

                    Appointment appointment = new Appointment(
                            parts[0],
                            parts[1],
                            parts[2],
                            LocalDate.parse(parts[3]),
                            LocalTime.parse(parts[4]),
                            LocalTime.parse(parts[5]),
                            AppointmentStatus.valueOf(parts[6]),
                            parts[7],
                            LocalDateTime.parse(parts[8])
                    );

                    appointments.add(appointment);

                } catch (Exception e) {
                    System.out.println("Skipping malformed appointment row: " + line);
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading appointments.csv: " + e.getMessage());
        }

        return appointments;
    }

    /**
     * Writes all appointments to the CSV file, replacing existing content.
     *
     * @param appointments the appointments to save
     */
    public void saveAll(List<Appointment> appointments) {
        ensureFileExists();
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        for (Appointment appointment : appointments) {
            String safeNotes = appointment.getNotes() == null ? "" : appointment.getNotes().replace(";", ",");

            String row = String.join(";",
                    appointment.getId(),
                    appointment.getPatientId(),
                    appointment.getDoctorId(),
                    appointment.getDate().toString(),
                    appointment.getStartTime().toString(),
                    appointment.getEndTime().toString(),
                    appointment.getStatus().name(),
                    safeNotes,
                    appointment.getCreatedAt().toString()
            );
            lines.add(row);
        }

        try {
            Files.write(FILE_PATH, lines);
        } catch (IOException e) {
            System.out.println("Error writing appointments.csv: " + e.getMessage());
        }
    }
}