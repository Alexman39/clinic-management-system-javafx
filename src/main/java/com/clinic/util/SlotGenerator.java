package com.clinic.util;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.Doctor;
import com.clinic.model.DoctorSchedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for generating available appointment slots for doctors.
 */
public class SlotGenerator {

    /**
     * Returns all available slot start times for a doctor on a given date.
     *
     * @param doctor the doctor
     * @param date the date to check
     * @return list of available slot start times
     */
    public static List<LocalTime> getAvailableSlots(Doctor doctor, LocalDate date) {
        DataStore dataStore = DataStore.getInstance();
        List<LocalTime> availableSlots = new ArrayList<>();

        DoctorSchedule matchingSchedule = null;

        for (DoctorSchedule schedule : dataStore.getSchedules()) {
            if (schedule.getDoctorId().equals(doctor.getId())
                    && schedule.getDayOfWeek().equals(date.getDayOfWeek())) {
                matchingSchedule = schedule;
                break;
            }
        }

        if (matchingSchedule == null) {
            return availableSlots;
        }

        LocalTime current = matchingSchedule.getStartTime();
        LocalTime endBoundary = matchingSchedule.getEndTime();

        while (!current.plusMinutes(doctor.getSlotDurationMinutes()).isAfter(endBoundary)) {
            availableSlots.add(current);
            current = current.plusMinutes(doctor.getSlotDurationMinutes());
        }

        availableSlots.removeIf(slot ->
                dataStore.getAppointments().stream().anyMatch(appointment ->
                        appointment.getDoctorId().equals(doctor.getId())
                                && appointment.getDate().equals(date)
                                && appointment.getStartTime().equals(slot)
                                && appointment.getStatus() == AppointmentStatus.SCHEDULED
                )
        );

        return availableSlots;
    }
}