package com.hemotrack.service;

import com.hemotrack.model.BloodInventory;
import com.hemotrack.model.BloodUnit;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.storage.DataStorage;
import com.hemotrack.storage.FileManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Service layer for blood inventory management and expiry monitoring.
 */
public class InventoryService {
    public static final int DEFAULT_EXPIRY_ALERT_DAYS = 7;

    private static final String FILE_NAME = "blood_units.csv";
    private static final String HEADER =
            "unitId,bloodGroup,quantity,collectionDate,expiryDate,sourceDonationId";

    private final DataStorage storage;
    private final BloodInventory inventory = new BloodInventory();

    public InventoryService(DataStorage storage) {
        this.storage = storage;
    }

    public void loadUnits() throws HemoTrackException {
        ArrayList<BloodUnit> loaded = new ArrayList<>();
        ArrayList<String> lines = storage.loadLines(FILE_NAME);
        for (String line : lines) {
            if (line.equalsIgnoreCase(HEADER)) {
                continue;
            }
            ArrayList<String> cols = FileManager.parseCsvLine(line);
            if (cols.size() >= 6) {
                BloodUnit unit = new BloodUnit(
                        cols.get(0),
                        cols.get(1),
                        Integer.parseInt(cols.get(2)),
                        LocalDate.parse(cols.get(3)),
                        LocalDate.parse(cols.get(4)),
                        cols.get(5)
                );
                loaded.add(unit);
            }
        }
        inventory.clearAndLoad(loaded);
    }

    public void saveUnits() throws HemoTrackException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (BloodUnit u : inventory.getAllUnits()) {
            lines.add(FileManager.toCsvRow(
                    u.getUnitId(),
                    u.getBloodGroup(),
                    String.valueOf(u.getQuantity()),
                    u.getCollectionDate().toString(),
                    u.getExpiryDate().toString(),
                    u.getSourceDonationId()
            ));
        }
        storage.saveLines(FILE_NAME, lines);
    }

    public String generateNextUnitId() {
        ArrayList<String> ids = new ArrayList<>();
        for (BloodUnit u : inventory.getAllUnits()) {
            ids.add(u.getUnitId());
        }
        return ValidationUtil.generateNextId("UNT", ids);
    }

    public BloodUnit addBloodUnit(String unitId, String bloodGroup, int quantity,
                                  LocalDate collectionDate, LocalDate expiryDate,
                                  String sourceDonationId) throws HemoTrackException {
        String cleanId = ValidationUtil.requireNonEmpty(unitId, "Blood Unit ID");
        if (findById(cleanId) != null) {
            throw new HemoTrackException("Duplicate Blood Unit ID: " + cleanId);
        }
        BloodUnit unit = new BloodUnit(
                cleanId, bloodGroup, quantity, collectionDate, expiryDate, sourceDonationId);
        inventory.addUnit(unit);
        saveUnits();
        return unit;
    }

    public void updateBloodUnit(BloodUnit updated) throws HemoTrackException {
        inventory.updateUnit(updated);
        saveUnits();
    }

    public void deleteBloodUnit(String unitId) throws HemoTrackException {
        String cleanId = ValidationUtil.requireNonEmpty(unitId, "Blood Unit ID");
        inventory.removeUnit(cleanId);
        saveUnits();
    }

    public BloodUnit findById(String unitId) {
        if (unitId == null) {
            return null;
        }
        String trimmed = unitId.trim();
        for (BloodUnit u : inventory.getAllUnits()) {
            if (u.getUnitId().equalsIgnoreCase(trimmed)) {
                return u;
            }
        }
        return null;
    }

    public ArrayList<BloodUnit> searchAvailableUnits(String query) {
        ArrayList<BloodUnit> available = getAvailableUnits();
        if (query == null || query.trim().isEmpty()) {
            return available;
        }
        String q = query.trim().toLowerCase();
        ArrayList<BloodUnit> filtered = new ArrayList<>();
        for (BloodUnit u : available) {
            if (u.getUnitId().toLowerCase().contains(q)
                    || u.getBloodGroup().toLowerCase().contains(q)
                    || u.getSourceDonationId().toLowerCase().contains(q)) {
                filtered.add(u);
            }
        }
        return filtered;
    }

    public ArrayList<BloodUnit> getAvailableUnits() {
        return inventory.getAvailableUnits(LocalDate.now());
    }

    public ArrayList<BloodUnit> getExpiredUnits() {
        return inventory.getExpiredUnits(LocalDate.now());
    }

    public ArrayList<BloodUnit> getSoonToExpireUnits(int daysThreshold) {
        return inventory.getSoonToExpireUnits(LocalDate.now(), daysThreshold);
    }

    public int getTotalAvailableQuantity() {
        return inventory.getTotalAvailableQuantity(LocalDate.now());
    }

    public HashMap<String, Integer> getAvailableQuantityByGroup() {
        return inventory.getAvailableQuantityByGroup(LocalDate.now());
    }
}
