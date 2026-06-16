package ui.panels;

import utils.UITheme;
import dao.*;
import ui.AdminFrame;
import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel implements AdminFrame.Refreshable {
    private LocationDAO locationDAO = new LocationDAO();
    private VoitureDAO voitureDAO = new VoitureDAO();
    private ClientDAO clientDAO = new ClientDAO();
    private JLabel locLabel, voitLabel, clientLabel, revLabel;

    public DashboardPanel(AdminFrame parent) {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        initUI();
    }

    private void initUI() {
        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setOpaque(false);
        JLabel title = UITheme.createLabel("Tableau de Bord", new Font("Segoe UI", Font.BOLD, 26), UITheme.TEXT_PRIMARY);
        JLabel sub = UITheme.createLabel("  Vue d'ensemble", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
        header.add(title); header.add(sub);

        // Stats grid
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        statsPanel.setOpaque(false);

        locLabel = new JLabel();
        voitLabel = new JLabel();
        clientLabel = new JLabel();
        revLabel = new JLabel();

        statsPanel.add(createStatCard("📋", "Locations Actives", locLabel, UITheme.INFO));
        statsPanel.add(createStatCard("🚗", "Véhicules Dispo.", voitLabel, UITheme.SUCCESS));
        statsPanel.add(createStatCard("👥", "Clients", clientLabel, UITheme.ACCENT));
        statsPanel.add(createStatCard("💰", "Revenu Total (TND)", revLabel, new Color(170, 100, 230)));

        // Recent info
        JPanel recentPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        recentPanel.setOpaque(false);
        recentPanel.add(createInfoCard("🚗 Véhicules par Catégorie", buildCategoryList()));
        recentPanel.add(createInfoCard("📈 Statut des Locations", buildStatusList()));

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(statsPanel);
        center.add(Box.createVerticalStrut(24));
        center.add(recentPanel);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        refresh();
    }

    private JPanel createStatCard(String icon, String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(accent);
                g2.fillRoundRect(0, getHeight()-4, getWidth(), 4, 2, 2);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel ico = UITheme.createLabel(icon, new Font("Segoe UI Emoji", Font.PLAIN, 28), accent);
        ico.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(UITheme.TEXT_PRIMARY);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = UITheme.createLabel(label, UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(ico);
        card.add(Box.createVerticalStrut(12));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(lbl);
        return card;
    }

    private JPanel createInfoCard(String title, JPanel content) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        JLabel lbl = UITheme.createLabel(title, UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        card.add(lbl, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCategoryList() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        String[] cats = {"Économique", "Compacte", "SUV", "Premium", "Luxe"};
        Color[] colors = {UITheme.SUCCESS, UITheme.INFO, UITheme.ACCENT, new Color(170,100,230), UITheme.DANGER};
        VoitureDAO vd = new VoitureDAO();
        for (int i = 0; i < cats.length; i++) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
            JLabel catLabel = UITheme.createLabel("● " + cats[i], UITheme.FONT_BODY, colors[i]);
            final String cat = cats[i];
            long count = vd.findAll().stream().filter(v -> v.getCategorie().equals(cat)).count();
            JLabel countLabel = UITheme.createLabel(count + " véhicule(s)", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
            row.add(catLabel, BorderLayout.WEST);
            row.add(countLabel, BorderLayout.EAST);
            p.add(row);
        }
        return p;
    }

    private JPanel buildStatusList() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        String[] statuts = {"En cours", "Terminé", "Annulé"};
        Color[] colors = {UITheme.INFO, UITheme.SUCCESS, UITheme.DANGER};
        LocationDAO ld = new LocationDAO();
        for (int i = 0; i < statuts.length; i++) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
            String s = statuts[i];
            JLabel sl = UITheme.createLabel("● " + s, UITheme.FONT_BODY, colors[i]);
            long cnt = ld.findAll().stream().filter(l -> l.getStatut().equals(s)).count();
            JLabel cl = UITheme.createLabel(cnt + " location(s)", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
            row.add(sl, BorderLayout.WEST);
            row.add(cl, BorderLayout.EAST);
            p.add(row);
        }
        return p;
    }

    @Override
    public void refresh() {
        locLabel.setText(String.valueOf(locationDAO.countEnCours()));
        voitLabel.setText(String.valueOf(voitureDAO.countDisponibles()));
        clientLabel.setText(String.valueOf(clientDAO.count()));
        revLabel.setText(String.format("%.0f", locationDAO.revenuTotal()));
    }
}
