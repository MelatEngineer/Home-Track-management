package com.hemotrack.gui;

import com.hemotrack.main.BloodBankSystem;
import com.hemotrack.model.Donation;
import com.hemotrack.model.Donor;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.service.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Screen 4: Donation Management module (Member 1).
 */
public class DonationPanel extends JPanel {
    private final BloodBankSystem system;
    private final Runnable onDataChanged;

    private final JTextField donationIdField = Theme.createTextField();
    private final JComboBox<String> donorCombo = Theme.createComboBox(new String[]{});
    private final JTextField bloodGroupField = Theme.createTextField();
    private final JTextField donationDateField = Theme.createTextField();
    private final JTextField unitsField = Theme.createTextField();
    private final JTextField notesField = Theme.createTextField();
    private final JTextField searchField = Theme.createTextField();

    private final DefaultTableModel tableModel;

    public DonationPanel(BloodBankSystem system, Runnable onDataChanged) {
        this.system = system;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        bloodGroupField.setEditable(false);

        JPanel formCard = Theme.createWhiteCard(16);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.add(Theme.createSectionTitle("Record New Blood Donation"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Theme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);

        addField(grid, gbc, 0, 0, "Donation ID", donationIdField);
        addField(grid, gbc, 1, 0, "Select Registered Donor", donorCombo);
        addField(grid, gbc, 2, 0, "Recorded Blood Group", bloodGroupField);

        addField(grid, gbc, 0, 1, "Donation Date (YYYY-MM-DD)", donationDateField);
        addField(grid, gbc, 1, 1, "Units Collected", unitsField);
        addField(grid, gbc, 2, 1, "Administrative Notes", notesField);

        donorCombo.addActionListener(e -> syncSelectedDonorBloodGroup());

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonBar.setBackground(Theme.CARD_BG);
        JButton autoIdBtn = Theme.createSecondaryButton("Auto ID");
        JButton recordBtn = Theme.createPrimaryButton("Record Donation");
        JButton clearBtn = Theme.createSecondaryButton("Clear");

        autoIdBtn.addActionListener(e ->
                donationIdField.setText(system.getDonationService().generateNextDonationId()));
        recordBtn.addActionListener(e -> recordDonation());
        clearBtn.addActionListener(e -> clearForm());

        buttonBar.add(autoIdBtn);
        buttonBar.add(recordBtn);
        buttonBar.add(clearBtn);

        formCard.add(grid, BorderLayout.CENTER);
        formCard.add(buttonBar, BorderLayout.SOUTH);

        JPanel tableCard = Theme.createWhiteCard(16);
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(Theme.CARD_BG);
        searchBar.add(Theme.createSectionTitle("Donation History"), BorderLayout.WEST);

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchControls.setBackground(Theme.CARD_BG);
        JButton searchBtn = Theme.createPrimaryButton("Search");
        JButton showAllBtn = Theme.createSecondaryButton("Show All");
        searchBtn.addActionListener(e ->
                loadTable(system.getDonationService().searchDonations(searchField.getText())));
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        searchControls.add(searchField);
        searchControls.add(searchBtn);
        searchControls.add(showAllBtn);
        searchBar.add(searchControls, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{"Donation ID", "Donor ID", "Donor Name", "Blood Group", "Donation Date", "Units", "Notes"},
                0
        );
        JTable table = Theme.createStyledTable(tableModel);

        tableCard.add(searchBar, BorderLayout.NORTH);
        tableCard.add(Theme.createStyledScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
        clearForm();
    }

    private void addField(JPanel grid, GridBagConstraints gbc, int col, int row,
                          String labelText, java.awt.Component comp) {
        gbc.gridx = col;
        gbc.gridy = row * 2;
        gbc.weightx = 1.0;
        grid.add(Theme.createLabel(labelText), gbc);

        gbc.gridy = row * 2 + 1;
        grid.add(comp, gbc);
    }

    private void syncSelectedDonorBloodGroup() {
        String donorId = extractSelectedDonorId();
        if (donorId == null) {
            bloodGroupField.setText("");
            return;
        }
        Donor donor = system.getDonorService().findById(donorId);
        bloodGroupField.setText(donor == null ? "" : donor.getBloodGroup());
    }

    private String extractSelectedDonorId() {
        Object selected = donorCombo.getSelectedItem();
        if (selected == null) {
            return null;
        }
        String text = selected.toString();
        if (!text.contains(" | ")) {
            return null;
        }
        return text.split(" \\| ")[0].trim();
    }

    private void recordDonation() {
        try {
            String donorId = extractSelectedDonorId();
            if (donorId == null) {
                throw new HemoTrackException("Please register and select an existing donor first.");
            }
            String donId = donationIdField.getText().trim();
            if (donId.isEmpty()) {
                donId = system.getDonationService().generateNextDonationId();
                donationIdField.setText(donId);
            }
            LocalDate date = ValidationUtil.parseDate(donationDateField.getText(), "Donation Date");
            int units = ValidationUtil.parsePositiveInt(unitsField.getText(), "Units Collected");

            system.getDonationService().recordDonation(
                    donId, donorId, date, units, notesField.getText());
            clearForm();
            onDataChanged.run();
            Theme.showSuccess(this, "Donation recorded successfully.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void clearForm() {
        donationIdField.setText(system.getDonationService().generateNextDonationId());
        donationDateField.setText(LocalDate.now().toString());
        unitsField.setText("1");
        notesField.setText("");
    }

    public void refreshData() {
        String previousSelection = extractSelectedDonorId();
        donorCombo.removeAllItems();
        ArrayList<Donor> donors = system.getDonorService().getAllDonors();
        if (donors.isEmpty()) {
            donorCombo.addItem("No registered donors available");
            bloodGroupField.setText("");
        } else {
            int selectIdx = 0;
            for (int i = 0; i < donors.size(); i++) {
                Donor d = donors.get(i);
                donorCombo.addItem(d.getId() + " | " + d.getFullName() + " (" + d.getBloodGroup() + ")");
                if (previousSelection != null && d.getId().equalsIgnoreCase(previousSelection)) {
                    selectIdx = i;
                }
            }
            donorCombo.setSelectedIndex(selectIdx);
            syncSelectedDonorBloodGroup();
        }
        loadTable(system.getDonationService().searchDonations(searchField.getText()));
    }

    private void loadTable(ArrayList<Donation> list) {
        tableModel.setRowCount(0);
        for (Donation dn : list) {
            Donor d = system.getDonorService().findById(dn.getDonorId());
            String donorName = (d == null) ? "Unknown / Deleted" : d.getFullName();
            tableModel.addRow(new Object[]{
                dn.getDonationId(),
                dn.getDonorId(),
                donorName,
                dn.getBloodGroup(),
                dn.getDonationDate().toString(),
                dn.getUnitsCollected(),
                dn.getNotes()
            });
        }
    }
}
