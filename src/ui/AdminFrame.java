package ui;

import utils.UITheme;
import dao.*;
import models.*;
import ui.panels.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminFrame extends JFrame {
    private Admin admin;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public AdminFrame(Admin admin) {
        this.admin = admin;
        setTitle("CarRental Pro - Administration");
        setSize(1200, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);

        // cardLayout initialisé AVANT createSidebar()
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UITheme.BG_DARK);

        contentPanel.add(new DashboardPanel(this), "dashboard");
        contentPanel.add(new VoituresPanel(this), "voitures");
        contentPanel.add(new ClientsPanel(this), "clients");
        contentPanel.add(new LocationsPanel(this), "locations");

        root.add(createSidebar(), BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(10, 12, 20));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(230, 160, 50, 15));
                g2.fillRect(getWidth() - 2, 0, 2, getHeight());
            }
        };
        side.setPreferredSize(new Dimension(220, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(24, 0, 8, 0));
        JLabel logo = new JLabel("🚗 CarRental");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(UITheme.ACCENT);
        logoPanel.add(logo);

        JPanel adminBadge = new JPanel(new FlowLayout(FlowLayout.CENTER));
        adminBadge.setOpaque(false);
        JLabel adminLbl = new JLabel("Admin: " + admin.getNom());
        adminLbl.setFont(UITheme.FONT_SMALL);
        adminLbl.setForeground(UITheme.TEXT_SECONDARY);
        adminBadge.add(adminLbl);

        side.add(logoPanel);
        side.add(adminBadge);
        side.add(Box.createVerticalStrut(20));

        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.BORDER);
        sep.setMaximumSize(new Dimension(220, 1));
        side.add(sep);
        side.add(Box.createVerticalStrut(10));

        String[][] navItems = {
                {"🏠", "Tableau de Bord", "dashboard"},
                {"🚗", "Véhicules", "voitures"},
                {"👥", "Clients", "clients"},
                {"📋", "Locations", "locations"}
        };

        ButtonGroup group = new ButtonGroup();
        for (String[] item : navItems) {
            JToggleButton btn = createNavButton(item[0], item[1], item[2]);
            group.add(btn);
            side.add(btn);
            side.add(Box.createVerticalStrut(4));
        }

        side.add(Box.createVerticalGlue());

        JButton logout = new JButton("⏻  Déconnexion");
        logout.setBackground(new Color(10, 12, 20));
        logout.setForeground(UITheme.DANGER);
        logout.setFont(UITheme.FONT_BODY);
        logout.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        logout.setFocusPainted(false);
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.setContentAreaFilled(false);
        logout.setOpaque(true);
        logout.setMaximumSize(new Dimension(220, 50));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        side.add(logout);
        side.add(Box.createVerticalStrut(16));

        return side;
    }

    private JToggleButton createNavButton(String icon, String label, String card) {
        JToggleButton btn = new JToggleButton(icon + "  " + label);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(UITheme.TEXT_SECONDARY);
        btn.setBackground(new Color(10, 12, 20));
        btn.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(220, 50));
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);

        btn.addItemListener(e -> {
            if (btn.isSelected()) {
                btn.setBackground(new Color(230, 160, 50, 25));
                btn.setForeground(UITheme.ACCENT);
                cardLayout.show(contentPanel, card);
                refreshPanel(card);
            } else {
                btn.setBackground(new Color(10, 12, 20));
                btn.setForeground(UITheme.TEXT_SECONDARY);
            }
        });

        if (card.equals("dashboard")) btn.setSelected(true);
        return btn;
    }

    private void refreshPanel(String card) {
        for (Component c : contentPanel.getComponents()) {
            if (c.isVisible() && c instanceof Refreshable) {
                ((Refreshable) c).refresh();
            }
        }
    }

    public interface Refreshable {
        void refresh();
    }
}