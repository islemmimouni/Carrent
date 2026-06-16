package ui;

import utils.UITheme;
import dao.*;
import models.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ClientFrame extends JFrame {
    private Client client;
    private VoitureDAO voitureDAO = new VoitureDAO();
    private LocationDAO locationDAO = new LocationDAO();
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public ClientFrame(Client client) {
        this.client = client;
        setTitle("CarRental Pro - Espace Client");
        setSize(1100, 680);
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
        contentPanel.add(createVoituresPanel(), "voitures");
        contentPanel.add(createMesLocationsPanel(), "mes_locations");
        contentPanel.add(createProfilPanel(), "profil");

        root.add(createSidebar(), BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(10, 12, 20));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        side.setPreferredSize(new Dimension(210, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JPanel logo = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logo.setOpaque(false);
        logo.setBorder(BorderFactory.createEmptyBorder(24, 0, 4, 0));
        JLabel logoLbl = new JLabel("🚗 CarRental");
        logoLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logoLbl.setForeground(UITheme.ACCENT);
        logo.add(logoLbl);

        JPanel userBadge = new JPanel(new FlowLayout(FlowLayout.CENTER));
        userBadge.setOpaque(false);
        JLabel userLbl = new JLabel("👤 " + client.getNomComplet());
        userLbl.setFont(UITheme.FONT_SMALL);
        userLbl.setForeground(UITheme.TEXT_SECONDARY);
        userBadge.add(userLbl);

        side.add(logo);
        side.add(userBadge);
        side.add(Box.createVerticalStrut(20));

        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.BORDER);
        sep.setMaximumSize(new Dimension(210, 1));
        side.add(sep);
        side.add(Box.createVerticalStrut(10));

        String[][] navItems = {
                {"🚗", "Véhicules Dispo.", "voitures"},
                {"📋", "Mes Locations", "mes_locations"},
                {"👤", "Mon Profil", "profil"}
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
        logout.setMaximumSize(new Dimension(210, 50));
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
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
        btn.setMaximumSize(new Dimension(210, 50));
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.addItemListener(e -> {
            if (btn.isSelected()) {
                btn.setBackground(new Color(230, 160, 50, 25));
                btn.setForeground(UITheme.ACCENT);
                cardLayout.show(contentPanel, card);
                if (card.equals("mes_locations")) refreshMesLocations();
            } else {
                btn.setBackground(new Color(10, 12, 20));
                btn.setForeground(UITheme.TEXT_SECONDARY);
            }
        });
        if (card.equals("voitures")) btn.setSelected(true);
        return btn;
    }

    // ===== VOITURES DISPONIBLES =====
    private JPanel voituresContentPanel;

    private JPanel createVoituresPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = UITheme.createLabel("Véhicules Disponibles", new Font("Segoe UI", Font.BOLD, 22), UITheme.TEXT_PRIMARY);

        JPanel filterP = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterP.setOpaque(false);
        String[] cats = {"Toutes", "Économique", "Compacte", "SUV", "Premium", "Luxe"};
        JComboBox<String> catFilter = UITheme.createComboBox(cats);
        JButton filterBtn = UITheme.createButton("Filtrer", UITheme.BG_INPUT);
        filterBtn.setForeground(UITheme.TEXT_SECONDARY);
        filterP.add(UITheme.createLabel("Catégorie:", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY));
        filterP.add(catFilter);
        filterP.add(filterBtn);
        header.add(title, BorderLayout.WEST);
        header.add(filterP, BorderLayout.EAST);

        voituresContentPanel = new JPanel(new GridBagLayout());
        voituresContentPanel.setBackground(UITheme.BG_DARK);
        loadVoitureCards(voituresContentPanel, null);

        filterBtn.addActionListener(e -> {
            String cat = (String) catFilter.getSelectedItem();
            loadVoitureCards(voituresContentPanel, "Toutes".equals(cat) ? null : cat);
        });

        JScrollPane sp = new JScrollPane(voituresContentPanel);
        UITheme.styleScrollPane(sp);
        sp.getVerticalScrollBar().setUnitIncrement(20);

        p.add(header, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private void loadVoitureCards(JPanel panel, String catFilter) {
        panel.removeAll();
        List<Voiture> voitures = voitureDAO.findDisponibles();
        if (catFilter != null) {
            String f = catFilter;
            voitures.removeIf(v -> !v.getCategorie().equals(f));
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.NORTHWEST;

        int col = 0, row = 0;
        for (Voiture v : voitures) {
            gbc.gridx = col;
            gbc.gridy = row;
            panel.add(createVoitureCard(v), gbc);
            col++;
            if (col == 3) { col = 0; row++; }
        }

        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 1;
        gbc.weighty = 1;
        panel.add(Box.createGlue(), gbc);

        panel.revalidate();
        panel.repaint();
    }

    private JPanel createVoitureCard(Voiture v) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setPreferredSize(new Dimension(280, 200));

        String emoji = getCatEmoji(v.getCategorie());
        JLabel ico = new JLabel(emoji);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        ico.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel name = UITheme.createLabel(v.getNomComplet(), UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel tags = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tags.setOpaque(false);
        tags.setAlignmentX(Component.LEFT_ALIGNMENT);
        tags.add(createTag(v.getCategorie(), UITheme.INFO));
        tags.add(createTag(v.getCarburant(), new Color(100, 180, 100)));

        JLabel immat = UITheme.createLabel(
                v.getImmatriculation() + " · " + v.getKilometrage() + " km",
                UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
        immat.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel priceRow = new JPanel(new BorderLayout());
        priceRow.setOpaque(false);
        priceRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceRow.setMaximumSize(new Dimension(240, 40));
        JLabel price = UITheme.createLabel(
                String.format("%.0f TND/jour", v.getPrixParJour()),
                new Font("Segoe UI", Font.BOLD, 16), UITheme.ACCENT);
        JButton rentBtn = UITheme.createButton("Louer", UITheme.ACCENT);
        rentBtn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        rentBtn.addActionListener(e -> showRentDialog(v));
        priceRow.add(price, BorderLayout.WEST);
        priceRow.add(rentBtn, BorderLayout.EAST);

        card.add(ico);
        card.add(Box.createVerticalStrut(8));
        card.add(name);
        card.add(Box.createVerticalStrut(6));
        card.add(tags);
        card.add(Box.createVerticalStrut(4));
        card.add(immat);
        card.add(Box.createVerticalGlue());
        card.add(priceRow);
        return card;
    }

    private JLabel createTag(String text, Color color) {
        JLabel l = new JLabel(" " + text + " ");
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(color);
        l.setBorder(BorderFactory.createLineBorder(color, 1));
        return l;
    }

    private String getCatEmoji(String cat) {
        switch (cat) {
            case "SUV": return "🚙";
            case "Luxe": return "🏎";
            case "Premium": return "🚘";
            default: return "🚗";
        }
    }

    private void showRentDialog(Voiture v) {
        JDialog dlg = new JDialog(this, "Louer : " + v.getNomComplet(), true);
        dlg.setSize(420, 320);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(30, 35, 20, 35));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.weightx = 1.0;

        JTextField debutF = UITheme.createTextField(12);
        debutF.setText(LocalDate.now().toString());
        JTextField finF = UITheme.createTextField(12);
        finF.setText(LocalDate.now().plusDays(3).toString());
        JLabel prixLabel = UITheme.createLabel("", UITheme.FONT_BOLD, UITheme.ACCENT);

        Runnable calc = () -> {
            try {
                LocalDate d1 = LocalDate.parse(debutF.getText());
                LocalDate d2 = LocalDate.parse(finF.getText());
                long j = ChronoUnit.DAYS.between(d1, d2);
                prixLabel.setText(j > 0
                        ? String.format("%.2f TND (%d jours × %.0f TND)", v.getPrixParJour() * j, j, v.getPrixParJour())
                        : "Dates invalides");
            } catch (Exception ignored) {
                prixLabel.setText("Format: YYYY-MM-DD");
            }
        };
        finF.addActionListener(e -> calc.run());
        calc.run();

        Object[][] rows = {{"Date Début", debutF}, {"Date Fin", finF}, {"Prix Total", prixLabel}};
        for (int i = 0; i < rows.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.4;
            p.add(UITheme.createLabel((String) rows[i][0], UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
            gbc.gridx = 1; gbc.weightx = 0.6;
            p.add((Component) rows[i][1], gbc);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 16));
        btns.setBackground(UITheme.BG_CARD);
        JButton cancel = UITheme.createButton("Annuler", UITheme.BG_INPUT);
        cancel.setForeground(UITheme.TEXT_SECONDARY);
        JButton confirm = UITheme.createButton("Confirmer la Location", UITheme.ACCENT);
        cancel.addActionListener(e -> dlg.dispose());
        confirm.addActionListener(e -> {
            try {
                calc.run();
                LocalDate d1 = LocalDate.parse(debutF.getText());
                LocalDate d2 = LocalDate.parse(finF.getText());
                if (!d2.isAfter(d1)) {
                    JOptionPane.showMessageDialog(dlg, "La date de fin doit être après la date de début.");
                    return;
                }
                long j = ChronoUnit.DAYS.between(d1, d2);
                Location loc = new Location();
                loc.setClientId(client.getId());
                loc.setVoitureId(v.getId());
                loc.setDateDebut(d1.toString());
                loc.setDateFin(d2.toString());
                loc.setPrixTotal(v.getPrixParJour() * j);
                if (locationDAO.insert(loc)) {
                    voitureDAO.setDisponible(v.getId(), false);
                    dlg.dispose();
                    loadVoitureCards(voituresContentPanel, null);
                    JOptionPane.showMessageDialog(this, "Location confirmée ! Bon voyage 🚗", "Succès", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Vérifiez les dates (format YYYY-MM-DD).", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(cancel);
        btns.add(confirm);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BG_CARD);
        main.add(p, BorderLayout.CENTER);
        main.add(btns, BorderLayout.SOUTH);
        dlg.setContentPane(main);
        dlg.setVisible(true);
    }

    // ===== MES LOCATIONS =====
    private DefaultTableModel locModel;

    private JPanel createMesLocationsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = UITheme.createLabel("Mes Locations", new Font("Segoe UI", Font.BOLD, 22), UITheme.TEXT_PRIMARY);

        String[] cols = {"ID", "Véhicule", "Début", "Fin", "Retour", "Prix (TND)", "Statut"};
        locModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(locModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                String s = String.valueOf(v);
                l.setForeground(s.equals("En cours") ? UITheme.INFO : s.equals("Terminé") ? UITheme.SUCCESS : UITheme.DANGER);
                l.setFont(UITheme.FONT_BOLD);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                return l;
            }
        });
        JScrollPane sp = UITheme.styleScrollPane(new JScrollPane(table));

        p.add(title, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        refreshMesLocations();
        return p;
    }

    private void refreshMesLocations() {
        if (locModel == null) return;
        locModel.setRowCount(0);
        for (Location l : locationDAO.findByClient(client.getId())) {
            locModel.addRow(new Object[]{
                    l.getId(), l.getVoitureInfo(), l.getDateDebut(), l.getDateFin(),
                    l.getDateRetour() != null ? l.getDateRetour() : "-",
                    String.format("%.2f", l.getPrixTotal()), l.getStatut()
            });
        }
    }

    // ===== PROFIL =====
    private JPanel createProfilPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);

        JLabel title = UITheme.createLabel("Mon Profil", new Font("Segoe UI", Font.BOLD, 22), UITheme.ACCENT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(title, gbc);
        gbc.gridwidth = 1;

        String[][] infos = {
                {"Nom Complet", client.getNomComplet()},
                {"Email", client.getEmail()},
                {"Téléphone", client.getTelephone()},
                {"CIN", client.getCin()},
                {"N° Permis", client.getPermis()},
                {"Membre depuis", client.getDateInscription()}
        };

        for (int i = 0; i < infos.length; i++) {
            gbc.gridx = 0; gbc.gridy = i + 1; gbc.weightx = 0.3;
            card.add(UITheme.createLabel(infos[i][0], UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            card.add(UITheme.createLabel(
                    infos[i][1] != null ? infos[i][1] : "-",
                    UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY), gbc);
        }

        p.add(card);
        return p;
    }
}