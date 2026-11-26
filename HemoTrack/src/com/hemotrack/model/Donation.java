package com.hemotrack.model;

import java.time.LocalDate;

/**
 * Represents a recorded blood donation associated with a registered donor.
 */
public class Donation {
    private String donationId;
    private String donorId;
    private String bloodGroup;
    private LocalDate donationDate;
    private int unitsCollected;
    private String notes;

    public Donation(String donationId, String donorId, String bloodGroup,
                    LocalDate donationDate, int unitsCollected, String notes)
            throws HemoTrackException {
        setDonationId(donationId);
        setDonorId(donorId);
        setBloodGroup(bloodGroup);
        setDonationDate(donationDate);
        setUnitsCollected(unitsCollected);
        setNotes(notes);
    }

    public String getDonationId() {
        return donationId;
    }

    public void setDonationId(String donationId) throws HemoTrackException {
        if (donationId == null || donationId.trim().isEmpty()) {
            throw new HemoTrackException("Donation ID cannot be empty.");
        }
        this.donationId = donationId.trim();
    }

    public String getDonorId() {
        return donorId;
    }

    public void setDonorId(String donorId) throws HemoTrackException {
        if (donorId == null || donorId.trim().isEmpty()) {
            throw new HemoTrackException("Donor ID is required for a donation.");
        }
        this.donorId = donorId.trim();
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) throws HemoTrackException {
        this.bloodGroup = BloodUnit.validateBloodGroup(bloodGroup);
    }

    public LocalDate getDonationDate() {
        return donationDate;
    }

    public void setDonationDate(LocalDate donationDate) throws HemoTrackException {
        if (donationDate == null) {
            throw new HemoTrackException("Donation date is required.");
        }
        this.donationDate = donationDate;
    }

    public int getUnitsCollected() {
        return unitsCollected;
    }

    public void setUnitsCollected(int unitsCollected) throws HemoTrackException {
        if (unitsCollected <= 0) {
            throw new HemoTrackException("Units collected must be a positive number.");
        }
        this.unitsCollected = unitsCollected;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = (notes == null) ? "" : notes.trim();
    }

    @Override
    public String toString() {
        return String.format("%s | Donor: %s | %s | Units: %d | Date: %s",
                donationId, donorId, bloodGroup, unitsCollected, donationDate);
    }
}
