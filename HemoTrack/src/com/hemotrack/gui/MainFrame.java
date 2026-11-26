package com.hemotrack.gui;

import com.hemotrack.main.BloodBankSystem;
import com.hemotrack.model.User;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Main application frame featuring the #17365D navy navigation sidebar
 * and pure white (#FFFFFF) CardLayout workspace for all modules.
 */
public class MainFrame extends JFrame {
    public static final String SCREEN_DASHBOARD = "Dashboard";
    public static final String SCREEN_DONORS = "Donors";
    public static final String SCREEN_DONATIONS = "Donations";
    public static final String SCREEN_INVENTORY = "Blood Inventory";
    public static final String SCREEN_HOSPITALS = "Hospitals";
    public static final String SCREEN_REQUESTS = "Blood Requests";
    public static final String SCREEN_REPORTS = "Reports";
    public static final String SCREEN_SETTINGS = "Settings & Info";

    private final BloodBankSystem system;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);
    private final JLabel pageTitleLabel = new JLabel(SCREEN_DASHBOARD);
    private final Map<String, SidebarButton> navButtons = new LinkedHashMap<>();

    private final DashboardPanel dashboardPanel;
    private final DonorPanel donorPanel;
    private final DonationPanel donationPanel;
    private final InventoryPanel inventoryPanel;
    private final HospitalPanel hospitalPanel;
    private final RequestPanel requestPanel;
    private final ReportsPanel reportsPanel;
    private final SettingsPanel settingsPanel;

    private String activeScreen = SCREEN_DASHBOARD;

    public MainFrame(BloodBankSystem system) {
        this.system = system;
        setTitle("HemoTrack - Blood Bank Inventory & Donation Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(1060, 680));
        setLocationRelativeTo(null);

        Runnable onDataChanged = this::refreshAllPanels;

        this.dashboardPanel = new DashboardPanel(system, this::navigateTo);
        this.donorPanel = new DonorPanel(system, onDataChanged);
        this.donationPanel = new DonationPanel(system, onDataChanged);
        this.inventoryPanel = new InventoryPanel(system, onDataChanged);
        this.hospitalPanel = new HospitalPanel(system, onDataChanged);
        this.requestPanel = new RequestPanel(system, onDataChanged);
        this.reportsPanel = new ReportsPanel(system);
        this.settingsPanel = new SettingsPanel(system);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.MAIN_BG);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMainWorkspace(), BorderLayout.CENTER);

        setContentPane(root);
        navigateTo(SCREEN_DASHBOARD);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 18, 14));

        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setBackground(Theme.SIDEBAR_BG);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 18, 8));

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logoRow.setBackground(Theme.SIDEBAR_BG);
        logoRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel dropIcon = new JLabel(new Theme.BloodDropIcon(22, Theme.BLOOD_RED));
        JLabel appName = new JLabel("HemoTrack");
        appName.setFont(Theme.FONT_APP_TITLE);
        appName.setForeground(Color.WHITE);
        logoRow.add(dropIcon);
        logoRow.add(appName);

        JLabel tagline = new JLabel("Tracking Donations. Supporting Life.");
        tagline.setFont(Theme.FONT_SMALL);
        tagline.setForeground(new Color(0xCB, 0xD5, 0xE1));
        tagline.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 0));
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        brandPanel.add(logoRow);
        brandPanel.add(tagline);

        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBackground(Theme.SIDEBAR_BG);

        String[] screens = {
            SCREEN_DASHBOARD,
            SCREEN_DONORS,
            SCREEN_DONATIONS,
            SCREEN_INVENTORY,
            SCREEN_HOSPITALS,
            SCREEN_REQUESTS,
            SCREEN_REPORTS,
            SCREEN_SETTINGS
        };
        for (String key : screens) {
            SidebarButton btn = new SidebarButton(key);
            btn.addActionListener(e -> navigateTo(key));
            navButtons.put(key, btn);
            navList.add(btn);
            navList.add(Box.createVerticalStrut(6));
        }

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.SIDEBAR_BG);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        SidebarButton logoutBtn = new SidebarButton("Logout");
        logoutBtn.addActionListener(e -> handleLogout());
        footer.add(logoutBtn, BorderLayout.CENTER);

        sidebar.add(brandPanel, BorderLayout.NORTH);
        sidebar.add(navList, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildMainWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(Theme.MAIN_BG);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.MAIN_BG);
        topBar.setPreferredSize(new Dimension(0, 62));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_GRAY),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));

        pageTitleLabel.setFont(Theme.FONT_PAGE_TITLE);
        pageTitleLabel.setForeground(Theme.TEXT_PRIMARY);

        JPanel rightMeta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightMeta.setBackground(Theme.MAIN_BG);

        JLabel protoBadge = new JLabel("Academic Administrative Prototype");
        protoBadge.setFont(Theme.FONT_SMALL);
        protoBadge.setForeground(Theme.BLOOD_RED);
        protoBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xFE, 0xCA, 0xCA), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        User current = system.getCurrentUser();
        String userText = (current == null)
                ? "Demo User"
                : current.getFullName() + " (" + current.getRole() + ")";
        JLabel userLabel = new JLabel(userText);
        userLabel.setFont(Theme.FONT_SMALL);
        userLabel.setForeground(Theme.TEXT_SECONDARY);

        rightMeta.add(protoBadge);
        rightMeta.add(userLabel);

        topBar.add(pageTitleLabel, BorderLayout.WEST);
        topBar.add(rightMeta, BorderLayout.EAST);

        contentCards.setBackground(Theme.MAIN_BG);
        contentCards.add(dashboardPanel, SCREEN_DASHBOARD);
        contentCards.add(donorPanel, SCREEN_DONORS);
        contentCards.add(donationPanel, SCREEN_DONATIONS);
        contentCards.add(inventoryPanel, SCREEN_INVENTORY);
        contentCards.add(hospitalPanel, SCREEN_HOSPITALS);
        contentCards.add(requestPanel, SCREEN_REQUESTS);
        contentCards.add(reportsPanel, SCREEN_REPORTS);
        contentCards.add(settingsPanel, SCREEN_SETTINGS);

        workspace.add(topBar, BorderLayout.NORTH);
        workspace.add(contentCards, BorderLayout.CENTER);
        return workspace;
    }

    public void navigateTo(String screenKey) {
        activeScreen = screenKey;
        pageTitleLabel.setText(screenKey);
        for (Map.Entry<String, SidebarButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(screenKey));
        }
        refreshScreen(screenKey);
        cardLayout.show(contentCards, screenKey);
    }

    private void refreshScreen(String screenKey) {
        switch (screenKey) {
            case SCREEN_DASHBOARD:
                dashboardPanel.refreshData();
                break;
            case SCREEN_DONORS:
                donorPanel.refreshData();
                break;
            case SCREEN_DONATIONS:
                donationPanel.refreshData();
                break;
            case SCREEN_INVENTORY:
                inventoryPanel.refreshData();
                break;
            case SCREEN_HOSPITALS:
                hospitalPanel.refreshData();
                break;
            case SCREEN_REQUESTS:
                requestPanel.refreshData();
                break;
            case SCREEN_REPORTS:
                reportsPanel.refreshData();
                break;
            case SCREEN_SETTINGS:
                settingsPanel.refreshData();
                break;
            default:
                break;
        }
    }

    public void refreshAllPanels() {
        dashboardPanel.refreshData();
        donorPanel.refreshData();
        donationPanel.refreshData();
        inventoryPanel.refreshData();
        hospitalPanel.refreshData();
        requestPanel.refreshData();
        reportsPanel.refreshData();
        settingsPanel.refreshData();
    }

    private void handleLogout() {
        system.setCurrentUser(null);
        dispose();
        LoginFrame loginFrame = new LoginFrame(system);
        loginFrame.setVisible(true);
    }

    /**
     * Navigation item button inside the #17365D sidebar.
     */
    private static class SidebarButton extends JButton {
        private boolean active = false;
        private boolean hovered = false;

        SidebarButton(String label) {
            super(label);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setForeground(Color.WHITE);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(210, 40));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 12));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(Theme.SIDEBAR_ACTIVE_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (hovered) {
                g2.setColor(Theme.SIDEBAR_HOVER_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
