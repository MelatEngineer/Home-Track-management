package com.hemotrack.gui;

import com.hemotrack.main.BloodBankSystem;
import com.hemotrack.model.User;
import com.hemotrack.storage.FileManager;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Screen 9: Application Information, Session Details, Storage & Safety Boundaries.
 */
public class SettingsPanel extends JPanel {
    private final BloodBankSystem system;
    private final JLabel sessionLabel = new JLabel();

    public SettingsPanel(BloodBankSystem system) {
        this.system = system;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setBackground(Theme.MAIN_BG);

        // Card 1: Application Overview
        JPanel appCard = Theme.createWhiteCard(18);
        appCard.setLayout(new BoxLayout(appCard, BoxLayout.Y_AXIS));
        appCard.add(Theme.createSectionTitle("About HemoTrack"));
        appCard.add(new JLabel(" "));
        appCard.add(infoText(
                "<html><b>Project:</b> HemoTrack - Blood Bank Inventory &amp; Donation Management System<br><br>"
                        + "<b>Tagline:</b> Tracking Donations. Managing Blood. Supporting Life.<br><br>"
                        + "<b>Platform:</b> Java Swing Desktop Prototype (CSV Local Persistence)<br><br>"
                        + "<b>Purpose:</b> Academic OOP prototype demonstrating encapsulation, inheritance, "
                        + "polymorphism, abstraction, interfaces, collections, file I/O, and exception handling.</html>"));

        // Card 2: Session & Demo Accounts
        JPanel sessionCard = Theme.createWhiteCard(18);
        sessionCard.setLayout(new BoxLayout(sessionCard, BoxLayout.Y_AXIS));
        sessionCard.add(Theme.createSectionTitle("Active Demonstration Session & Storage"));
        sessionCard.add(new JLabel(" "));
        sessionLabel.setFont(Theme.FONT_BODY);
        sessionLabel.setForeground(Theme.TEXT_PRIMARY);
        sessionCard.add(sessionLabel);

        // Card 3: Security & Clinical Safety Boundaries
        JPanel safetyCard = Theme.createWhiteCard(18);
        safetyCard.setLayout(new BoxLayout(safetyCard, BoxLayout.Y_AXIS));
        safetyCard.add(Theme.createSectionTitle("Security & Clinical Safety Scope"));
        safetyCard.add(new JLabel(" "));
        safetyCard.add(infoText(
                "<html><ul>"
                        + "<li>Uses clearly identified demonstration login accounts only.</li>"
                        + "<li>Do not store real patient or personal medical records.</li>"
                        + "<li>Does NOT evaluate donor medical eligibility.</li>"
                        + "<li>Does NOT determine blood transfusion compatibility.</li>"
                        + "<li>Does NOT authorize clinical blood release.</li>"
                        + "<li>Not clinically validated for hospital production use.</li>"
                        + "</ul></html>"));

        // Card 4: Group Division
        JPanel teamCard = Theme.createWhiteCard(18);
        teamCard.setLayout(new BoxLayout(teamCard, BoxLayout.Y_AXIS));
        teamCard.add(Theme.createSectionTitle("Three-Member Development Division"));
        teamCard.add(new JLabel(" "));
        teamCard.add(infoText(
                "<html>"
                        + "<b>Member 1 (Donor &amp; Donation):</b> Person, Donor, Staff, Donation, Donor/Donation Services &amp; GUI.<br><br>"
                        + "<b>Member 2 (Inventory &amp; Expiry):</b> BloodUnit, BloodInventory, InventoryService, InventoryPanel &amp; Expiry Monitoring.<br><br>"
                        + "<b>Member 3 (Hospitals, Requests &amp; Integration):</b> Hospital, BloodRequest, FileManager, ReportGenerator, Login, Dashboard &amp; Integration."
                        + "</html>"));

        grid.add(appCard);
        grid.add(sessionCard);
        grid.add(safetyCard);
        grid.add(teamCard);

        add(grid, BorderLayout.CENTER);
        refreshData();
    }

    private JLabel infoText(String html) {
        JLabel label = new JLabel(html);
        label.setFont(Theme.FONT_BODY);
        label.setForeground(Theme.TEXT_PRIMARY);
        return label;
    }

    public void refreshData() {
        User current = system.getCurrentUser();
        String userBlock = (current == null)
                ? "Not signed in"
                : current.getFullName() + " (" + current.getUsername() + " - " + current.getRole() + ")";
        String dataDir = (system.getStorage() instanceof FileManager)
                ? ((FileManager) system.getStorage()).getDataDirectoryPath()
                : "data/";
        String exportDir = system.getReportGenerator().getExportDirectoryPath();

        sessionLabel.setText(
                "<html><b>Logged-in User:</b> " + userBlock + "<br><br>"
                        + "<b>Demo Accounts:</b> admin / admin123 &nbsp;|&nbsp; staff / staff123<br><br>"
                        + "<b>Data Directory:</b> " + dataDir + "<br><br>"
                        + "<b>Exports Directory:</b> " + exportDir + "</html>");
    }
}
