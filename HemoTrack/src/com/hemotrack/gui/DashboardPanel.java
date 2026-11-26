package com.hemotrack.gui;

import com.hemotrack.main.BloodBankSystem;
import com.hemotrack.model.BloodRequest;
import com.hemotrack.model.BloodUnit;
import com.hemotrack.model.Hospital;
import com.hemotrack.service.InventoryService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Screen 2: Live administrative dashboard displaying KPI cards, available
 * blood group stock, soon-to-expire alerts, and pending hospital requests.
 */
public class DashboardPanel extends JPanel {
    private final BloodBankSystem system;
    private final Consumer<String> navigator;

    private final JLabel donorsValue = new JLabel("0");
    private final JLabel donationsValue = new JLabel("0");
    private final JLabel unitsValue = new JLabel("0");
    private final JLabel hospitalsValue = new JLabel("0");
    private final JLabel pendingReqValue = new JLabel("0");
    private final JLabel expiringValue = new JLabel("0");

    private final DefaultTableModel groupModel;
    private final DefaultTableModel alertsModel;
    private final DefaultTableModel requestsModel;

    public DashboardPanel(BloodBankSystem system, Consumer<String> navigator) {
        this.system = system;
        this.navigator = navigator;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top KPI grid (6 cards in 2 rows x 3 columns)
        JPanel kpiGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        kpiGrid.setBackground(Theme.MAIN_BG);
        kpiGrid.add(createKpiCard("Registered Donors", donorsValue,
                Theme.MetricIcon.Type.DONORS, Theme.PRIMARY_BLUE, MainFrame.SCREEN_DONORS));
        kpiGrid.add(createKpiCard("Recorded Donations", donationsValue,
                Theme.MetricIcon.Type.DONATIONS, Theme.BLOOD_RED, MainFrame.SCREEN_DONATIONS));
        kpiGrid.add(createKpiCard("Available Blood Units", unitsValue,
                Theme.MetricIcon.Type.INVENTORY, Theme.SUCCESS_GREEN, MainFrame.SCREEN_INVENTORY));
        kpiGrid.add(createKpiCard("Registered Hospitals", hospitalsValue,
                Theme.MetricIcon.Type.HOSPITALS, Theme.SIDEBAR_BG, MainFrame.SCREEN_HOSPITALS));
        kpiGrid.add(createKpiCard("Pending Blood Requests", pendingReqValue,
                Theme.MetricIcon.Type.REQUESTS, Theme.WARNING_AMBER, MainFrame.SCREEN_REQUESTS));
        kpiGrid.add(createKpiCard("Approaching Expiry (7d)", expiringValue,
                Theme.MetricIcon.Type.EXPIRY, Theme.BLOOD_RED, MainFrame.SCREEN_INVENTORY));

        // Center split summaries
        JPanel centerGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        centerGrid.setBackground(Theme.MAIN_BG);

        groupModel = new DefaultTableModel(new String[]{"Blood Group", "Available Units"}, 0);
        JTable groupTable = Theme.createStyledTable(groupModel);
        centerGrid.add(wrapTableCard("Available Stock by Blood Group", groupTable,
                "Excludes expired units"));

        alertsModel = new DefaultTableModel(new String[]{"Unit ID", "Group", "Qty", "Expiry Date"}, 0);
        JTable alertsTable = Theme.createStyledTable(alertsModel);
        centerGrid.add(wrapTableCard("Units Approaching Expiry", alertsTable,
                "Next " + InventoryService.DEFAULT_EXPIRY_ALERT_DAYS + " days"));

        requestsModel = new DefaultTableModel(new String[]{"Req ID", "Hospital", "Group", "Qty"}, 0);
        JTable requestsTable = Theme.createStyledTable(requestsModel);
        centerGrid.add(wrapTableCard("Pending Hospital Requests", requestsTable,
                "Administrative queue"));

        // Bottom administrative reminder
        JPanel footerCard = Theme.createWhiteCard(12);
        footerCard.setLayout(new BorderLayout());
        JLabel notice = new JLabel(
                "Administrative Notice: HemoTrack records and monitors inventory data for academic "
                        + "demonstration. It does not assess donor eligibility or authorize clinical blood release.");
        notice.setFont(Theme.FONT_SMALL);
        notice.setForeground(Theme.TEXT_SECONDARY);
        footerCard.add(notice, BorderLayout.CENTER);

        add(kpiGrid, BorderLayout.NORTH);
        add(centerGrid, BorderLayout.CENTER);
        add(footerCard, BorderLayout.SOUTH);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel,
                                 Theme.MetricIcon.Type iconType, Color accentColor,
                                 String targetScreen) {
        JPanel card = Theme.createWhiteCard(16);
        card.setLayout(new BorderLayout(12, 8));
        card.setPreferredSize(new Dimension(0, 108));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(Theme.CARD_BG);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_LABEL);
        titleLabel.setForeground(Theme.TEXT_SECONDARY);
        JLabel iconLabel = new JLabel(new Theme.MetricIcon(iconType, 34, accentColor));
        topRow.add(titleLabel, BorderLayout.WEST);
        topRow.add(iconLabel, BorderLayout.EAST);

        valueLabel.setFont(Theme.FONT_CARD_VALUE);
        valueLabel.setForeground(Theme.TEXT_PRIMARY);

        JButton openBtn = Theme.createSecondaryButton("Open");
        openBtn.setPreferredSize(new Dimension(74, 28));
        openBtn.addActionListener(e -> navigator.accept(targetScreen));

        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setBackground(Theme.CARD_BG);
        bottomRow.add(valueLabel, BorderLayout.WEST);
        bottomRow.add(openBtn, BorderLayout.EAST);

        card.add(topRow, BorderLayout.NORTH);
        card.add(bottomRow, BorderLayout.SOUTH);
        return card;
    }

    private JPanel wrapTableCard(String title, JTable table, String subtitle) {
        JPanel card = Theme.createWhiteCard(14);
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        header.setBackground(Theme.CARD_BG);
        JPanel stack = new JPanel(new BorderLayout(0, 2));
        stack.setBackground(Theme.CARD_BG);
        stack.add(Theme.createSectionTitle(title), BorderLayout.NORTH);
        stack.add(Theme.createSecondaryLabel(subtitle), BorderLayout.SOUTH);
        header.add(stack);

        card.add(header, BorderLayout.NORTH);
        card.add(Theme.createStyledScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        donorsValue.setText(String.valueOf(system.getDonorService().getDonorCount()));
        donationsValue.setText(String.valueOf(system.getDonationService().getDonationCount()));
        unitsValue.setText(String.valueOf(system.getInventoryService().getTotalAvailableQuantity()));
        hospitalsValue.setText(String.valueOf(system.getHospitalService().getHospitalCount()));
        pendingReqValue.setText(String.valueOf(system.getRequestService().getPendingRequestCount()));

        ArrayList<BloodUnit> expiring = system.getInventoryService()
                .getSoonToExpireUnits(InventoryService.DEFAULT_EXPIRY_ALERT_DAYS);
        expiringValue.setText(String.valueOf(expiring.size()));

        groupModel.setRowCount(0);
        HashMap<String, Integer> byGroup = system.getInventoryService().getAvailableQuantityByGroup();
        for (String group : BloodUnit.VALID_BLOOD_GROUPS) {
            groupModel.addRow(new Object[]{group, byGroup.getOrDefault(group, 0)});
        }

        alertsModel.setRowCount(0);
        for (BloodUnit u : expiring) {
            alertsModel.addRow(new Object[]{
                u.getUnitId(), u.getBloodGroup(), u.getQuantity(), u.getExpiryDate().toString()
            });
        }

        requestsModel.setRowCount(0);
        for (BloodRequest r : system.getRequestService().getAllRequests()) {
            if (BloodRequest.STATUS_PENDING.equalsIgnoreCase(r.getStatus())) {
                Hospital h = system.getHospitalService().findById(r.getHospitalId());
                String hospitalLabel = (h == null) ? r.getHospitalId() : h.getHospitalName();
                requestsModel.addRow(new Object[]{
                    r.getRequestId(), hospitalLabel, r.getRequestedBloodGroup(), r.getRequestedQuantity()
                });
            }
        }
    }
}
