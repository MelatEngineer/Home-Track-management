package com.hemotrack.service;

import com.hemotrack.model.Donor;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.storage.DataStorage;
import com.hemotrack.storage.FileManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Business logic and persistence coordination for Donor records.
 */
public class DonorService {
    private static final String FILE_NAME = "donors.csv";
    private static final String HEADER =
            "donorId,fullName,age,gender,phoneNumber,address,bloodGroup,registeredDate";

    private final DataStorage storage;
    private final ArrayList<Donor> donors = new ArrayList<>();
    private final HashMap<String, Donor> donorMap = new HashMap<>();

    public DonorService(DataStorage storage) {
        this.storage = storage;
    }

    public void loadDonors() throws HemoTrackException {
        donors.clear();
        donorMap.clear();
        ArrayList<String> lines = storage.loadLines(FILE_NAME);
        for (String line : lines) {
            if (line.equalsIgnoreCase(HEADER)) {
                continue;
            }
            ArrayList<String> cols = FileManager.parseCsvLine(line);
            if (cols.size() >= 8) {
                Donor donor = new Donor(
                        cols.get(0),
                        cols.get(1),
                        Integer.parseInt(cols.get(2)),
                        cols.get(3),
                        cols.get(4),
                        cols.get(5),
                        cols.get(6),
                        LocalDate.parse(cols.get(7))
                );
                donors.add(donor);
                donorMap.put(donor.getId().toUpperCase(), donor);
            }
        }
    }

    public void saveDonors() throws HemoTrackException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Donor d : donors) {
            lines.add(FileManager.toCsvRow(
                    d.getId(),
                    d.getFullName(),
                    String.valueOf(d.getAge()),
                    d.getGender(),
                    d.getPhoneNumber(),
                    d.getAddress(),
                    d.getBloodGroup(),
                    d.getRegisteredDate().toString()
            ));
        }
        storage.saveLines(FILE_NAME, lines);
    }

    public String generateNextDonorId() {
        return ValidationUtil.generateNextId("DNR", donorMap.keySet());
    }

    public Donor registerDonor(String id, String fullName, int age, String gender,
                               String phoneNumber, String address,
                               String bloodGroup, LocalDate registeredDate)
            throws HemoTrackException {
        String cleanId = ValidationUtil.requireNonEmpty(id, "Donor ID");
        if (donorMap.containsKey(cleanId.toUpperCase())) {
            throw new HemoTrackException("Duplicate Donor ID: " + cleanId);
        }
        Donor donor = new Donor(cleanId, fullName, age, gender,
                phoneNumber, address, bloodGroup, registeredDate);
        donors.add(donor);
        donorMap.put(donor.getId().toUpperCase(), donor);
        saveDonors();
        return donor;
    }

    public void updateDonor(Donor updated) throws HemoTrackException {
        if (updated == null) {
            throw new HemoTrackException("Donor cannot be null.");
        }
        String key = updated.getId().toUpperCase();
        if (!donorMap.containsKey(key)) {
            throw new HemoTrackException("Donor ID not found: " + updated.getId());
        }
        for (int i = 0; i < donors.size(); i++) {
            if (donors.get(i).getId().equalsIgnoreCase(updated.getId())) {
                donors.set(i, updated);
                break;
            }
        }
        donorMap.put(key, updated);
        saveDonors();
    }

    public void deleteDonor(String donorId) throws HemoTrackException {
        String cleanId = ValidationUtil.requireNonEmpty(donorId, "Donor ID");
        Donor removed = donorMap.remove(cleanId.toUpperCase());
        if (removed == null) {
            throw new HemoTrackException("Donor ID not found: " + cleanId);
        }
        donors.remove(removed);
        saveDonors();
    }

    public Donor findById(String donorId) {
        if (donorId == null) {
            return null;
        }
        return donorMap.get(donorId.trim().toUpperCase());
    }

    public boolean exists(String donorId) {
        return findById(donorId) != null;
    }

    public ArrayList<Donor> searchDonors(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllDonors();
        }
        String q = query.trim().toLowerCase();
        ArrayList<Donor> result = new ArrayList<>();
        for (Donor d : donors) {
            if (d.getId().toLowerCase().contains(q)
                    || d.getFullName().toLowerCase().contains(q)
                    || d.getBloodGroup().toLowerCase().contains(q)) {
                result.add(d);
            }
        }
        return result;
    }

    public ArrayList<Donor> getAllDonors() {
        return new ArrayList<>(donors);
    }

    public int getDonorCount() {
        return donors.size();
    }
}
