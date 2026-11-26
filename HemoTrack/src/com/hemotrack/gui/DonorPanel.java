package com.hemotrack.gui;

import com.hemotrack.main.BloodBankSystem;
import com.hemotrack.model.BloodUnit;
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
 * Screen 3: Donor Management module (Member 1).
 */
public class DonorPanel extends JPanel {
    private final BloodBankSystem system;
    private final Runnable onDataChanged;

    private final JTextField idField = Theme.createTextField();
    private final JTextField nameField = Theme.createTextField();
    private final JTextField ageField = Theme.createTextField();
    private final JComboBox<String> genderCombo = Theme.createComboBox(
            new String[]{"Female", "Male", "Other"});
    private final JTextField phoneField = Theme.createTextField();
    private final JTextField addressField = Theme.createTextField();
    private final JComboBox<String> bloodGroupCombo = Theme.createComboBox(
            BloodUnit.VALID_BLOOD_GROUPS.toArray(new String[0]));
    private final JTextField registeredDateField = Theme.createTextField();
    private final JTextField searchField = Theme.createTextField();

    private final DefaultTableModel tableModel;
    private final JTable table;

    public DonorPanel(BloodBankSystem system, Runnable onDataChanged) {
        this.system = system;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top form card
        JPanel formCard = Theme.createWhiteCard(16);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.add(Theme.createSectionTitle("Register or Update Donor Record"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Theme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);

        // Row 0
        addField(grid, gbc, 0, 0, "Donor ID", idField);
        addField(grid, gbc, 1, 0, "Full Name", nameField);
        addField(grid, gbc, 2, 0, "Age", ageField);
        addField(grid, gbc, 3, 0, "Gender", genderCombo);

        // Row 1
        addField(grid, gbc, 0, 1, "Phone Number", phoneField);
        addField(grid, gbc, 1, 1, "Address", addressField);
        addField(grid, gbc, 2, 1, "Blood Group (Recorded)", bloodGroupCombo);
        addField(grid, gbc, 3, 1, "Registered Date (YYYY-MM-DD)", registeredDateField);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonBar.setBackground(Theme.CARD_BG);
        JButton autoIdBtn = Theme.createSecondaryButton("Auto ID");
        JButton addBtn = Theme.createPrimaryButton("Register Donor");
        JButton updateBtn = Theme.createSecondaryButton("Update Selected");
        JButton deleteBtn = Theme.createDangerButton("Delete Selected");
        JButton clearBtn = Theme.createSecondaryButton("Clear");

        autoIdBtn.addActionListener(e -> idField.setText(system.getDonorService().generateNextDonorId()));
        addBtn.addActionListener(e -> registerDonor());
        updateBtn.addActionListener(e -> updateDonor());
        deleteBtn.addActionListener(e -> deleteDonor());
        clearBtn.addActionListener(e -> clearForm());

        buttonBar.add(autoIdBtn);
        buttonBar.add(addBtn);
        buttonBar.add(updateBtn);
        buttonBar.add(deleteBtn);
        buttonBar.add(clearBtn);

        formCard.add(grid, BorderLayout.CENTER);
        formCard.add(buttonBar, BorderLayout.SOUTH);

        // Bottom table card
        JPanel tableCard = Theme.createWhiteCard(16);
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(Theme.CARD_BG);
        searchBar.add(Theme.createSectionTitle("Registered Donors"), BorderLayout.WEST);

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchControls.setBackground(Theme.CARD_BG);
        searchField.setToolTipText("Search by Donor ID, Name, or Blood Group");
        JButton searchBtn = Theme.createPrimaryButton("Search");
        JButton showAllBtn = Theme.createSecondaryButton("Show All");
        searchBtn.addActionListener(e -> loadTable(system.getDonorService().searchDonors(searchField.getText())));
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        searchControls.add(searchField);
        searchControls.add(searchBtn);
        searchControls.add(showAllBtn);
        searchBar.add(searchControls, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{"Donor ID", "Full Name", "Age", "Gender", "Phone", "Address", "Blood Group", "Registered"},
                0
        );
        table = Theme.createStyledTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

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

    private void registerDonor() {
        try {
            String id = idField.getText().trim();
            if (id.isEmpty()) {
                id = system.getDonorService().generateNextDonorId();
                idField.setText(id);
            }
            int age = ValidationUtil.parsePositiveInt(ageField.getText(), "Age");
            LocalDate regDate = ValidationUtil.parseDate(registeredDateField.getText(), "Registered Date");

            system.getDonorService().registerDonor(
                    id,
                    nameField.getText(),
                    age,
                    (String) genderCombo.getSelectedItem(),
                    phoneField.getText(),
                    addressField.getText(),
                    (String) bloodGroupCombo.getSelectedItem(),
                    regDate
            );
            clearForm();
            onDataChanged.run();
            Theme.showSuccess(this, "Donor registered successfully.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void updateDonor() {
        try {
            int age = ValidationUtil.parsePositiveInt(ageField.getText(), "Age");
            LocalDate regDate = ValidationUtil.parseDate(registeredDateField.getText(), "Registered Date");
            Donor updated = new Donor(
                    idField.getText(),
                    nameField.getText(),
                    age,
                    (String) genderCombo.getSelectedItem(),
                    phoneField.getText(),
                    addressField.getText(),
                    (String) bloodGroupCombo.getSelectedItem(),
                    regDate
            );
            system.getDonorService().updateDonor(updated);
            onDataChanged.run();
            Theme.showSuccess(this, "Donor updated successfully.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void deleteDonor() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            Theme.showError(this, "Select a donor row or enter a Donor ID to delete.");
            return;
        }
        if (!Theme.confirmAction(this, "Delete donor record '" + id + "'?")) {
            return;
        }
        try {
            system.getDonorService().deleteDonor(id);
            clearForm();
            onDataChanged.run();
            Theme.showSuccess(this, "Donor deleted successfully.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        ageField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        genderCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 3)));
        phoneField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        addressField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
        bloodGroupCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 6)));
        registeredDateField.setText(String.valueOf(tableModel.getValueAt(row, 7)));
    }

    private void clearForm() {
        idField.setText(system.getDonorService().generateNextDonorId());
        nameField.setText("");
        ageField.setText("");
        genderCombo.setSelectedIndex(0);
        phoneField.setText("");
        addressField.setText("");
        bloodGroupCombo.setSelectedIndex(0);
        registeredDateField.setText(LocalDate.now().toString());
        table.clearSelection();
    }

    public void refreshData() {
        loadTable(system.getDonorService().searchDonors(searchField.getText()));
    }

    private void loadTable(ArrayList<Donor> list) {
        tableModel.setRowCount(0);
        for (Donor d : list) {
            tableModel.addRow(new Object[]{
                d.getId(),
                d.getFullName(),
                d.getAge(),
                d.getGender(),
                d.getPhoneNumber(),
                d.getAddress(),
                d.getBloodGroup(),
                d.getRegisteredDate().toString()
            });
        }
    }
}
