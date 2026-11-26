package com.hemotrack.service;

import com.hemotrack.model.Donation;
import com.hemotrack.model.Donor;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.storage.DataStorage;
import com.hemotrack.storage.FileManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Business logic and persistence coordination for Donation records.
 */
public class DonationService {
    private static final String FILE_NAME = "donations.csv";
    private static final String HEADER =
            "donationId,donorId,bloodGroup,donationDate,unitsCollected,notes";

    private final DataStorage storage;
    private final DonorService donorService;
    private final ArrayList<Donation> donations = new ArrayList<>();
    private final HashMap<String, Donation> donationMap = new HashMap<>();

    public DonationService(DataStorage storage, DonorService donorService) {
        this.storage = storage;
        this.donorService = donorService;
    }

    public void loadDonations() throws HemoTrackException {
        donations.clear();
        donationMap.clear();
        ArrayList<String> lines = storage.loadLines(FILE_NAME);
        for (String line : lines) {
            if (line.equalsIgnoreCase(HEADER)) {
                continue;
            }
            ArrayList<String> cols = FileManager.parseCsvLine(line);
            if (cols.size() >= 6) {
                Donation donation = new Donation(
                        cols.get(0),
                        cols.get(1),
                        cols.get(2),
                        LocalDate.parse(cols.get(3)),
                        Integer.parseInt(cols.get(4)),
                        cols.get(5)
                );
                donations.add(donation);
                donationMap.put(donation.getDonationId().toUpperCase(), donation);
            }
        }
    }

    public void saveDonations() throws HemoTrackException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Donation d : donations) {
            lines.add(FileManager.toCsvRow(
                    d.getDonationId(),
                    d.getDonorId(),
                    d.getBloodGroup(),
                    d.getDonationDate().toString(),
                    String.valueOf(d.getUnitsCollected()),
                    d.getNotes()
            ));
        }
        storage.saveLines(FILE_NAME, lines);
    }

    public String generateNextDonationId() {
        return ValidationUtil.generateNextId("DON", donationMap.keySet());
    }

    public Donation recordDonation(String donationId, String donorId,
                                   LocalDate donationDate, int unitsCollected, String notes)
            throws HemoTrackException {
        String cleanDonationId = ValidationUtil.requireNonEmpty(donationId, "Donation ID");
        if (donationMap.containsKey(cleanDonationId.toUpperCase())) {
            throw new HemoTrackException("Duplicate Donation ID: " + cleanDonationId);
        }
        String cleanDonorId = ValidationUtil.requireNonEmpty(donorId, "Donor ID");
        Donor donor = donorService.findById(cleanDonorId);
        if (donor == null) {
            throw new HemoTrackException(
                    "Referenced Donor ID '" + cleanDonorId + "' does not exist.");
        }

        Donation donation = new Donation(
                cleanDonationId,
                donor.getId(),
                donor.getBloodGroup(),
                donationDate,
                unitsCollected,
                notes
        );
        donations.add(donation);
        donationMap.put(donation.getDonationId().toUpperCase(), donation);
        saveDonations();
        return donation;
    }

    public ArrayList<Donation> searchDonations(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllDonations();
        }
        String q = query.trim().toLowerCase();
        ArrayList<Donation> result = new ArrayList<>();
        for (Donation d : donations) {
            if (d.getDonationId().toLowerCase().contains(q)
                    || d.getDonorId().toLowerCase().contains(q)
                    || d.getBloodGroup().toLowerCase().contains(q)
                    || d.getNotes().toLowerCase().contains(q)) {
                result.add(d);
            }
        }
        return result;
    }

    public ArrayList<Donation> getAllDonations() {
        return new ArrayList<>(donations);
    }

    public int getDonationCount() {
        return donations.size();
    }
}
