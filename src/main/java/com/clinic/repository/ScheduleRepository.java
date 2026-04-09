package com.clinic.repository;

import com.clinic.model.DoctorSchedule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository responsible for reading and writing doctor schedules to CSV.
 */
public class ScheduleRepository {

    private static final Path FILE_PATH = Paths.get("data", "schedules.csv");
    private static final String HEADER = "doctorId;dayOfWeek;startTime;endTime";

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
            System.out.println("Error creating schedules.csv: " + e.getMessage());
        }
    }

    /**
     * Reads all doctor schedules from the CSV file.
     *
     * @return a list of schedules
     */
    public List<DoctorSchedule> findAll() {
        ensureFileExists();
        List<DoctorSchedule> schedules = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(FILE_PATH);

            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);

                try {
                    String[] parts = line.split(";", -1);

                    if (parts.length != 4) {
                        throw new IllegalArgumentException("Invalid schedule row length");
                    }

                    DoctorSchedule schedule = new DoctorSchedule(
                            parts[0],
                            DayOfWeek.valueOf(parts[1]),
                            LocalTime.parse(parts[2]),
                            LocalTime.parse(parts[3])
                    );

                    schedules.add(schedule);

                } catch (Exception e) {
                    System.out.println("Skipping malformed schedule row: " + line);
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading schedules.csv: " + e.getMessage());
        }

        return schedules;
    }

    /**
     * Writes all doctor schedules to the CSV file, replacing existing content.
     *
     * @param schedules the schedules to save
     */
    public void saveAll(List<DoctorSchedule> schedules) {
        ensureFileExists();
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        for (DoctorSchedule schedule : schedules) {
            String row = String.join(";",
                    schedule.getDoctorId(),
                    schedule.getDayOfWeek().name(),
                    schedule.getStartTime().toString(),
                    schedule.getEndTime().toString()
            );
            lines.add(row);
        }

        try {
            Files.write(FILE_PATH, lines);
        } catch (IOException e) {
            System.out.println("Error writing schedules.csv: " + e.getMessage());
        }
    }
}