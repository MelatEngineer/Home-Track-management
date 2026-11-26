package com.hemotrack.service;

import com.hemotrack.model.HemoTrackException;
import com.hemotrack.model.Hospital;
import com.hemotrack.storage.DataStorage;
import com.hemotrack.storage.FileManager;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Business logic and persistence coordination for Hospital records.
 */
public class HospitalService {
    private static final String FILE_NAME = "hospitals.csv";
    private static final String HEADER =
            "hospitalId,hospitalName,location,contactNumber,contactPerson";

    private final DataStorage storage;
    private final ArrayList<Hospital> hospitals = new ArrayList<>();
    private final HashMap<String, Hospital> hospitalMap = new HashMap<>();

    public HospitalService(DataStorage storage) {
        this.storage = storage;
    }

    public void loadHospitals() throws HemoTrackException {
        hospitals.clear();
        hospitalMap.clear();
        ArrayList<String> lines = storage.loadLines(FILE_NAME);
        for (String line : lines) {
            if (line.equalsIgnoreCase(HEADER)) {
                continue;
            }
            ArrayList<String> cols = FileManager.parseCsvLine(line);
            if (cols.size() >= 5) {
                Hospital hospital = new Hospital(
                        cols.get(0), cols.get(1), cols.get(2), cols.get(3), cols.get(4));
                hospitals.add(hospital);
                hospitalMap.put(hospital.getHospitalId().toUpperCase(), hospital);
            }
        }
    }

    public void saveHospitals() throws HemoTrackException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Hospital h : hospitals) {
            lines.add(FileManager.toCsvRow(
                    h.getHospitalId(),
                    h.getHospitalName(),
                    h.getLocation(),
                    h.getContactNumber(),
                    h.getContactPerson()
            ));
        }
        storage.saveLines(FILE_NAME, lines);
    }

    public String generateNextHospitalId() {
        return ValidationUtil.generateNextId("HSP", hospitalMap.keySet());
    }

    public Hospital registerHospital(String hospitalId, String hospitalName, String location,
                                     String contactNumber, String contactPerson)
            throws HemoTrackException {
        String cleanId = ValidationUtil.requireNonEmpty(hospitalId, "Hospital ID");
        if (hospitalMap.containsKey(cleanId.toUpperCase())) {
            throw new HemoTrackException("Duplicate Hospital ID: " + cleanId);
        }
        Hospital hospital = new Hospital(
                cleanId, hospitalName, location, contactNumber, contactPerson);
        hospitals.add(hospital);
        hospitalMap.put(hospital.getHospitalId().toUpperCase(), hospital);
        saveHospitals();
        return hospital;
    }

    public void updateHospital(Hospital updated) throws HemoTrackException {
        if (updated == null) {
            throw new HemoTrackException("Hospital cannot be null.");
        }
        String key = updated.getHospitalId().toUpperCase();
        if (!hospitalMap.containsKey(key)) {
            throw new HemoTrackException("Hospital ID not found: " + updated.getHospitalId());
        }
        for (int i = 0; i < hospitals.size(); i++) {
            if (hospitals.get(i).getHospitalId().equalsIgnoreCase(updated.getHospitalId())) {
                hospitals.set(i, updated);
                break;
            }
        }
        hospitalMap.put(key, updated);
        saveHospitals();
    }

    public void deleteHospital(String hospitalId) throws HemoTrackException {
        String cleanId = ValidationUtil.requireNonEmpty(hospitalId, "Hospital ID");
        Hospital removed = hospitalMap.remove(cleanId.toUpperCase());
        if (removed == null) {
            throw new HemoTrackException("Hospital ID not found: " + cleanId);
        }
        hospitals.remove(removed);
        saveHospitals();
    }

    public Hospital findById(String hospitalId) {
        if (hospitalId == null) {
            return null;
        }
        return hospitalMap.get(hospitalId.trim().toUpperCase());
    }

    public boolean exists(String hospitalId) {
        return findById(hospitalId) != null;
    }

    public ArrayList<Hospital> searchHospitals(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllHospitals();
        }
        String q = query.trim().toLowerCase();
        ArrayList<Hospital> result = new ArrayList<>();
        for (Hospital h : hospitals) {
            if (h.getHospitalId().toLowerCase().contains(q)
                    || h.getHospitalName().toLowerCase().contains(q)
                    || h.getLocation().toLowerCase().contains(q)
                    || h.getContactPerson().toLowerCase().contains(q)) {
                result.add(h);
            }
        }
        return result;
    }

    public ArrayList<Hospital> getAllHospitals() {
        return new ArrayList<>(hospitals);
    }

    public int getHospitalCount() {
        return hospitals.size();
    }
}
