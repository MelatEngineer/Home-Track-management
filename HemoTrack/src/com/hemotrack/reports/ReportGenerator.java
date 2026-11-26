package com.hemotrack.reports;

import com.hemotrack.model.BloodRequest;
import com.hemotrack.model.BloodUnit;
import com.hemotrack.model.Donation;
import com.hemotrack.model.Donor;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.model.Hospital;
import com.hemotrack.service.DonationService;
import com.hemotrack.service.DonorService;
import com.hemotrack.service.HospitalService;
import com.hemotrack.service.InventoryService;
import com.hemotrack.service.RequestService;
import com.hemotrack.storage.FileManager;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

/**
 * Generates and exports administrative reports for HemoTrack.
 */
public class ReportGenerator implements Reportable {
    public static final String REPORT_DONORS = "Donor Records";
    public static final String REPORT_DONATIONS = "Donation History";
    public static final String REPORT_INVENTORY = "Blood Inventory";
    public static final String REPORT_EXPIRED = "Expired Blood Units";
    public static final String REPORT_SOON_TO_EXPIRE = "Soon-to-Expire Blood Units";
    public static final String REPORT_REQUESTS = "Hospital Requests";
    public static final String REPORT_REQUEST_SUMMARY = "Request Status Summaries";

    private static final String[] REPORT_TYPES = {
        REPORT_DONORS,
        REPORT_DONATIONS,
        REPORT_INVENTORY,
        REPORT_EXPIRED,
        REPORT_SOON_TO_EXPIRE,
        REPORT_REQUESTS,
        REPORT_REQUEST_SUMMARY
    };

    private final DonorService donorService;
    private final DonationService donationService;
    private final InventoryService inventoryService;
    private final HospitalService hospitalService;
    private final RequestService requestService;
    private final Path exportDirectory = Paths.get("exports");

    public ReportGenerator(DonorService donorService,
                           DonationService donationService,
                           InventoryService inventoryService,
                           HospitalService hospitalService,
                           RequestService requestService) {
        this.donorService = donorService;
        this.donationService = donationService;
        this.inventoryService = inventoryService;
        this.hospitalService = hospitalService;
        this.requestService = requestService;
    }

    public static String[] getAvailableReportTypes() {
        return REPORT_TYPES.clone();
    }

    public String getExportDirectoryPath() {
        return exportDirectory.toAbsolutePath().toString();
    }

    @Override
    public String generateReport(String reportType) throws HemoTrackException {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================\n");
        sb.append("  HEMOTRACK ADMINISTRATIVE REPORT: ").append(reportType.toUpperCase()).append("\n");
        sb.append("  Generated: ").append(timestamp).append("\n");
        sb.append("  Note: Academic administrative record only (not clinically validated)\n");
        sb.append("========================================================================\n\n");

        switch (reportType) {
            case REPORT_DONORS:
                sb.append(String.format("%-10s %-22s %-5s %-8s %-14s %-8s %-12s%n",
                        "ID", "Full Name", "Age", "Gender", "Phone", "Group", "Registered"));
                sb.append("------------------------------------------------------------------------\n");
                for (Donor d : donorService.getAllDonors()) {
                    sb.append(String.format("%-10s %-22s %-5d %-8s %-14s %-8s %-12s%n",
                            d.getId(), truncate(d.getFullName(), 21), d.getAge(),
                            d.getGender(), d.getPhoneNumber(), d.getBloodGroup(),
                            d.getRegisteredDate()));
                }
                sb.append("\nTotal Registered Donors: ").append(donorService.getDonorCount()).append("\n");
                break;

            case REPORT_DONATIONS:
                sb.append(String.format("%-10s %-10s %-8s %-12s %-7s %-20s%n",
                        "Don ID", "Donor ID", "Group", "Date", "Units", "Notes"));
                sb.append("------------------------------------------------------------------------\n");
                for (Donation dn : donationService.getAllDonations()) {
                    sb.append(String.format("%-10s %-10s %-8s %-12s %-7d %-20s%n",
                            dn.getDonationId(), dn.getDonorId(), dn.getBloodGroup(),
                            dn.getDonationDate(), dn.getUnitsCollected(),
                            truncate(dn.getNotes(), 20)));
                }
                sb.append("\nTotal Recorded Donations: ").append(donationService.getDonationCount()).append("\n");
                break;

            case REPORT_INVENTORY:
                sb.append(String.format("%-10s %-8s %-7s %-12s %-12s %-12s%n",
                        "Unit ID", "Group", "Qty", "Collected", "Expires", "Donation Ref"));
                sb.append("------------------------------------------------------------------------\n");
                for (BloodUnit u : inventoryService.getAvailableUnits()) {
                    sb.append(String.format("%-10s %-8s %-7d %-12s %-12s %-12s%n",
                            u.getUnitId(), u.getBloodGroup(), u.getQuantity(),
                            u.getCollectionDate(), u.getExpiryDate(),
                            u.getSourceDonationId()));
                }
                sb.append("\nTotal Available Units (Non-Expired): ")
                  .append(inventoryService.getTotalAvailableQuantity()).append("\n");
                break;

            case REPORT_EXPIRED:
                sb.append(String.format("%-10s %-8s %-7s %-12s %-12s%n",
                        "Unit ID", "Group", "Qty", "Collected", "Expired On"));
                sb.append("------------------------------------------------------------------------\n");
                for (BloodUnit u : inventoryService.getExpiredUnits()) {
                    sb.append(String.format("%-10s %-8s %-7d %-12s %-12s%n",
                            u.getUnitId(), u.getBloodGroup(), u.getQuantity(),
                            u.getCollectionDate(), u.getExpiryDate()));
                }
                sb.append("\nTotal Expired Unit Records: ")
                  .append(inventoryService.getExpiredUnits().size()).append("\n");
                break;

            case REPORT_SOON_TO_EXPIRE:
                int days = InventoryService.DEFAULT_EXPIRY_ALERT_DAYS;
                sb.append("Units Expiring Within Next ").append(days).append(" Days:\n");
                sb.append(String.format("%-10s %-8s %-7s %-12s %-12s%n",
                        "Unit ID", "Group", "Qty", "Collected", "Expires"));
                sb.append("------------------------------------------------------------------------\n");
                for (BloodUnit u : inventoryService.getSoonToExpireUnits(days)) {
                    sb.append(String.format("%-10s %-8s %-7d %-12s %-12s%n",
                            u.getUnitId(), u.getBloodGroup(), u.getQuantity(),
                            u.getCollectionDate(), u.getExpiryDate()));
                }
                sb.append("\nTotal Soon-to-Expire Records: ")
                  .append(inventoryService.getSoonToExpireUnits(days).size()).append("\n");
                break;

            case REPORT_REQUESTS:
                sb.append(String.format("%-10s %-10s %-20s %-7s %-6s %-12s %-10s%n",
                        "Req ID", "Hosp ID", "Hospital Name", "Group", "Qty", "Date", "Status"));
                sb.append("----------------------------------------------------------------------------\n");
                for (BloodRequest r : requestService.getAllRequests()) {
                    Hospital h = hospitalService.findById(r.getHospitalId());
                    String hName = (h == null) ? "Unknown" : truncate(h.getHospitalName(), 19);
                    sb.append(String.format("%-10s %-10s %-20s %-7s %-6d %-12s %-10s%n",
                            r.getRequestId(), r.getHospitalId(), hName,
                            r.getRequestedBloodGroup(), r.getRequestedQuantity(),
                            r.getRequestDate(), r.getStatus()));
                }
                sb.append("\nTotal Blood Requests: ").append(requestService.getAllRequests().size()).append("\n");
                break;

            case REPORT_REQUEST_SUMMARY:
                HashMap<String, Integer> counts = requestService.getStatusSummaryCounts();
                sb.append(String.format("%-15s %-10s%n", "Status", "Count"));
                sb.append("---------------------------\n");
                for (String status : BloodRequest.VALID_STATUSES) {
                    sb.append(String.format("%-15s %-10d%n", status, counts.getOrDefault(status, 0)));
                }
                sb.append("\nTotal Requests: ").append(requestService.getAllRequests().size()).append("\n");
                break;

            default:
                throw new HemoTrackException("Unknown report type: " + reportType);
        }

        return sb.toString();
    }

    public String generateCsvContent(String reportType) throws HemoTrackException {
        StringBuilder sb = new StringBuilder();
        switch (reportType) {
            case REPORT_DONORS:
                sb.append("Donor ID,Full Name,Age,Gender,Phone,Address,Blood Group,Registered Date\n");
                for (Donor d : donorService.getAllDonors()) {
                    sb.append(FileManager.toCsvRow(
                            d.getId(), d.getFullName(), String.valueOf(d.getAge()),
                            d.getGender(), d.getPhoneNumber(), d.getAddress(),
                            d.getBloodGroup(), d.getRegisteredDate().toString())).append('\n');
                }
                break;

            case REPORT_DONATIONS:
                sb.append("Donation ID,Donor ID,Blood Group,Donation Date,Units Collected,Notes\n");
                for (Donation dn : donationService.getAllDonations()) {
                    sb.append(FileManager.toCsvRow(
                            dn.getDonationId(), dn.getDonorId(), dn.getBloodGroup(),
                            dn.getDonationDate().toString(), String.valueOf(dn.getUnitsCollected()),
                            dn.getNotes())).append('\n');
                }
                break;

            case REPORT_INVENTORY:
                sb.append("Unit ID,Blood Group,Quantity,Collection Date,Expiry Date,Source Donation ID\n");
                for (BloodUnit u : inventoryService.getAvailableUnits()) {
                    sb.append(FileManager.toCsvRow(
                            u.getUnitId(), u.getBloodGroup(), String.valueOf(u.getQuantity()),
                            u.getCollectionDate().toString(), u.getExpiryDate().toString(),
                            u.getSourceDonationId())).append('\n');
                }
                break;

            case REPORT_EXPIRED:
                sb.append("Unit ID,Blood Group,Quantity,Collection Date,Expiry Date,Source Donation ID\n");
                for (BloodUnit u : inventoryService.getExpiredUnits()) {
                    sb.append(FileManager.toCsvRow(
                            u.getUnitId(), u.getBloodGroup(), String.valueOf(u.getQuantity()),
                            u.getCollectionDate().toString(), u.getExpiryDate().toString(),
                            u.getSourceDonationId())).append('\n');
                }
                break;

            case REPORT_SOON_TO_EXPIRE:
                sb.append("Unit ID,Blood Group,Quantity,Collection Date,Expiry Date,Source Donation ID\n");
                for (BloodUnit u : inventoryService.getSoonToExpireUnits(
                        InventoryService.DEFAULT_EXPIRY_ALERT_DAYS)) {
                    sb.append(FileManager.toCsvRow(
                            u.getUnitId(), u.getBloodGroup(), String.valueOf(u.getQuantity()),
                            u.getCollectionDate().toString(), u.getExpiryDate().toString(),
                            u.getSourceDonationId())).append('\n');
                }
                break;

            case REPORT_REQUESTS:
                sb.append("Request ID,Hospital ID,Blood Group,Quantity,Request Date,Status\n");
                for (BloodRequest r : requestService.getAllRequests()) {
                    sb.append(FileManager.toCsvRow(
                            r.getRequestId(), r.getHospitalId(), r.getRequestedBloodGroup(),
                            String.valueOf(r.getRequestedQuantity()), r.getRequestDate().toString(),
                            r.getStatus())).append('\n');
                }
                break;

            case REPORT_REQUEST_SUMMARY:
                sb.append("Status,Count\n");
                HashMap<String, Integer> counts = requestService.getStatusSummaryCounts();
                for (String status : BloodRequest.VALID_STATUSES) {
                    sb.append(FileManager.toCsvRow(
                            status, String.valueOf(counts.getOrDefault(status, 0)))).append('\n');
                }
                break;

            default:
                throw new HemoTrackException("Unknown report type: " + reportType);
        }
        return sb.toString();
    }

    @Override
    public File exportReportToCsv(String reportType, String fileName) throws HemoTrackException {
        String cleanName = sanitizeFileName(fileName, ".csv");
        return writeExportFile(cleanName, generateCsvContent(reportType));
    }

    @Override
    public File exportReportToText(String reportType, String fileName) throws HemoTrackException {
        String cleanName = sanitizeFileName(fileName, ".txt");
        return writeExportFile(cleanName, generateReport(reportType));
    }

    private File writeExportFile(String fileName, String content) throws HemoTrackException {
        try {
            if (!Files.exists(exportDirectory)) {
                Files.createDirectories(exportDirectory);
            }
            Path outFile = exportDirectory.resolve(fileName);
            try (BufferedWriter writer = Files.newBufferedWriter(outFile, StandardCharsets.UTF_8)) {
                writer.write(content);
            }
            return outFile.toFile();
        } catch (IOException e) {
            throw new HemoTrackException("Failed to export report: " + e.getMessage(), e);
        }
    }

    private static String sanitizeFileName(String baseName, String extension) {
        String safe = (baseName == null || baseName.trim().isEmpty())
                ? "hemotrack_report"
                : baseName.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
        if (!safe.toLowerCase().endsWith(extension)) {
            safe += extension;
        }
        return safe;
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 3) + "...";
    }
}
