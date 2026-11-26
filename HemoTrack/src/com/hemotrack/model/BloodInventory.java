package com.hemotrack.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Manages the collection of BloodUnit records using ArrayList and HashMap.
 * Ensures expired units are never counted as available inventory.
 */
public class BloodInventory {
    private final ArrayList<BloodUnit> units;
    private final HashMap<String, BloodUnit> unitMap;

    public BloodInventory() {
        this.units = new ArrayList<>();
        this.unitMap = new HashMap<>();
    }

    public void addUnit(BloodUnit unit) throws HemoTrackException {
        if (unit == null) {
            throw new HemoTrackException("Blood unit cannot be null.");
        }
        if (unitMap.containsKey(unit.getUnitId())) {
            throw new HemoTrackException("Duplicate blood unit ID: " + unit.getUnitId());
        }
        units.add(unit);
        unitMap.put(unit.getUnitId(), unit);
    }

    public void updateUnit(BloodUnit updatedUnit) throws HemoTrackException {
        if (updatedUnit == null) {
            throw new HemoTrackException("Updated blood unit cannot be null.");
        }
        String id = updatedUnit.getUnitId();
        if (!unitMap.containsKey(id)) {
            throw new HemoTrackException("Blood unit ID not found: " + id);
        }
        for (int i = 0; i < units.size(); i++) {
            if (units.get(i).getUnitId().equals(id)) {
                units.set(i, updatedUnit);
                break;
            }
        }
        unitMap.put(id, updatedUnit);
    }

    public void removeUnit(String unitId) throws HemoTrackException {
        BloodUnit existing = unitMap.remove(unitId);
        if (existing == null) {
            throw new HemoTrackException("Blood unit ID not found: " + unitId);
        }
        units.remove(existing);
    }

    public BloodUnit findById(String unitId) {
        return unitMap.get(unitId);
    }

    public boolean exists(String unitId) {
        return unitMap.containsKey(unitId);
    }

    public void clearAndLoad(List<BloodUnit> loadedUnits) throws HemoTrackException {
        units.clear();
        unitMap.clear();
        for (BloodUnit unit : loadedUnits) {
            addUnit(unit);
        }
    }

    public ArrayList<BloodUnit> getAllUnits() {
        return new ArrayList<>(units);
    }

    public ArrayList<BloodUnit> getAvailableUnits(LocalDate referenceDate) {
        ArrayList<BloodUnit> available = new ArrayList<>();
        for (BloodUnit unit : units) {
            if (!unit.isExpired(referenceDate)) {
                available.add(unit);
            }
        }
        return available;
    }

    public ArrayList<BloodUnit> getExpiredUnits(LocalDate referenceDate) {
        ArrayList<BloodUnit> expired = new ArrayList<>();
        for (BloodUnit unit : units) {
            if (unit.isExpired(referenceDate)) {
                expired.add(unit);
            }
        }
        return expired;
    }

    public ArrayList<BloodUnit> getSoonToExpireUnits(LocalDate referenceDate, int daysThreshold) {
        ArrayList<BloodUnit> expiring = new ArrayList<>();
        for (BloodUnit unit : units) {
            if (unit.isApproachingExpiry(referenceDate, daysThreshold)) {
                expiring.add(unit);
            }
        }
        return expiring;
    }

    public int getTotalAvailableQuantity(LocalDate referenceDate) {
        int total = 0;
        for (BloodUnit unit : units) {
            if (!unit.isExpired(referenceDate)) {
                total += unit.getQuantity();
            }
        }
        return total;
    }

    public HashMap<String, Integer> getAvailableQuantityByGroup(LocalDate referenceDate) {
        HashMap<String, Integer> summary = new HashMap<>();
        for (String group : BloodUnit.VALID_BLOOD_GROUPS) {
            summary.put(group, 0);
        }
        for (BloodUnit unit : units) {
            if (!unit.isExpired(referenceDate)) {
                String group = unit.getBloodGroup();
                summary.put(group, summary.getOrDefault(group, 0) + unit.getQuantity());
            }
        }
        return summary;
    }
}
