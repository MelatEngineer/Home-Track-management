package com.hemotrack.main;

import com.hemotrack.gui.LoginFrame;
import com.hemotrack.gui.Theme;
import com.hemotrack.model.HemoTrackException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Application entry point for HemoTrack.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.applyGlobalUiDefaults();
            BloodBankSystem system = new BloodBankSystem();
            try {
                system.initialize();
                LoginFrame loginFrame = new LoginFrame(system);
                loginFrame.setVisible(true);
            } catch (HemoTrackException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start HemoTrack:\n" + e.getMessage(),
                        "HemoTrack Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
