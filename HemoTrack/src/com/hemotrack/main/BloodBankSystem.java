package com.hemotrack.main;

import com.hemotrack.model.HemoTrackException;
import com.hemotrack.model.User;
import com.hemotrack.reports.ReportGenerator;
import com.hemotrack.service.AuthService;
import com.hemotrack.service.DonationService;
import com.hemotrack.service.DonorService;
import com.hemotrack.service.HospitalService;
import com.hemotrack.service.InventoryService;
import com.hemotrack.service.RequestService;
import com.hemotrack.storage.DataStorage;
import com.hemotrack.storage.FileManager;

/**
 * Central coordinator (Facade) linking storage, services, reporting, and GUI.
 */
public class BloodBankSystem {
    private final DataStorage storage;
    private final AuthService authService;
    private final DonorService donorService;
    private final DonationService donationService;
    private final InventoryService inventoryService;
    private final HospitalService hospitalService;
    private final RequestService requestService;
    private final ReportGenerator reportGenerator;

    private User currentUser;

    public BloodBankSystem() {
        this(new FileManager());
    }

    public BloodBankSystem(DataStorage storage) {
        this.storage = storage;
        this.authService = new AuthService(storage);
        this.donorService = new DonorService(storage);
        this.donationService = new DonationService(storage, donorService);
        this.inventoryService = new InventoryService(storage);
        this.hospitalService = new HospitalService(storage);
        this.requestService = new RequestService(storage, hospitalService);
        this.reportGenerator = new ReportGenerator(
                donorService, donationService, inventoryService, hospitalService, requestService);
    }

    public void initialize() throws HemoTrackException {
        storage.initializeStorage();
        authService.loadUsers();
        donorService.loadDonors();
        donationService.loadDonations();
        inventoryService.loadUnits();
        hospitalService.loadHospitals();
        requestService.loadRequests();
    }

    public DataStorage getStorage() {
        return storage;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public DonorService getDonorService() {
        return donorService;
    }

    public DonationService getDonationService() {
        return donationService;
    }

    public InventoryService getInventoryService() {
        return inventoryService;
    }

    public HospitalService getHospitalService() {
        return hospitalService;
    }

    public RequestService getRequestService() {
        return requestService;
    }

    public ReportGenerator getReportGenerator() {
        return reportGenerator;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
}
