package com.hemotrack.model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Represents a unit/batch of blood in the blood bank inventory.
 */
public class BloodUnit {
    public static final List<String> VALID_BLOOD_GROUPS = Collections.unmodifiableList(
            Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    );

    private String unitId;
    private String bloodGroup;
    private int quantity;
    private LocalDate collectionDate;
    private LocalDate expiryDate;
    private String sourceDonationId;

    public BloodUnit(String unitId, String bloodGroup, int quantity,
                     LocalDate collectionDate, LocalDate expiryDate,
                     String sourceDonationId) throws HemoTrackException {
        setUnitId(unitId);
        setBloodGroup(bloodGroup);
        setQuantity(quantity);
        setCollectionAndExpiryDates(collectionDate, expiryDate);
        setSourceDonationId(sourceDonationId);
    }

    public static String validateBloodGroup(String bloodGroup) throws HemoTrackException {
        if (bloodGroup == null || bloodGroup.trim().isEmpty()) {
            throw new HemoTrackException("Blood group cannot be empty.");
        }
        String normalized = bloodGroup.trim().toUpperCase();
        if (!VALID_BLOOD_GROUPS.contains(normalized)) {
            throw new HemoTrackException(
                    "Invalid blood group '" + bloodGroup + "'. Allowed: " + VALID_BLOOD_GROUPS);
        }
        return normalized;
    }

    public String getUnitId() {
        return unitId;
    }

    public void setUnitId(String unitId) throws HemoTrackException {
        if (unitId == null || unitId.trim().isEmpty()) {
            throw new HemoTrackException("Blood unit ID cannot be empty.");
        }
        this.unitId = unitId.trim();
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) throws HemoTrackException {
        this.bloodGroup = validateBloodGroup(bloodGroup);
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) throws HemoTrackException {
        if (quantity <= 0) {
            throw new HemoTrackException("Blood unit quantity must be greater than zero.");
        }
        this.quantity = quantity;
    }

    public LocalDate getCollectionDate() {
        return collectionDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setCollectionAndExpiryDates(LocalDate collectionDate, LocalDate expiryDate)
            throws HemoTrackException {
        if (collectionDate == null || expiryDate == null) {
            throw new HemoTrackException("Collection date and expiry date are required.");
        }
        if (expiryDate.isBefore(collectionDate)) {
            throw new HemoTrackException("Expiry date cannot be earlier than collection date.");
        }
        this.collectionDate = collectionDate;
        this.expiryDate = expiryDate;
    }

    public String getSourceDonationId() {
        return sourceDonationId;
    }

    public void setSourceDonationId(String sourceDonationId) {
        this.sourceDonationId = (sourceDonationId == null) ? "" : sourceDonationId.trim();
    }

    public boolean isExpired() {
        return isExpired(LocalDate.now());
    }

    public boolean isExpired(LocalDate referenceDate) {
        return expiryDate.isBefore(referenceDate);
    }

    public boolean isApproachingExpiry(int daysThreshold) {
        return isApproachingExpiry(LocalDate.now(), daysThreshold);
    }

    public boolean isApproachingExpiry(LocalDate referenceDate, int daysThreshold) {
        if (isExpired(referenceDate)) {
            return false;
        }
        return !expiryDate.isAfter(referenceDate.plusDays(daysThreshold));
    }

    @Override
    public String toString() {
        return String.format("%s | %s | Qty: %d | Collected: %s | Expires: %s",
                unitId, bloodGroup, quantity, collectionDate, expiryDate);
    }
}
