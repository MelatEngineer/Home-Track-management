package com.hemotrack.model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Represents an administrative blood request submitted by a hospital.
 */
public class BloodRequest {
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_APPROVED = "Approved";
    public static final String STATUS_FULFILLED = "Fulfilled";
    public static final String STATUS_REJECTED = "Rejected";

    public static final List<String> VALID_STATUSES = Collections.unmodifiableList(
            Arrays.asList(STATUS_PENDING, STATUS_APPROVED, STATUS_FULFILLED, STATUS_REJECTED)
    );

    private String requestId;
    private String hospitalId;
    private String requestedBloodGroup;
    private int requestedQuantity;
    private LocalDate requestDate;
    private String status;

    public BloodRequest(String requestId, String hospitalId, String requestedBloodGroup,
                        int requestedQuantity, LocalDate requestDate, String status)
            throws HemoTrackException {
        setRequestId(requestId);
        setHospitalId(hospitalId);
        setRequestedBloodGroup(requestedBloodGroup);
        setRequestedQuantity(requestedQuantity);
        setRequestDate(requestDate);
        setStatus(status);
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) throws HemoTrackException {
        if (requestId == null || requestId.trim().isEmpty()) {
            throw new HemoTrackException("Request ID cannot be empty.");
        }
        this.requestId = requestId.trim();
    }

    public String getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(String hospitalId) throws HemoTrackException {
        if (hospitalId == null || hospitalId.trim().isEmpty()) {
            throw new HemoTrackException("Hospital ID is required.");
        }
        this.hospitalId = hospitalId.trim();
    }

    public String getRequestedBloodGroup() {
        return requestedBloodGroup;
    }

    public void setRequestedBloodGroup(String requestedBloodGroup) throws HemoTrackException {
        this.requestedBloodGroup = BloodUnit.validateBloodGroup(requestedBloodGroup);
    }

    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public void setRequestedQuantity(int requestedQuantity) throws HemoTrackException {
        if (requestedQuantity <= 0) {
            throw new HemoTrackException("Requested quantity must be greater than zero.");
        }
        this.requestedQuantity = requestedQuantity;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) throws HemoTrackException {
        if (requestDate == null) {
            throw new HemoTrackException("Request date is required.");
        }
        this.requestDate = requestDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) throws HemoTrackException {
        if (status == null || status.trim().isEmpty()) {
            throw new HemoTrackException("Request status cannot be empty.");
        }
        String matched = null;
        for (String valid : VALID_STATUSES) {
            if (valid.equalsIgnoreCase(status.trim())) {
                matched = valid;
                break;
            }
        }
        if (matched == null) {
            throw new HemoTrackException(
                    "Invalid status '" + status + "'. Allowed: " + VALID_STATUSES);
        }
        this.status = matched;
    }

    @Override
    public String toString() {
        return String.format("%s | Hospital: %s | %s | Qty: %d | Status: %s",
                requestId, hospitalId, requestedBloodGroup, requestedQuantity, status);
    }
}
