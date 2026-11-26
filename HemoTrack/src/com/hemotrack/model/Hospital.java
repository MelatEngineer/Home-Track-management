package com.hemotrack.model;

/**
 * Independent class representing a registered hospital organization.
 */
public class Hospital {
    private String hospitalId;
    private String hospitalName;
    private String location;
    private String contactNumber;
    private String contactPerson;

    public Hospital(String hospitalId, String hospitalName, String location,
                    String contactNumber, String contactPerson) throws HemoTrackException {
        setHospitalId(hospitalId);
        setHospitalName(hospitalName);
        setLocation(location);
        setContactNumber(contactNumber);
        setContactPerson(contactPerson);
    }

    public String getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(String hospitalId) throws HemoTrackException {
        if (hospitalId == null || hospitalId.trim().isEmpty()) {
            throw new HemoTrackException("Hospital ID cannot be empty.");
        }
        this.hospitalId = hospitalId.trim();
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) throws HemoTrackException {
        if (hospitalName == null || hospitalName.trim().isEmpty()) {
            throw new HemoTrackException("Hospital name cannot be empty.");
        }
        this.hospitalName = hospitalName.trim();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) throws HemoTrackException {
        if (location == null || location.trim().isEmpty()) {
            throw new HemoTrackException("Hospital location cannot be empty.");
        }
        this.location = location.trim();
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) throws HemoTrackException {
        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            throw new HemoTrackException("Hospital contact number cannot be empty.");
        }
        this.contactNumber = contactNumber.trim();
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) throws HemoTrackException {
        if (contactPerson == null || contactPerson.trim().isEmpty()) {
            throw new HemoTrackException("Contact person cannot be empty.");
        }
        this.contactPerson = contactPerson.trim();
    }

    @Override
    public String toString() {
        return hospitalId + " - " + hospitalName + " (" + location + ")";
    }
}
