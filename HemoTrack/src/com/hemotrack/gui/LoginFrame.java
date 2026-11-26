package com.hemotrack.gui;

import com.hemotrack.main.BloodBankSystem;
import com.hemotrack.model.HemoTrackException;
import com.hemotrack.model.User;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Screen 1: White-background login screen for HemoTrack demonstration accounts.
 */
public class LoginFrame extends JFrame {
    private final BloodBankSystem system;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel statusLabel;

    public LoginFrame(BloodBankSystem system) {
        this.system = system;
        setTitle("HemoTrack - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 580);
        setMinimumSize(new Dimension(460, 520));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.MAIN_BG);
        root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel card = Theme.createWhiteCard(28);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(410, 470));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        brandRow.setBackground(Theme.CARD_BG);
        brandRow.setAlignmentX(CENTER_ALIGNMENT);
        JLabel iconLabel = new JLabel(new Theme.BloodDropIcon(28, Theme.BLOOD_RED));
        JLabel titleLabel = new JLabel("HemoTrack");
        titleLabel.setFont(Theme.FONT_APP_TITLE);
        titleLabel.setForeground(Theme.SIDEBAR_BG);
        brandRow.add(iconLabel);
        brandRow.add(titleLabel);

        JLabel subtitle = new JLabel("Blood Bank Inventory & Donation Management");
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(Theme.TEXT_SECONDARY);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Tracking Donations. Managing Blood. Supporting Life.");
        tagline.setFont(Theme.FONT_SMALL);
        tagline.setForeground(Theme.BLOOD_RED);
        tagline.setAlignmentX(CENTER_ALIGNMENT);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.CARD_BG);
        formPanel.setMaximumSize(new Dimension(360, 175));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        gbc.gridy = 0;
        gbc.insets = new Insets(4, 0, 4, 0);
        formPanel.add(Theme.createLabel("Username"), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        usernameField = Theme.createTextField();
        usernameField.setText("admin");
        formPanel.add(usernameField, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(4, 0, 4, 0);
        formPanel.add(Theme.createLabel("Password"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        passwordField = Theme.createPasswordField();
        passwordField.setText("admin123");
        formPanel.add(passwordField, gbc);

        JButton loginButton = Theme.createPrimaryButton("Sign In to HemoTrack");
        loginButton.setMaximumSize(new Dimension(360, 40));
        loginButton.setAlignmentX(CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.ERROR_RED);
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);

        JPanel demoBox = new JPanel(new BorderLayout());
        demoBox.setBackground(Theme.MAIN_BG);
        demoBox.setBorder(Theme.paddedLineBorder());
        demoBox.setMaximumSize(new Dimension(360, 88));
        JLabel demoInfo = new JLabel(
                "<html><b>Demonstration Credentials (Academic Prototype):</b><br>"
                        + "Admin: <code>admin</code> / <code>admin123</code> &nbsp;&nbsp;|&nbsp;&nbsp; "
                        + "Staff: <code>staff</code> / <code>staff123</code></html>");
        demoInfo.setFont(Theme.FONT_SMALL);
        demoInfo.setForeground(Theme.TEXT_SECONDARY);
        demoBox.add(demoInfo, BorderLayout.CENTER);

        card.add(brandRow);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(4));
        card.add(tagline);
        card.add(Box.createVerticalStrut(22));
        card.add(formPanel);
        card.add(loginButton);
        card.add(Box.createVerticalStrut(10));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(demoBox);

        getRootPane().setDefaultButton(loginButton);
        root.add(card);
        setContentPane(root);
    }

    private void handleLogin() {
        try {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            User user = system.getAuthService().authenticate(username, password);
            system.setCurrentUser(user);
            dispose();
            MainFrame mainFrame = new MainFrame(system);
            mainFrame.setVisible(true);
        } catch (HemoTrackException ex) {
            statusLabel.setText(ex.getMessage());
        }
    }
}
