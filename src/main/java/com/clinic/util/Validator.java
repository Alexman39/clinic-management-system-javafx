package com.clinic.util;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.Doctor;
import com.clinic.model.DoctorSchedule;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Utility class for validating clinic data and appointment bookings.
 */
public class Validator {

    /**
     * Validates whether an appointment can be booked.
     *
     * @param patientId the patient ID
     * @param doctor the doctor
     * @param date the appointment date
     * @param startTime the appointment start time
     * @return null if valid, otherwise an error message
     */
    public static String validateAppointmentBooking(String patientId, Doctor doctor,
                                                    LocalDate date, LocalTime startTime) {
        DataStore dataStore = DataStore.getInstance();

        if (doctor == null) {
            return "Doctor selection is required.";
        }

        if (patientId == null || patientId.isBlank()) {
            return "Patient selection is required.";
        }

        if (date == null) {
            return "Appointment date is required.";
        }

        if (startTime == null) {
            return "Appointment time is required.";
        }

        if (!DateHelper.isTodayOrFuture(date)) {
            return "Appointment date must be today or in the future.";
        }

        DoctorSchedule matchingSchedule = null;

        for (DoctorSchedule schedule : dataStore.getSchedules()) {
            if (schedule.getDoctorId().equals(doctor.getId())
                    && schedule.getDayOfWeek().equals(date.getDayOfWeek())) {
                matchingSchedule = schedule;
                break;
            }
        }

        if (matchingSchedule == null) {
            return "Doctor is not scheduled to work on the selected day.";
        }

        LocalTime endTime = startTime.plusMinutes(doctor.getSlotDurationMinutes());

        boolean withinWorkingHours =
                !startTime.isBefore(matchingSchedule.getStartTime())
                        && !endTime.isAfter(matchingSchedule.getEndTime());

        if (!withinWorkingHours) {
            return "Selected time is outside the doctor's working hours.";
        }

        for (Appointment appointment : dataStore.getAppointments()) {
            if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
                continue;
            }

            boolean sameDoctorConflict =
                    appointment.getDoctorId().equals(doctor.getId())
                            && appointment.getDate().equals(date)
                            && appointment.getStartTime().equals(startTime);

            if (sameDoctorConflict) {
                return "The doctor already has an appointment at that time.";
            }

            boolean samePatientConflict =
                    appointment.getPatientId().equals(patientId)
                            && appointment.getDate().equals(date)
                            && appointment.getStartTime().equals(startTime);

            if (samePatientConflict) {
                return "The patient already has an appointment at that time.";
            }
        }

        return null;
    }
}