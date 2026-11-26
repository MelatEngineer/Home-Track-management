package com.hemotrack.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Centralized color palette, typography, icons, and reusable white-theme Swing components.
 */
public final class Theme {
    public static final Color MAIN_BG = new Color(0xFF, 0xFF, 0xFF);
    public static final Color CARD_BG = new Color(0xFF, 0xFF, 0xFF);
    public static final Color SIDEBAR_BG = new Color(0x17, 0x36, 0x5D);
    public static final Color SIDEBAR_HOVER_BG = new Color(0x1E, 0x45, 0x76);
    public static final Color SIDEBAR_ACTIVE_BG = new Color(0x25, 0x63, 0xEB);
    public static final Color PRIMARY_BLUE = new Color(0x25, 0x63, 0xEB);
    public static final Color PRIMARY_BLUE_HOVER = new Color(0x1D, 0x4E, 0xD8);
    public static final Color BLOOD_RED = new Color(0xDC, 0x26, 0x26);
    public static final Color BLOOD_RED_HOVER = new Color(0xB9, 0x1C, 0x1C);
    public static final Color TEXT_PRIMARY = new Color(0x1F, 0x29, 0x37);
    public static final Color TEXT_SECONDARY = new Color(0x6B, 0x72, 0x80);
    public static final Color BORDER_GRAY = new Color(0xE5, 0xE7, 0xEB);
    public static final Color SUCCESS_GREEN = new Color(0x16, 0xA3, 0x4A);
    public static final Color WARNING_AMBER = new Color(0xF5, 0x9E, 0x0B);
    public static final Color ERROR_RED = new Color(0xDC, 0x26, 0x26);
    public static final Color TABLE_SELECTION_BG = new Color(0xEF, 0xF6, 0xFF);

    public static final Font FONT_APP_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_PAGE_TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_CARD_VALUE = new Font("SansSerif", Font.BOLD, 26);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    private Theme() {
    }

    public static void applyGlobalUiDefaults() {
        UIManager.put("Panel.background", MAIN_BG);
        UIManager.put("OptionPane.background", MAIN_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("TextField.background", MAIN_BG);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.background", MAIN_BG);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ScrollPane.background", MAIN_BG);
        UIManager.put("Viewport.background", MAIN_BG);
    }

    public static JPanel createWhiteCard(int padding) {
        JPanel card = new RoundedCardPanel(12, BORDER_GRAY);
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
        return card;
    }

    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JLabel createSecondaryLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    public static JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SECTION);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JTextField createTextField() {
        JTextField field = new JTextField();
        styleTextField(field);
        return field;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(MAIN_BG);
        field.setCaretColor(TEXT_PRIMARY);
        field.setPreferredSize(new Dimension(180, 34));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(MAIN_BG);
        field.setCaretColor(TEXT_PRIMARY);
        field.setPreferredSize(new Dimension(180, 36));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    public static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(MAIN_BG);
        combo.setPreferredSize(new Dimension(180, 34));
        combo.setBorder(BorderFactory.createLineBorder(BORDER_GRAY, 1, true));
        return combo;
    }

    public static JButton createPrimaryButton(String text) {
        return new StyledButton(text, PRIMARY_BLUE, PRIMARY_BLUE_HOVER, Color.WHITE, null);
    }

    public static JButton createDangerButton(String text) {
        return new StyledButton(text, BLOOD_RED, BLOOD_RED_HOVER, Color.WHITE, null);
    }

    public static JButton createSecondaryButton(String text) {
        return new StyledButton(text, Color.WHITE, new Color(0xF9, 0xFA, 0xFB), TEXT_PRIMARY, BORDER_GRAY);
    }

    public static JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(MAIN_BG);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER_GRAY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(TABLE_SELECTION_BG);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setForeground(TEXT_PRIMARY);
        header.setBackground(MAIN_BG);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_GRAY));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBackground(MAIN_BG);
        cellRenderer.setForeground(TEXT_PRIMARY);
        cellRenderer.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, cellRenderer);

        return table;
    }

    public static JScrollPane createStyledScrollPane(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBackground(MAIN_BG);
        scroll.getViewport().setBackground(MAIN_BG);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_GRAY, 1, true));
        return scroll;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "HemoTrack Validation", JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "HemoTrack", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmAction(Component parent, String message) {
        int choice = JOptionPane.showConfirmDialog(
                parent, message, "Confirm Action", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    /**
     * White rounded card panel with subtle gray border.
     */
    public static class RoundedCardPanel extends JPanel {
        private final int radius;
        private final Color borderColor;

        public RoundedCardPanel(int radius, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Rounded button with explicit fill/hover rendering across platforms.
     */
    public static class StyledButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;
        private final Color outlineColor;
        private boolean hovered = false;

        public StyledButton(String text, Color normalBg, Color hoverBg, Color fg, Color outlineColor) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.outlineColor = outlineColor;
            setForeground(fg);
            setFont(FONT_LABEL);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(8, 16, 8, 16));
            setPreferredSize(new Dimension(Math.max(115, getPreferredSize().width + 24), 36));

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

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? hoverBg : normalBg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (outlineColor != null) {
                g2.setColor(outlineColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Vector blood-drop icon drawn cleanly with Java2D.
     */
    public static class BloodDropIcon implements Icon {
        private final int size;
        private final Color color;

        public BloodDropIcon(int size, Color color) {
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            GeneralPath drop = new GeneralPath();
            double cx = x + size / 2.0;
            double topY = y + size * 0.08;
            double bottomY = y + size * 0.92;
            double w = size * 0.34;
            drop.moveTo(cx, topY);
            drop.curveTo(cx + w * 1.1, y + size * 0.48, cx + w, bottomY, cx, bottomY);
            drop.curveTo(cx - w, bottomY, cx - w * 1.1, y + size * 0.48, cx, topY);
            drop.closePath();
            g2.fill(drop);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    /**
     * Minimal healthcare vector icon for dashboard KPI cards and badges.
     */
    public static class MetricIcon implements Icon {
        public enum Type { DONORS, DONATIONS, INVENTORY, HOSPITALS, REQUESTS, EXPIRY }

        private final Type type;
        private final int size;
        private final Color color;

        public MetricIcon(Type type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 24));
            g2.fillRoundRect(x, y, size, size, 10, 10);

            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int pad = size / 4;
            int inner = size - pad * 2;
            switch (type) {
                case DONORS:
                    g2.drawOval(x + size / 2 - 4, y + pad, 8, 8);
                    g2.drawArc(x + pad, y + pad + 9, inner, inner - 6, 0, 180);
                    break;
                case DONATIONS:
                    new BloodDropIcon(inner, color).paintIcon(c, g2, x + pad, y + pad);
                    break;
                case INVENTORY:
                    g2.drawRoundRect(x + pad, y + pad, inner, inner, 4, 4);
                    g2.drawLine(x + pad, y + size / 2, x + pad + inner, y + size / 2);
                    break;
                case HOSPITALS:
                    int midX = x + size / 2;
                    int midY = y + size / 2;
                    g2.drawLine(midX, y + pad + 2, midX, y + size - pad - 2);
                    g2.drawLine(x + pad + 2, midY, x + size - pad - 2, midY);
                    break;
                case REQUESTS:
                    g2.drawRoundRect(x + pad + 1, y + pad, inner - 2, inner, 3, 3);
                    g2.drawLine(x + pad + 4, y + pad + 6, x + size - pad - 4, y + pad + 6);
                    g2.drawLine(x + pad + 4, y + pad + 11, x + size - pad - 4, y + pad + 11);
                    break;
                case EXPIRY:
                    g2.drawOval(x + pad, y + pad, inner, inner);
                    g2.drawLine(x + size / 2, y + pad + 4, x + size / 2, y + size / 2);
                    g2.drawLine(x + size / 2, y + size / 2, x + size / 2 + 4, y + size / 2 + 2);
                    break;
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    public static Border paddedLineBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );
    }
}
