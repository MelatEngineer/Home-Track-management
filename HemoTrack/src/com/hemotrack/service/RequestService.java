package com.hemotrack.service;

import com.hemotrack.model.BloodRequest;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.model.Hospital;
import com.hemotrack.storage.DataStorage;
import com.hemotrack.storage.FileManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Business logic and persistence coordination for Hospital Blood Requests.
 * Administrative tracking only; does not authorize clinical blood release.
 */
public class RequestService {
    private static final String FILE_NAME = "blood_requests.csv";
    private static final String HEADER =
            "requestId,hospitalId,requestedBloodGroup,requestedQuantity,requestDate,status";

    private final DataStorage storage;
    private final HospitalService hospitalService;
    private final ArrayList<BloodRequest> requests = new ArrayList<>();
    private final HashMap<String, BloodRequest> requestMap = new HashMap<>();

    public RequestService(DataStorage storage, HospitalService hospitalService) {
        this.storage = storage;
        this.hospitalService = hospitalService;
    }

    public void loadRequests() throws HemoTrackException {
        requests.clear();
        requestMap.clear();
        ArrayList<String> lines = storage.loadLines(FILE_NAME);
        for (String line : lines) {
            if (line.equalsIgnoreCase(HEADER)) {
                continue;
            }
            ArrayList<String> cols = FileManager.parseCsvLine(line);
            if (cols.size() >= 6) {
                BloodRequest req = new BloodRequest(
                        cols.get(0),
                        cols.get(1),
                        cols.get(2),
                        Integer.parseInt(cols.get(3)),
                        LocalDate.parse(cols.get(4)),
                        cols.get(5)
                );
                requests.add(req);
                requestMap.put(req.getRequestId().toUpperCase(), req);
            }
        }
    }

    public void saveRequests() throws HemoTrackException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (BloodRequest r : requests) {
            lines.add(FileManager.toCsvRow(
                    r.getRequestId(),
                    r.getHospitalId(),
                    r.getRequestedBloodGroup(),
                    String.valueOf(r.getRequestedQuantity()),
                    r.getRequestDate().toString(),
                    r.getStatus()
            ));
        }
        storage.saveLines(FILE_NAME, lines);
    }

    public String generateNextRequestId() {
        return ValidationUtil.generateNextId("REQ", requestMap.keySet());
    }

    public BloodRequest createRequest(String requestId, String hospitalId,
                                      String bloodGroup, int quantity,
                                      LocalDate requestDate, String status)
            throws HemoTrackException {
        String cleanReqId = ValidationUtil.requireNonEmpty(requestId, "Request ID");
        if (requestMap.containsKey(cleanReqId.toUpperCase())) {
            throw new HemoTrackException("Duplicate Request ID: " + cleanReqId);
        }
        String cleanHospitalId = ValidationUtil.requireNonEmpty(hospitalId, "Hospital ID");
        Hospital hospital = hospitalService.findById(cleanHospitalId);
        if (hospital == null) {
            throw new HemoTrackException(
                    "Referenced Hospital ID '" + cleanHospitalId + "' does not exist.");
        }

        BloodRequest request = new BloodRequest(
                cleanReqId, hospital.getHospitalId(), bloodGroup, quantity, requestDate, status);
        requests.add(request);
        requestMap.put(request.getRequestId().toUpperCase(), request);
        saveRequests();
        return request;
    }

    public void updateRequestStatus(String requestId, String newStatus) throws HemoTrackException {
        String cleanId = ValidationUtil.requireNonEmpty(requestId, "Request ID");
        BloodRequest existing = requestMap.get(cleanId.toUpperCase());
        if (existing == null) {
            throw new HemoTrackException("Request ID not found: " + cleanId);
        }
        existing.setStatus(newStatus);
        saveRequests();
    }

    public BloodRequest findById(String requestId) {
        if (requestId == null) {
            return null;
        }
        return requestMap.get(requestId.trim().toUpperCase());
    }

    public ArrayList<BloodRequest> searchRequests(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllRequests();
        }
        String q = query.trim().toLowerCase();
        ArrayList<BloodRequest> result = new ArrayList<>();
        for (BloodRequest r : requests) {
            if (r.getRequestId().toLowerCase().contains(q)
                    || r.getHospitalId().toLowerCase().contains(q)
                    || r.getRequestedBloodGroup().toLowerCase().contains(q)
                    || r.getStatus().toLowerCase().contains(q)) {
                result.add(r);
            }
        }
        return result;
    }

    public ArrayList<BloodRequest> getAllRequests() {
        return new ArrayList<>(requests);
    }

    public int getPendingRequestCount() {
        int count = 0;
        for (BloodRequest r : requests) {
            if (BloodRequest.STATUS_PENDING.equalsIgnoreCase(r.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public HashMap<String, Integer> getStatusSummaryCounts() {
        HashMap<String, Integer> counts = new HashMap<>();
        for (String status : BloodRequest.VALID_STATUSES) {
            counts.put(status, 0);
        }
        for (BloodRequest r : requests) {
            counts.put(r.getStatus(), counts.getOrDefault(r.getStatus(), 0) + 1);
        }
        return counts;
    }
}
