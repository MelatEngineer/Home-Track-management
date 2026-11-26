package com.hemotrack.model;

/**
 * Abstract base class representing a person in the HemoTrack system.
 * Demonstrates abstraction, encapsulation, and polymorphic behavior.
 */
public abstract class Person {
    private String id;
    private String fullName;
    private int age;
    private String gender;
    private String phoneNumber;
    private String address;

    public Person(String id, String fullName, int age, String gender,
                  String phoneNumber, String address) throws HemoTrackException {
        setId(id);
        setFullName(fullName);
        setAge(age);
        setGender(gender);
        setPhoneNumber(phoneNumber);
        setAddress(address);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) throws HemoTrackException {
        if (id == null || id.trim().isEmpty()) {
            throw new HemoTrackException("ID cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) throws HemoTrackException {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new HemoTrackException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) throws HemoTrackException {
        if (age <= 0 || age > 120) {
            throw new HemoTrackException("Age must be between 1 and 120.");
        }
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) throws HemoTrackException {
        if (gender == null || gender.trim().isEmpty()) {
            throw new HemoTrackException("Gender cannot be empty.");
        }
        this.gender = gender.trim();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) throws HemoTrackException {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new HemoTrackException("Phone number cannot be empty.");
        }
        this.phoneNumber = phoneNumber.trim();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) throws HemoTrackException {
        if (address == null || address.trim().isEmpty()) {
            throw new HemoTrackException("Address cannot be empty.");
        }
        this.address = address.trim();
    }

    /**
     * Polymorphic method implemented by subclasses to describe their role.
     */
    public abstract String getRoleDescription();

    /**
     * Returns a formatted summary string; subclasses may override to add details.
     */
    public String getDisplaySummary() {
        return String.format("%s | %s | %s | Phone: %s",
                id, fullName, getRoleDescription(), phoneNumber);
    }

    @Override
    public String toString() {
        return getDisplaySummary();
    }
}
