package com.hemotrack.storage;

import com.hemotrack.model.HemoTrackException;
import java.util.ArrayList;

/**
 * Storage abstraction defining local persistence operations.
 */
public interface DataStorage {
    void initializeStorage() throws HemoTrackException;

    ArrayList<String> loadLines(String fileName) throws HemoTrackException;

    void saveLines(String fileName, ArrayList<String> lines) throws HemoTrackException;

    boolean fileExists(String fileName);
}
