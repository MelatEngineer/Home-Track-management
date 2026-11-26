package com.hemotrack.model;

import java.time.LocalDate;

/**
 * Represents a registered blood donor. Inherits from Person.
 */
public class Donor extends Person {
    private String bloodGroup;
    private LocalDate registeredDate;

    public Donor(String id, String fullName, int age, String gender,
                 String phoneNumber, String address,
                 String bloodGroup, LocalDate registeredDate) throws HemoTrackException {
        super(id, fullName, age, gender, phoneNumber, address);
        setBloodGroup(bloodGroup);
        setRegisteredDate(registeredDate);
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) throws HemoTrackException {
        this.bloodGroup = BloodUnit.validateBloodGroup(bloodGroup);
    }

    public LocalDate getRegisteredDate() {
        return registeredDate;
    }

    public void setRegisteredDate(LocalDate registeredDate) throws HemoTrackException {
        if (registeredDate == null) {
            throw new HemoTrackException("Registered date is required.");
        }
        this.registeredDate = registeredDate;
    }

    @Override
    public String getRoleDescription() {
        return "Donor (" + bloodGroup + ")";
    }

    @Override
    public String getDisplaySummary() {
        return super.getDisplaySummary() + " | Registered: " + registeredDate;
    }
}
