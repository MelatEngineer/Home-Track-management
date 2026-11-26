package com.hemotrack.gui;

import com.hemotrack.main.BloodBankSystem;
import com.hemotrack.model.BloodRequest;
import com.hemotrack.model.BloodUnit;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.model.Hospital;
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
 * Screen 7: Blood Request Management module (Member 3).
 */
public class RequestPanel extends JPanel {
    private final BloodBankSystem system;
    private final Runnable onDataChanged;

    private final JTextField requestIdField = Theme.createTextField();
    private final JComboBox<String> hospitalCombo = Theme.createComboBox(new String[]{});
    private final JComboBox<String> bloodGroupCombo = Theme.createComboBox(
            BloodUnit.VALID_BLOOD_GROUPS.toArray(new String[0]));
    private final JTextField quantityField = Theme.createTextField();
    private final JTextField requestDateField = Theme.createTextField();
    private final JComboBox<String> statusCombo = Theme.createComboBox(
            BloodRequest.VALID_STATUSES.toArray(new String[0]));
    private final JTextField searchField = Theme.createTextField();

    private final DefaultTableModel tableModel;
    private final JTable table;

    public RequestPanel(BloodBankSystem system, Runnable onDataChanged) {
        this.system = system;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Administrative boundary banner
        JPanel noticeBanner = Theme.createWhiteCard(12);
        noticeBanner.setLayout(new BorderLayout());
        noticeBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNING_AMBER, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        JLabel noticeLabel = new JLabel(
                "Administrative Request Tracking Only: HemoTrack does not determine medical transfusion "
                        + "compatibility or authorize clinical release of blood.");
        noticeLabel.setFont(Theme.FONT_SMALL);
        noticeLabel.setForeground(Theme.TEXT_PRIMARY);
        noticeBanner.add(noticeLabel, BorderLayout.CENTER);

        JPanel formCard = Theme.createWhiteCard(16);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.add(Theme.createSectionTitle("Create Request or Update Request Status"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Theme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);

        addField(grid, gbc, 0, 0, "Request ID", requestIdField);
        addField(grid, gbc, 1, 0, "Registered Hospital", hospitalCombo);
        addField(grid, gbc, 2, 0, "Requested Blood Group", bloodGroupCombo);

        addField(grid, gbc, 0, 1, "Requested Quantity", quantityField);
        addField(grid, gbc, 1, 1, "Request Date (YYYY-MM-DD)", requestDateField);
        addField(grid, gbc, 2, 1, "Request Status", statusCombo);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonBar.setBackground(Theme.CARD_BG);
        JButton autoIdBtn = Theme.createSecondaryButton("Auto ID");
        JButton createBtn = Theme.createPrimaryButton("Create Request");
        JButton updateStatusBtn = Theme.createSecondaryButton("Update Selected Status");
        JButton clearBtn = Theme.createSecondaryButton("Clear");

        autoIdBtn.addActionListener(e -> requestIdField.setText(system.getRequestService().generateNextRequestId()));
        createBtn.addActionListener(e -> createRequest());
        updateStatusBtn.addActionListener(e -> updateSelectedStatus());
        clearBtn.addActionListener(e -> clearForm());

        buttonBar.add(autoIdBtn);
        buttonBar.add(createBtn);
        buttonBar.add(updateStatusBtn);
        buttonBar.add(clearBtn);

        formCard.add(grid, BorderLayout.CENTER);
        formCard.add(buttonBar, BorderLayout.SOUTH);

        JPanel topWrapper = new JPanel(new BorderLayout(0, 12));
        topWrapper.setBackground(Theme.MAIN_BG);
        topWrapper.add(noticeBanner, BorderLayout.NORTH);
        topWrapper.add(formCard, BorderLayout.CENTER);

        JPanel tableCard = Theme.createWhiteCard(16);
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(Theme.CARD_BG);
        searchBar.add(Theme.createSectionTitle("Hospital Blood Requests"), BorderLayout.WEST);

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchControls.setBackground(Theme.CARD_BG);
        JButton searchBtn = Theme.createPrimaryButton("Search");
        JButton showAllBtn = Theme.createSecondaryButton("Show All");
        searchBtn.addActionListener(e ->
                loadTable(system.getRequestService().searchRequests(searchField.getText())));
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        searchControls.add(searchField);
        searchControls.add(searchBtn);
        searchControls.add(showAllBtn);
        searchBar.add(searchControls, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{"Request ID", "Hospital ID", "Hospital Name", "Blood Group", "Quantity", "Request Date", "Status"},
                0
        );
        table = Theme.createStyledTable(tableModel);
        table.getColumnModel().getColumn(6).setCellRenderer(new RequestStatusRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateSelection();
            }
        });

        tableCard.add(searchBar, BorderLayout.NORTH);
        tableCard.add(Theme.createStyledScrollPane(table), BorderLayout.CENTER);

        add(topWrapper, BorderLayout.NORTH);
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

    private String extractSelectedHospitalId() {
        Object selected = hospitalCombo.getSelectedItem();
        if (selected == null) {
            return null;
        }
        String text = selected.toString();
        if (!text.contains(" | ")) {
            return null;
        }
        return text.split(" \\| ")[0].trim();
    }

    private void createRequest() {
        try {
            String hospitalId = extractSelectedHospitalId();
            if (hospitalId == null) {
                throw new HemoTrackException("Please register and select an existing hospital first.");
            }
            String reqId = requestIdField.getText().trim();
            if (reqId.isEmpty()) {
                reqId = system.getRequestService().generateNextRequestId();
                requestIdField.setText(reqId);
            }
            int qty = ValidationUtil.parsePositiveInt(quantityField.getText(), "Requested Quantity");
            LocalDate date = ValidationUtil.parseDate(requestDateField.getText(), "Request Date");

            system.getRequestService().createRequest(
                    reqId,
                    hospitalId,
                    (String) bloodGroupCombo.getSelectedItem(),
                    qty,
                    date,
                    (String) statusCombo.getSelectedItem()
            );
            clearForm();
            onDataChanged.run();
            Theme.showSuccess(this, "Blood request created successfully.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void updateSelectedStatus() {
        String reqId = requestIdField.getText().trim();
        if (reqId.isEmpty()) {
            Theme.showError(this, "Select a request row or enter a Request ID.");
            return;
        }
        try {
            system.getRequestService().updateRequestStatus(
                    reqId, (String) statusCombo.getSelectedItem());
            onDataChanged.run();
            Theme.showSuccess(this, "Request status updated.");
        } catch (HemoTrackException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void populateSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        requestIdField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        String hospitalId = String.valueOf(tableModel.getValueAt(row, 1));
        for (int i = 0; i < hospitalCombo.getItemCount(); i++) {
            if (hospitalCombo.getItemAt(i).startsWith(hospitalId + " | ")) {
                hospitalCombo.setSelectedIndex(i);
                break;
            }
        }
        bloodGroupCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 3)));
        quantityField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        requestDateField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
        statusCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 6)));
    }

    private void clearForm() {
        requestIdField.setText(system.getRequestService().generateNextRequestId());
        bloodGroupCombo.setSelectedIndex(0);
        quantityField.setText("1");
        requestDateField.setText(LocalDate.now().toString());
        statusCombo.setSelectedItem(BloodRequest.STATUS_PENDING);
        table.clearSelection();
    }

    public void refreshData() {
        String previousHosp = extractSelectedHospitalId();
        hospitalCombo.removeAllItems();
        ArrayList<Hospital> hospitals = system.getHospitalService().getAllHospitals();
        if (hospitals.isEmpty()) {
            hospitalCombo.addItem("No registered hospitals available");
        } else {
            int selectIdx = 0;
            for (int i = 0; i < hospitals.size(); i++) {
                Hospital h = hospitals.get(i);
                hospitalCombo.addItem(h.getHospitalId() + " | " + h.getHospitalName());
                if (previousHosp != null && h.getHospitalId().equalsIgnoreCase(previousHosp)) {
                    selectIdx = i;
                }
            }
            hospitalCombo.setSelectedIndex(selectIdx);
        }
        loadTable(system.getRequestService().searchRequests(searchField.getText()));
    }

    private void loadTable(ArrayList<BloodRequest> list) {
        tableModel.setRowCount(0);
        for (BloodRequest r : list) {
            Hospital h = system.getHospitalService().findById(r.getHospitalId());
            String hospitalName = (h == null) ? "Unknown / Deleted" : h.getHospitalName();
            tableModel.addRow(new Object[]{
                r.getRequestId(),
                r.getHospitalId(),
                hospitalName,
                r.getRequestedBloodGroup(),
                r.getRequestedQuantity(),
                r.getRequestDate().toString(),
                r.getStatus()
            });
        }
    }

    private static class RequestStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            setBackground(isSelected ? Theme.TABLE_SELECTION_BG : Theme.MAIN_BG);
            String status = (value == null) ? "" : value.toString();
            if (BloodRequest.STATUS_FULFILLED.equalsIgnoreCase(status)) {
                setForeground(Theme.SUCCESS_GREEN);
            } else if (BloodRequest.STATUS_APPROVED.equalsIgnoreCase(status)) {
                setForeground(Theme.PRIMARY_BLUE);
            } else if (BloodRequest.STATUS_REJECTED.equalsIgnoreCase(status)) {
                setForeground(Theme.ERROR_RED);
            } else {
                setForeground(Theme.WARNING_AMBER);
            }
            setFont(Theme.FONT_LABEL);
            return c;
        }
    }
}
