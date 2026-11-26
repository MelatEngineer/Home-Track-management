package com.hemotrack.main;

import com.hemotrack.model.BloodRequest;
import com.hemotrack.model.BloodUnit;
import com.hemotrack.model.Donor;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.model.Hospital;
import com.hemotrack.model.Person;
import com.hemotrack.model.Staff;
import com.hemotrack.reports.ReportGenerator;
import com.hemotrack.storage.FileManager;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Automated verification suite covering all functional, validation,
 * expiry, OOP polymorphism, and restart-persistence scenarios.
 */
public class HemoTrackTestSuite {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("hemotrack_test_data_");
        System.out.println("=== Running HemoTrack Automated Test Suite ===");
        System.out.println("Using isolated test storage: " + tempDir.toAbsolutePath());

        BloodBankSystem sys = new BloodBankSystem(new FileManager(tempDir.toString()));
        sys.initialize();

        testPolymorphism();
        testDemoAuth(sys);
        testDonorCrudAndValidation(sys);
        testDonationsAndForeignKey(sys);
        testInventoryAndExpiryExclusion(sys);
        testHospitalAndRequestLifecycle(sys);
        testReportsAndExport(sys);
        testPersistenceAcrossRestart(tempDir.toString());

        System.out.println("\n=== Test Summary ===");
        System.out.println("Passed: " + passed + " | Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testPolymorphism() throws HemoTrackException {
        Person donor = new Donor("DNR-T1", "Abebe Bikila", 28, "Male",
                "0911000001", "Addis Ababa", "O+", LocalDate.now());
        Person staff = new Staff("STF-T1", "Selam Tesfaye", 31, "Female",
                "0911000002", "Addis Ababa", "Coordinator", "Inventory");

        assertTrue("TC-OOP-01 Donor polymorphism",
                donor.getRoleDescription().contains("Donor (O+)"));
        assertTrue("TC-OOP-02 Staff polymorphism",
                staff.getRoleDescription().contains("Staff - Coordinator"));
    }

    private static void testDemoAuth(BloodBankSystem sys) throws HemoTrackException {
        assertTrue("TC-AUTH-01 Demo admin login",
                sys.getAuthService().authenticate("admin", "admin123") != null);
        assertThrows("TC-AUTH-02 Invalid password rejected",
                () -> sys.getAuthService().authenticate("admin", "wrong"));
    }

    private static void testDonorCrudAndValidation(BloodBankSystem sys) throws HemoTrackException {
        sys.getDonorService().registerDonor("DNR-1001", "Hanna Bekele", 25, "Female",
                "0911223344", "Bole, Addis Ababa", "A+", LocalDate.now());
        assertEquals("TC-DNR-01 Donor registered", 1, sys.getDonorService().getDonorCount());

        assertThrows("TC-DNR-02 Duplicate Donor ID blocked", () ->
                sys.getDonorService().registerDonor("DNR-1001", "Other", 22, "Male",
                        "0911", "Addr", "B+", LocalDate.now()));

        assertThrows("TC-DNR-03 Invalid age rejected", () ->
                sys.getDonorService().registerDonor("DNR-1002", "Bad Age", -5, "Male",
                        "0911", "Addr", "B+", LocalDate.now()));

        Donor updated = new Donor("DNR-1001", "Hanna Bekele Updated", 26, "Female",
                "0911223399", "Yeka, Addis Ababa", "A+", LocalDate.now());
        sys.getDonorService().updateDonor(updated);
        assertEquals("TC-DNR-04 Donor updated",
                "Hanna Bekele Updated", sys.getDonorService().findById("DNR-1001").getFullName());

        sys.getDonorService().registerDonor("DNR-1009", "Temp Donor", 30, "Male",
                "0900000000", "Temp", "O-", LocalDate.now());
        sys.getDonorService().deleteDonor("DNR-1009");
        assertTrue("TC-DNR-05 Donor deleted", sys.getDonorService().findById("DNR-1009") == null);
    }

    private static void testDonationsAndForeignKey(BloodBankSystem sys) throws HemoTrackException {
        sys.getDonationService().recordDonation(
                "DON-1001", "DNR-1001", LocalDate.now(), 1, "Routine voluntary donation");
        assertEquals("TC-DON-01 Donation recorded", 1, sys.getDonationService().getDonationCount());

        assertThrows("TC-DON-02 Non-existent Donor rejected", () ->
                sys.getDonationService().recordDonation(
                        "DON-1002", "DNR-9999", LocalDate.now(), 1, "Should fail"));
    }

    private static void testInventoryAndExpiryExclusion(BloodBankSystem sys) throws HemoTrackException {
        LocalDate today = LocalDate.now();
        sys.getInventoryService().addBloodUnit(
                "UNT-1001", "A+", 4, today.minusDays(5), today.plusDays(25), "DON-1001");
        sys.getInventoryService().addBloodUnit(
                "UNT-1002", "O-", 2, today.minusDays(20), today.plusDays(3), "");
        sys.getInventoryService().addBloodUnit(
                "UNT-1003", "B+", 5, today.minusDays(40), today.minusDays(2), "");

        assertEquals("TC-INV-01 Expired units excluded from available total",
                6, sys.getInventoryService().getTotalAvailableQuantity());
        assertEquals("TC-INV-02 Expired list count",
                1, sys.getInventoryService().getExpiredUnits().size());
        assertEquals("TC-INV-03 Soon-to-expire list count",
                1, sys.getInventoryService().getSoonToExpireUnits(7).size());

        assertThrows("TC-INV-04 Non-positive quantity rejected", () ->
                sys.getInventoryService().addBloodUnit(
                        "UNT-1004", "AB+", 0, today, today.plusDays(10), ""));
        assertThrows("TC-INV-05 Expiry before collection rejected", () ->
                sys.getInventoryService().addBloodUnit(
                        "UNT-1005", "AB+", 2, today, today.minusDays(1), ""));
    }

    private static void testHospitalAndRequestLifecycle(BloodBankSystem sys) throws HemoTrackException {
        sys.getHospitalService().registerHospital(
                "HSP-1001", "Black Lion Hospital", "Addis Ababa", "0115511211", "Dr. Dawit");
        assertEquals("TC-HSP-01 Hospital registered", 1, sys.getHospitalService().getHospitalCount());

        sys.getRequestService().createRequest(
                "REQ-1001", "HSP-1001", "A+", 2, LocalDate.now(), BloodRequest.STATUS_PENDING);
        assertEquals("TC-REQ-01 Pending count", 1, sys.getRequestService().getPendingRequestCount());

        sys.getRequestService().updateRequestStatus("REQ-1001", BloodRequest.STATUS_APPROVED);
        assertEquals("TC-REQ-02 Status updated to Approved",
                BloodRequest.STATUS_APPROVED, sys.getRequestService().findById("REQ-1001").getStatus());

        assertThrows("TC-REQ-03 Non-existent Hospital rejected", () ->
                sys.getRequestService().createRequest(
                        "REQ-1002", "HSP-9999", "O+", 1, LocalDate.now(), BloodRequest.STATUS_PENDING));
    }

    private static void testReportsAndExport(BloodBankSystem sys) throws HemoTrackException {
        for (String reportType : ReportGenerator.getAvailableReportTypes()) {
            String text = sys.getReportGenerator().generateReport(reportType);
            assertTrue("TC-RPT Generate " + reportType, text != null && !text.isEmpty());
        }
        File csv = sys.getReportGenerator().exportReportToCsv(
                ReportGenerator.REPORT_INVENTORY, "test_inventory_report");
        assertTrue("TC-RPT-EXP CSV exported", csv.exists() && csv.length() > 0);
        csv.delete();
    }

    private static void testPersistenceAcrossRestart(String storageDir) throws HemoTrackException {
        BloodBankSystem restarted = new BloodBankSystem(new FileManager(storageDir));
        restarted.initialize();
        assertEquals("TC-PERSIST-01 Donors survive restart",
                1, restarted.getDonorService().getDonorCount());
        assertEquals("TC-PERSIST-02 Donations survive restart",
                1, restarted.getDonationService().getDonationCount());
        assertEquals("TC-PERSIST-03 Available inventory survives restart",
                6, restarted.getInventoryService().getTotalAvailableQuantity());
        assertEquals("TC-PERSIST-04 Hospitals survive restart",
                1, restarted.getHospitalService().getHospitalCount());
        assertEquals("TC-PERSIST-05 Requests survive restart",
                1, restarted.getRequestService().getAllRequests().size());
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name);
        }
    }

    private static void assertEquals(String name, Object expected, Object actual) {
        if (expected.equals(actual)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertThrows(String name, ThrowingAction action) {
        try {
            action.run();
            failed++;
            System.err.println("[FAIL] " + name + " (expected exception, none thrown)");
        } catch (Exception expected) {
            passed++;
            System.out.println("[PASS] " + name + " -> " + expected.getMessage());
        }
    }
}
