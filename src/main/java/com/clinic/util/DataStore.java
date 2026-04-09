package com.clinic.util;

import com.clinic.model.Appointment;
import com.clinic.model.Doctor;
import com.clinic.model.DoctorSchedule;
import com.clinic.model.Patient;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.DoctorRepository;
import com.clinic.repository.PatientRepository;
import com.clinic.repository.ScheduleRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton data store that keeps the application's in-memory state.
 * All controllers should read from and write to this store.
 */
public class DataStore {

    private static final DataStore instance = new DataStore();

    private final ObservableList<Doctor> doctors;
    private final ObservableList<Patient> patients;
    private final ObservableList<Appointment> appointments;
    private final List<DoctorSchedule> schedules;

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final ScheduleRepository scheduleRepository;

    /**
     * Private constructor for singleton pattern.
     */
    private DataStore() {
        this.doctors = FXCollections.observableArrayList();
        this.patients = FXCollections.observableArrayList();
        this.appointments = FXCollections.observableArrayList();
        this.schedules = new ArrayList<>();

        this.doctorRepository = new DoctorRepository();
        this.patientRepository = new PatientRepository();
        this.appointmentRepository = new AppointmentRepository();
        this.scheduleRepository = new ScheduleRepository();
    }

    /**
     * Returns the single instance of the DataStore.
     *
     * @return the DataStore instance
     */
    public static DataStore getInstance() {
        return instance;
    }

    /**
     * Loads all application data from CSV files into memory.
     * Load order: doctors -> patients -> schedules -> appointments
     */
    public void loadAllData() {
        try {
            doctors.setAll(doctorRepository.findAll());
            patients.setAll(patientRepository.findAll());

            schedules.clear();
            schedules.addAll(scheduleRepository.findAll());

            appointments.setAll(appointmentRepository.findAll());

            System.out.println("Data loaded successfully.");
            System.out.println("Doctors: " + doctors.size());
            System.out.println("Patients: " + patients.size());
            System.out.println("Schedules: " + schedules.size());
            System.out.println("Appointments: " + appointments.size());
        } catch (Exception e) {
            System.out.println("Unexpected error while loading data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Saves all in-memory data back to CSV files.
     */
    public void saveAllData() {
        try {
            doctorRepository.saveAll(doctors);
            patientRepository.saveAll(patients);
            scheduleRepository.saveAll(schedules);
            appointmentRepository.saveAll(appointments);

            System.out.println("Data saved successfully.");
        } catch (Exception e) {
            System.out.println("Unexpected error while saving data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public ObservableList<Doctor> getDoctors() {
        return doctors;
    }

    public ObservableList<Patient> getPatients() {
        return patients;
    }

    public ObservableList<Appointment> getAppointments() {
        return appointments;
    }

    public List<DoctorSchedule> getSchedules() {
        return schedules;
    }

    /**
     * Finds a doctor by ID.
     *
     * @param doctorId the doctor ID
     * @return the matching doctor, or null if not found
     */
    public Doctor findDoctorById(String doctorId) {
        return doctors.stream()
                .filter(doctor -> doctor.getId().equals(doctorId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Finds a patient by ID.
     *
     * @param patientId the patient ID
     * @return the matching patient, or null if not found
     */
    public Patient findPatientById(String patientId) {
        return patients.stream()
                .filter(patient -> patient.getId().equals(patientId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Finds a doctor schedule for a specific doctor and day.
     *
     * @param doctorId the doctor ID
     * @param dayOfWeek the day of week
     * @return the matching schedule, or null if none exists
     */
    public DoctorSchedule findSchedule(String doctorId, java.time.DayOfWeek dayOfWeek) {
        return schedules.stream()
                .filter(schedule -> schedule.getDoctorId().equals(doctorId)
                        && schedule.getDayOfWeek().equals(dayOfWeek))
                .findFirst()
                .orElse(null);
    }

}