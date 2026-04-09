package com.clinic.repository;

import com.clinic.model.Patient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository responsible for reading and writing patient data to CSV.
 */
public class PatientRepository {

    private static final Path FILE_PATH = Paths.get("data", "patients.csv");
    private static final String HEADER = "id;firstName;lastName;dateOfBirth;phone;email";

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
            System.out.println("Error creating patients.csv: " + e.getMessage());
        }
    }

    /**
     * Reads all patients from the CSV file.
     *
     * @return a list of patients
     */
    public List<Patient> findAll() {
        ensureFileExists();
        List<Patient> patients = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(FILE_PATH);

            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);

                try {
                    String[] parts = line.split(";", -1);

                    if (parts.length != 6) {
                        throw new IllegalArgumentException("Invalid patient row length");
                    }

                    Patient patient = new Patient(
                            parts[0],
                            parts[1],
                            parts[2],
                            LocalDate.parse(parts[3]),
                            parts[4],
                            parts[5]
                    );

                    patients.add(patient);

                } catch (Exception e) {
                    System.out.println("Skipping malformed patient row: " + line);
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading patients.csv: " + e.getMessage());
        }

        return patients;
    }

    /**
     * Writes all patients to the CSV file, replacing existing content.
     *
     * @param patients the patients to save
     */
    public void saveAll(List<Patient> patients) {
        ensureFileExists();
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        for (Patient patient : patients) {
            String row = String.join(";",
                    patient.getId(),
                    patient.getFirstName(),
                    patient.getLastName(),
                    patient.getDateOfBirth().toString(),
                    patient.getPhone(),
                    patient.getEmail()
            );
            lines.add(row);
        }

        try {
            Files.write(FILE_PATH, lines);
        } catch (IOException e) {
            System.out.println("Error writing patients.csv: " + e.getMessage());
        }
    }
}