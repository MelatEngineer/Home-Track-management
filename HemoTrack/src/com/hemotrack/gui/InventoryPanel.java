package com.hemotrack.gui;

import com.hemotrack.main.BloodBankSystem;
import com.hemotrack.model.BloodUnit;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.service.InventoryService;
import com.hemotrack.service.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Screen 5: Blood Inventory Management & Expiry Monitoring module (Member 2).
 * Expired units are excluded from Available Stock views and counts.
 */
public class InventoryPanel extends JPanel {
    private static final String FILTER_AVAILABLE = "Available Stock (Non-Expired)";
    private static final String FILTER_EXPIRING = "Approaching Expiry (Next 7 Days)";
    private static final String FILTER_EXPIRED = "Expired Units (Excluded from Stock)";

    private final BloodBankSystem system;
    private final Runnable onDataChanged;

    private final JTextField unitIdField = Theme.createTextField();
    private final JComboBox<String> bloodGroupCombo = Theme.createComboBox(
            BloodUnit.VALID_BLOOD_GROUPS.toArray(new String[0]));
    private final JTextField quantityField = Theme.createTextField();
    private final JTextField collectionDateField = Theme.createTextField();
    private final JTextField expiryDateField = Theme.createTextField();
    private final JTextField sourceDonationField = Theme.createTextField();

    private final JComboBox<String> filterCombo = Theme.createComboBox(
            new String[]{FILTER_AVAILABLE, FILTER_EXPIRING, FILTER_EXPIRED});
    private final JTextField searchField = Theme.createTextField();
    private final JLabel stockSummaryLabel = new JLabel("Total Available Stock: 0 units");

    private final DefaultTableModel tableModel;
    private final JTable table;

    public InventoryPanel(BloodBankSystem system, Runnable onDataChanged) {
        this.system = system;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel formCard = Theme.createWhiteCard(16);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.add(Theme.createSectionTitle("Register or Update Blood Unit"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Theme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);

        addField(grid, gbc, 0, 0, "Blood Unit ID", unitIdField);
        addField(grid, gbc, 1, 0, "Blood Group", bloodGroupCombo);
        addField(grid, gbc, 2, 0, "Quantity (Units)", quantityField);

        addField(grid, gbc, 0, 1, "Collection Date (YYYY-MM-DD)", collectionDateField);
        addField(grid, gbc, 1, 1, "Expiry Date (YYYY-MM-DD)", expiryDateField);
        addField(grid, gbc, 2, 1, "Source Donation ID (Optional)", sourceDonationField);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonBar.setBackground(Theme.CARD_BG);
        JButton autoIdBtn = Theme.createSecondaryButton("Auto ID");
        JButton addBtn = Theme.createPrimaryButton("Add Blood Unit");
        JButton updateBtn = Theme.createSecondaryButton("Update Selected");
        JButton deleteBtn = Theme.createDangerButton("Delete Selected");
        JButton clearBtn = Theme.createSecondaryButton("Clear");

        autoIdBtn.addActionListener(e -> unitIdField.setText(system.getInventoryService().generateNextUnitId()));
        addBtn.addActionListener(e -> addUnit());
        updateBtn.addActionListener(e -> updateUnit());
        deleteBtn.addActionListener(e -> deleteUnit());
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

        JPanel topControls = new JPanel(new BorderLayout(10, 0));
        topControls.setBackground(Theme.CARD_BG);

        JPanel leftInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftInfo.setBackground(Theme.CARD_BG);
        leftInfo.add(Theme.createSectionTitle("Inventory Records"));
        stockSummaryLabel.setFont(Theme.FONT_LABEL);
        stockSummaryLabel.setForeground(Theme.BLOOD_RED);
        leftInfo.add(stockSummaryLabel);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightControls.setBackground(Theme.CARD_BG);
        filterCombo.addActionListener(e -> refreshTableOnly());
        JButton searchBtn = Theme.createPrimaryButton("Search");
        JButton showAllBtn = Theme.createSecondaryButton("Reset");
        searchBtn.addActionListener(e -> refreshTableOnly());
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            filterCombo.setSelectedIndex(0);
            refreshTableOnly();
        });
        rightControls.add(filterCombo);
        rightControls.add(searchField);
        rightControls.add(searchBtn);
        rightControls.add(showAllBtn);

        topControls.add(leftInfo, BorderLayout.WEST);
        topControls.add(rightControls, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{"Unit ID", "Blood Group", "Quantity", "Collection Date", "Expiry Date", "Donation Ref", "Status"},
                0
        );
        table = Theme.createStyledTable(tableModel);
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        tableCard.add(topControls, BorderLayout.NORTH);
        tableCard.add(Theme.createStyledScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
        clearForm();
    }

    private void addField(JPanel grid, GridBagConstraints gbc, int col, int row,
                          String labelText, Component comp) {
        gbc.gridx = col;
        gbc.gridy = row * 2;
        gbc.weightx = 1.0;
        grid.add(Theme.createLabel(labelText), gbc);

        gbc.gridy = row * 2 + 1;
        grid.add(comp, gbc);
    }

    private void addUnit() {
        try {
            String unitId = unitIdField.getText().trim();
            if (unitId.isEmpty()) {
                unitId = system.getInventoryService().generateNextUnitId();
                unitIdField.setText(unitId);
            }
            int qty = ValidationUtil.parsePositiveInt(quantityField.getText(), "Quantity");
            LocalDate collected = ValidationUtil.parseDate(collectionDateField.getText(), "Collection Date");
            LocalDate expiry = ValidationUtil.parseDate(expiryDateField.getText(), "Expiry Date");

            system.getInventoryService().addBloodUnit(
                    unitId,
                    (String) bloodGroupCombo.getSelectedItem(),
                    qty,
                    collected,
                    expiry,
                    sourceDonationField.getText()
            );
            clearForm();
            onDataChanged.run();
            Theme.showSuccess(this, "Blood unit added to inventory.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void updateUnit() {
        try {
            int qty = ValidationUtil.parsePositiveInt(quantityField.getText(), "Quantity");
            LocalDate collected = ValidationUtil.parseDate(collectionDateField.getText(), "Collection Date");
            LocalDate expiry = ValidationUtil.parseDate(expiryDateField.getText(), "Expiry Date");

            BloodUnit updated = new BloodUnit(
                    unitIdField.getText(),
                    (String) bloodGroupCombo.getSelectedItem(),
                    qty,
                    collected,
                    expiry,
                    sourceDonationField.getText()
            );
            system.getInventoryService().updateBloodUnit(updated);
            onDataChanged.run();
            Theme.showSuccess(this, "Blood unit updated.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void deleteUnit() {
        String unitId = unitIdField.getText().trim();
        if (unitId.isEmpty()) {
            Theme.showError(this, "Select a blood unit row or enter a Unit ID to delete.");
            return;
        }
        if (!Theme.confirmAction(this, "Delete blood unit '" + unitId + "'?")) {
            return;
        }
        try {
            system.getInventoryService().deleteBloodUnit(unitId);
            clearForm();
            onDataChanged.run();
            Theme.showSuccess(this, "Blood unit deleted.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        unitIdField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        bloodGroupCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 1)));
        quantityField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        collectionDateField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        expiryDateField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        sourceDonationField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
    }

    private void clearForm() {
        unitIdField.setText(system.getInventoryService().generateNextUnitId());
        bloodGroupCombo.setSelectedIndex(0);
        quantityField.setText("1");
        LocalDate today = LocalDate.now();
        collectionDateField.setText(today.toString());
        expiryDateField.setText(today.plusDays(35).toString());
        sourceDonationField.setText("");
        table.clearSelection();
    }

    public void refreshData() {
        stockSummaryLabel.setText("Total Available Stock: "
                + system.getInventoryService().getTotalAvailableQuantity() + " units");
        refreshTableOnly();
    }

    private void refreshTableOnly() {
        String filter = (String) filterCombo.getSelectedItem();
        String query = searchField.getText().trim().toLowerCase();

        ArrayList<BloodUnit> source;
        if (FILTER_EXPIRING.equals(filter)) {
            source = system.getInventoryService()
                    .getSoonToExpireUnits(InventoryService.DEFAULT_EXPIRY_ALERT_DAYS);
        } else if (FILTER_EXPIRED.equals(filter)) {
            source = system.getInventoryService().getExpiredUnits();
        } else {
            source = system.getInventoryService().getAvailableUnits();
        }

        tableModel.setRowCount(0);
        for (BloodUnit u : source) {
            if (!query.isEmpty()
                    && !u.getUnitId().toLowerCase().contains(query)
                    && !u.getBloodGroup().toLowerCase().contains(query)
                    && !u.getSourceDonationId().toLowerCase().contains(query)) {
                continue;
            }
            String status;
            if (u.isExpired()) {
                status = "Expired";
            } else if (u.isApproachingExpiry(InventoryService.DEFAULT_EXPIRY_ALERT_DAYS)) {
                status = "Expiring Soon";
            } else {
                status = "Available";
            }
            tableModel.addRow(new Object[]{
                u.getUnitId(),
                u.getBloodGroup(),
                u.getQuantity(),
                u.getCollectionDate().toString(),
                u.getExpiryDate().toString(),
                u.getSourceDonationId(),
                status
            });
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            setBackground(isSelected ? Theme.TABLE_SELECTION_BG : Theme.MAIN_BG);
            String text = (value == null) ? "" : value.toString();
            if ("Expired".equals(text)) {
                setForeground(Theme.ERROR_RED);
            } else if ("Expiring Soon".equals(text)) {
                setForeground(Theme.WARNING_AMBER);
            } else {
                setForeground(Theme.SUCCESS_GREEN);
            }
            setFont(Theme.FONT_LABEL);
            return c;
        }
    }
}
