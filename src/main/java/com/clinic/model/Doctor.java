package com.clinic.model;

/**
 * Represents a doctor in the clinic system.
 */
public class Doctor {

    private String id;
    private String firstName;
    private String lastName;
    private String specialty;
    private String phone;
    private String email;
    private int slotDurationMinutes;

    /**
     * Constructor for Doctor.
     */
    public Doctor(String id, String firstName, String lastName,
                  String specialty, String phone, String email,
                  int slotDurationMinutes) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialty = specialty;
        this.phone = phone;
        this.email = email;
        this.slotDurationMinutes = slotDurationMinutes;
    }

    // Getters and Setters

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getSlotDurationMinutes() { return slotDurationMinutes; }
    public void setSlotDurationMinutes(int slotDurationMinutes) {
        this.slotDurationMinutes = slotDurationMinutes;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (" + specialty + ")";
    }
}