package com.hemotrack.gui;

import com.hemotrack.main.BloodBankSystem;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.model.Hospital;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Screen 6: Hospital Management module (Member 3).
 */
public class HospitalPanel extends JPanel {
    private final BloodBankSystem system;
    private final Runnable onDataChanged;

    private final JTextField idField = Theme.createTextField();
    private final JTextField nameField = Theme.createTextField();
    private final JTextField locationField = Theme.createTextField();
    private final JTextField contactNumberField = Theme.createTextField();
    private final JTextField contactPersonField = Theme.createTextField();
    private final JTextField searchField = Theme.createTextField();

    private final DefaultTableModel tableModel;
    private final JTable table;

    public HospitalPanel(BloodBankSystem system, Runnable onDataChanged) {
        this.system = system;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel formCard = Theme.createWhiteCard(16);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.add(Theme.createSectionTitle("Register or Update Hospital"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Theme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);

        addField(grid, gbc, 0, 0, "Hospital ID", idField);
        addField(grid, gbc, 1, 0, "Hospital Name", nameField);
        addField(grid, gbc, 2, 0, "Location", locationField);

        addField(grid, gbc, 0, 1, "Contact Number", contactNumberField);
        addField(grid, gbc, 1, 1, "Contact Person", contactPersonField);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonBar.setBackground(Theme.CARD_BG);
        JButton autoIdBtn = Theme.createSecondaryButton("Auto ID");
        JButton addBtn = Theme.createPrimaryButton("Register Hospital");
        JButton updateBtn = Theme.createSecondaryButton("Update Selected");
        JButton deleteBtn = Theme.createDangerButton("Delete Selected");
        JButton clearBtn = Theme.createSecondaryButton("Clear");

        autoIdBtn.addActionListener(e -> idField.setText(system.getHospitalService().generateNextHospitalId()));
        addBtn.addActionListener(e -> registerHospital());
        updateBtn.addActionListener(e -> updateHospital());
        deleteBtn.addActionListener(e -> deleteHospital());
        clearBtn.addActionListener(e -> clearForm());

        buttonBar.add(autoIdBtn);
        buttonBar.add(addBtn);
        buttonBar.add(updateBtn);
        buttonBar.add(deleteBtn);
        buttonBar.add(clearBtn);

        formCard.add(grid, BorderLayout.CENTER);
        formCard.add(buttonBar, BorderLayout.SOUTH);

        JPanel tableCard = Theme.createWhiteCard(16);
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(Theme.CARD_BG);
        searchBar.add(Theme.createSectionTitle("Registered Hospitals"), BorderLayout.WEST);

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchControls.setBackground(Theme.CARD_BG);
        JButton searchBtn = Theme.createPrimaryButton("Search");
        JButton showAllBtn = Theme.createSecondaryButton("Show All");
        searchBtn.addActionListener(e ->
                loadTable(system.getHospitalService().searchHospitals(searchField.getText())));
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        searchControls.add(searchField);
        searchControls.add(searchBtn);
        searchControls.add(showAllBtn);
        searchBar.add(searchControls, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{"Hospital ID", "Hospital Name", "Location", "Contact Number", "Contact Person"},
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

    private void registerHospital() {
        try {
            String id = idField.getText().trim();
            if (id.isEmpty()) {
                id = system.getHospitalService().generateNextHospitalId();
                idField.setText(id);
            }
            system.getHospitalService().registerHospital(
                    id,
                    nameField.getText(),
                    locationField.getText(),
                    contactNumberField.getText(),
                    contactPersonField.getText()
            );
            clearForm();
            onDataChanged.run();
            Theme.showSuccess(this, "Hospital registered successfully.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void updateHospital() {
        try {
            Hospital updated = new Hospital(
                    idField.getText(),
                    nameField.getText(),
                    locationField.getText(),
                    contactNumberField.getText(),
                    contactPersonField.getText()
            );
            system.getHospitalService().updateHospital(updated);
            onDataChanged.run();
            Theme.showSuccess(this, "Hospital updated successfully.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void deleteHospital() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            Theme.showError(this, "Select a hospital row or enter a Hospital ID to delete.");
            return;
        }
        if (!Theme.confirmAction(this, "Delete hospital record '" + id + "'?")) {
            return;
        }
        try {
            system.getHospitalService().deleteHospital(id);
            clearForm();
            onDataChanged.run();
            Theme.showSuccess(this, "Hospital deleted successfully.");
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
        locationField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        contactNumberField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        contactPersonField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
    }

    private void clearForm() {
        idField.setText(system.getHospitalService().generateNextHospitalId());
        nameField.setText("");
        locationField.setText("");
        contactNumberField.setText("");
        contactPersonField.setText("");
        table.clearSelection();
    }

    public void refreshData() {
        loadTable(system.getHospitalService().searchHospitals(searchField.getText()));
    }

    private void loadTable(ArrayList<Hospital> list) {
        tableModel.setRowCount(0);
        for (Hospital h : list) {
            tableModel.addRow(new Object[]{
                h.getHospitalId(),
                h.getHospitalName(),
                h.getLocation(),
                h.getContactNumber(),
                h.getContactPerson()
            });
        }
    }
}
