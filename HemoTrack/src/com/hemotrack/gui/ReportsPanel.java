package com.hemotrack.gui;

import com.hemotrack.main.BloodBankSystem;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.reports.ReportGenerator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * Screen 8: Reports viewing and CSV/TXT export module (Member 3).
 */
public class ReportsPanel extends JPanel {
    private final BloodBankSystem system;
    private final JComboBox<String> reportCombo;
    private final JTextArea previewArea;
    private final JLabel exportStatusLabel;

    public ReportsPanel(BloodBankSystem system) {
        this.system = system;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel controlsCard = Theme.createWhiteCard(16);
        controlsCard.setLayout(new BorderLayout(12, 10));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setBackground(Theme.CARD_BG);
        left.add(Theme.createLabel("Select Report:"));
        reportCombo = Theme.createComboBox(ReportGenerator.getAvailableReportTypes());
        reportCombo.addActionListener(e -> refreshData());
        left.add(reportCombo);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(Theme.CARD_BG);
        JButton previewBtn = Theme.createPrimaryButton("Generate Preview");
        JButton exportCsvBtn = Theme.createSecondaryButton("Export CSV");
        JButton exportTxtBtn = Theme.createSecondaryButton("Export TXT");

        previewBtn.addActionListener(e -> refreshData());
        exportCsvBtn.addActionListener(e -> exportReport(true));
        exportTxtBtn.addActionListener(e -> exportReport(false));

        right.add(previewBtn);
        right.add(exportCsvBtn);
        right.add(exportTxtBtn);

        exportStatusLabel = new JLabel("Exports are saved into: "
                + system.getReportGenerator().getExportDirectoryPath());
        exportStatusLabel.setFont(Theme.FONT_SMALL);
        exportStatusLabel.setForeground(Theme.TEXT_SECONDARY);

        controlsCard.add(left, BorderLayout.WEST);
        controlsCard.add(right, BorderLayout.EAST);
        controlsCard.add(exportStatusLabel, BorderLayout.SOUTH);

        JPanel previewCard = Theme.createWhiteCard(16);
        previewCard.setLayout(new BorderLayout(0, 10));
        previewCard.add(Theme.createSectionTitle("Report Preview"), BorderLayout.NORTH);

        previewArea = new JTextArea();
        previewArea.setFont(Theme.FONT_MONO);
        previewArea.setForeground(Theme.TEXT_PRIMARY);
        previewArea.setBackground(Theme.MAIN_BG);
        previewArea.setEditable(false);
        previewArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        previewCard.add(Theme.createStyledScrollPane(previewArea), BorderLayout.CENTER);

        add(controlsCard, BorderLayout.NORTH);
        add(previewCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        String selected = (String) reportCombo.getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            previewArea.setText(system.getReportGenerator().generateReport(selected));
            previewArea.setCaretPosition(0);
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void exportReport(boolean csv) {
        String selected = (String) reportCombo.getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            String baseName = "hemotrack_" + selected.toLowerCase().replace(' ', '_');
            File exported = csv
                    ? system.getReportGenerator().exportReportToCsv(selected, baseName)
                    : system.getReportGenerator().exportReportToText(selected, baseName);
            exportStatusLabel.setText("Last exported file: " + exported.getAbsolutePath());
            exportStatusLabel.setForeground(Theme.SUCCESS_GREEN);
            Theme.showSuccess(this, "Report exported successfully to:\n" + exported.getAbsolutePath());
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
