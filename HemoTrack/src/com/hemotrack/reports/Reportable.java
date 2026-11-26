package com.hemotrack.reports;

import com.hemotrack.model.HemoTrackException;
import java.io.File;

/**
 * Contract for generating and exporting administrative reports.
 */
public interface Reportable {
    String generateReport(String reportType) throws HemoTrackException;

    File exportReportToCsv(String reportType, String fileName) throws HemoTrackException;

    File exportReportToText(String reportType, String fileName) throws HemoTrackException;
}
