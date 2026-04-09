package com.clinic.repository;

import com.clinic.model.Doctor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository responsible for reading and writing doctor data to CSV.
 */
public class DoctorRepository {

    private static final Path FILE_PATH = Paths.get("data", "doctors.csv");
    private static final String HEADER = "id;firstName;lastName;specialty;phone;email;slotDurationMinutes";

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
            System.out.println("Error creating doctors.csv: " + e.getMessage());
        }
    }

    /**
     * Reads all doctors from the CSV file.
     *
     * @return a list of doctors
     */
    public List<Doctor> findAll() {
        ensureFileExists();
        List<Doctor> doctors = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(FILE_PATH);

            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);

                try {
                    String[] parts = line.split(";", -1);

                    if (parts.length != 7) {
                        throw new IllegalArgumentException("Invalid doctor row length");
                    }

                    Doctor doctor = new Doctor(
                            parts[0],
                            parts[1],
                            parts[2],
                            parts[3],
                            parts[4],
                            parts[5],
                            Integer.parseInt(parts[6])
                    );

                    doctors.add(doctor);

                } catch (Exception e) {
                    System.out.println("Skipping malformed doctor row: " + line);
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading doctors.csv: " + e.getMessage());
        }

        return doctors;
    }

    /**
     * Writes all doctors to the CSV file, replacing existing content.
     *
     * @param doctors the doctors to save
     */
    public void saveAll(List<Doctor> doctors) {
        ensureFileExists();
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        for (Doctor doctor : doctors) {
            String row = String.join(";",
                    doctor.getId(),
                    doctor.getFirstName(),
                    doctor.getLastName(),
                    doctor.getSpecialty(),
                    doctor.getPhone(),
                    doctor.getEmail(),
                    String.valueOf(doctor.getSlotDurationMinutes())
            );
            lines.add(row);
        }

        try {
            Files.write(FILE_PATH, lines);
        } catch (IOException e) {
            System.out.println("Error writing doctors.csv: " + e.getMessage());
        }
    }
}