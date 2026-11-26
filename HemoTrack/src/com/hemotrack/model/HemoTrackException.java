package com.hemotrack.model;

/**
 * Custom checked exception for HemoTrack validation, business-rule,
 * and file-storage errors.
 */
public class HemoTrackException extends Exception {

    public HemoTrackException(String message) {
        super(message);
    }

    public HemoTrackException(String message, Throwable cause) {
        super(message, cause);
    }
}
