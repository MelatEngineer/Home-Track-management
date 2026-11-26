package com.hemotrack.service;

import com.hemotrack.model.HemoTrackException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collection;

/**
 * Shared validation and ID-generation helper methods for service classes.
 */
public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static String requireNonEmpty(String value, String fieldName) throws HemoTrackException {
        if (value == null || value.trim().isEmpty()) {
            throw new HemoTrackException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static int parsePositiveInt(String text, String fieldName) throws HemoTrackException {
        String cleaned = requireNonEmpty(text, fieldName);
        try {
            int value = Integer.parseInt(cleaned);
            if (value <= 0) {
                throw new HemoTrackException(fieldName + " must be a positive number.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new HemoTrackException(fieldName + " must be a valid whole number.");
        }
    }

    public static LocalDate parseDate(String text, String fieldName) throws HemoTrackException {
        String cleaned = requireNonEmpty(text, fieldName);
        try {
            return LocalDate.parse(cleaned);
        } catch (DateTimeParseException e) {
            throw new HemoTrackException(
                    fieldName + " must use YYYY-MM-DD format (e.g., 2026-11-26).");
        }
    }

    public static String generateNextId(String prefix, Collection<String> existingIds) {
        int maxNumber = 1000;
        String dashPrefix = prefix + "-";
        for (String id : existingIds) {
            if (id != null && id.startsWith(dashPrefix)) {
                try {
                    int num = Integer.parseInt(id.substring(dashPrefix.length()));
                    if (num > maxNumber) {
                        maxNumber = num;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore custom-formatted IDs when finding next sequential suffix
                }
            }
        }
        return dashPrefix + (maxNumber + 1);
    }
}
