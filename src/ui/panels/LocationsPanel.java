package ui.panels;

import utils.UITheme;
import dao.*;
import models.*;
import ui.AdminFrame;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class LocationsPanel extends JPanel implements AdminFrame.Refreshable {
    private LocationDAO locDAO = new LocationDAO();
    private ClientDAO clientDAO = new ClientDAO();
    private VoitureDAO voitureDAO = new VoitureDAO();
    private JTable table;
    private DefaultTableModel model;

    public LocationsPanel(AdminFrame parent) {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = UITheme.createLabel("Gestion des Locations", new Font("Segoe UI", Font.BOLD, 22), UITheme.TEXT_PRIMARY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton addBtn = UITheme.createButton("+ Nouvelle Location", UITheme.ACCENT);
        addBtn.addActionListener(e -> showAddDialog());
        actions.add(addBtn);
        header.add(title, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        String[] cols = {"ID", "Client", "Véhicule", "Début", "Fin", "Retour", "Prix (TND)", "Statut"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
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

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnBar.setOpaque(false);
        JButton retourBtn = UITheme.createButton("✓ Retour Véhicule", UITheme.SUCCESS);
        JButton annulBtn = UITheme.createButton("✕ Annuler", UITheme.DANGER);
        retourBtn.addActionListener(e -> retournerSelected());
        annulBtn.addActionListener(e -> annulerSelected());
        btnBar.add(retourBtn); btnBar.add(annulBtn);

        add(header, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(btnBar, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        for (Location l : locDAO.findAll()) {
            model.addRow(new Object[]{l.getId(), l.getClientNom(), l.getVoitureInfo(), l.getDateDebut(), l.getDateFin(),
                l.getDateRetour() != null ? l.getDateRetour() : "-", String.format("%.2f", l.getPrixTotal()), l.getStatut()});
        }
    }

    private void showAddDialog() {
        JDialog dlg = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Nouvelle Location", true);
        dlg.setSize(500, 400);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.weightx = 1.0;

        // Client combo
        List<Client> clients = clientDAO.findAll();
        String[] clientNames = clients.stream().map(c -> c.getId() + " - " + c.getNomComplet()).toArray(String[]::new);
        JComboBox<String> clientBox = UITheme.createComboBox(clientNames);

        // Voiture combo (disponibles)
        List<Voiture> voitures = voitureDAO.findDisponibles();
        String[] voitureNames = voitures.stream().map(v -> v.getId() + " - " + v.toString() + " (" + v.getPrixParJour() + " TND/j)").toArray(String[]::new);
        JComboBox<String> voitureBox = UITheme.createComboBox(voitureNames);

        JTextField debutF = UITheme.createTextField(12); debutF.setText(LocalDate.now().toString());
        JTextField finF = UITheme.createTextField(12); finF.setText(LocalDate.now().plusDays(3).toString());
        JLabel prixLabel = UITheme.createLabel("Calcul automatique", UITheme.FONT_BOLD, UITheme.ACCENT);

        // Auto-calculate price
        Runnable calcPrix = () -> {
            try {
                if (voitures.isEmpty()) return;
                int vIdx = voitureBox.getSelectedIndex();
                double prix = voitures.get(vIdx >= 0 ? vIdx : 0).getPrixParJour();
                LocalDate d1 = LocalDate.parse(debutF.getText());
                LocalDate d2 = LocalDate.parse(finF.getText());
                long jours = ChronoUnit.DAYS.between(d1, d2);
                if (jours > 0) prixLabel.setText(String.format("%.2f TND (%d jours)", prix * jours, jours));
            } catch (Exception ignored) {}
        };

        voitureBox.addActionListener(e -> calcPrix.run());
        finF.addActionListener(e -> calcPrix.run());

        Object[][] rows = {{"Client*", clientBox}, {"Véhicule*", voitureBox}, {"Date Début (YYYY-MM-DD)*", debutF}, {"Date Fin (YYYY-MM-DD)*", finF}, {"Prix Total", prixLabel}};
        for (int i = 0; i < rows.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.4;
            p.add(UITheme.createLabel((String) rows[i][0], UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
            gbc.gridx = 1; gbc.weightx = 0.6;
            p.add((Component) rows[i][1], gbc);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btns.setBackground(UITheme.BG_CARD);
        JButton cancel = UITheme.createButton("Annuler", UITheme.BG_INPUT);
        cancel.setForeground(UITheme.TEXT_SECONDARY);
        JButton save = UITheme.createButton("Créer la Location", UITheme.ACCENT);
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            try {
                if (clients.isEmpty() || voitures.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Aucun client ou véhicule disponible."); return; }
                int clientId = clients.get(clientBox.getSelectedIndex()).getId();
                int vIdx = voitureBox.getSelectedIndex();
                Voiture v = voitures.get(vIdx);
                LocalDate d1 = LocalDate.parse(debutF.getText());
                LocalDate d2 = LocalDate.parse(finF.getText());
                if (!d2.isAfter(d1)) { JOptionPane.showMessageDialog(dlg, "La date de fin doit être après la date de début."); return; }
                long jours = ChronoUnit.DAYS.between(d1, d2);
                Location loc = new Location();
                loc.setClientId(clientId); loc.setVoitureId(v.getId());
                loc.setDateDebut(d1.toString()); loc.setDateFin(d2.toString());
                loc.setPrixTotal(v.getPrixParJour() * jours);
                if (locDAO.insert(loc)) {
                    voitureDAO.setDisponible(v.getId(), false);
                    dlg.dispose(); refresh();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Vérifiez les dates (format YYYY-MM-DD).", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(cancel); btns.add(save);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BG_CARD);
        main.add(p, BorderLayout.CENTER);
        main.add(btns, BorderLayout.SOUTH);
        dlg.setContentPane(main);
        calcPrix.run();
        dlg.setVisible(true);
    }

    private void retournerSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une location."); return; }
        String statut = (String) model.getValueAt(row, 7);
        if (!"En cours".equals(statut)) { JOptionPane.showMessageDialog(this, "Cette location n'est pas en cours."); return; }
        int id = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Confirmer le retour du véhicule ?", "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            locDAO.retourner(id, LocalDate.now().toString());
            // Restore car availability
            for (Location l : locDAO.findAll()) {
                if (l.getId() == id) voitureDAO.setDisponible(l.getVoitureId(), true);
            }
            refresh();
        }
    }

    private void annulerSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une location."); return; }
        int id = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Annuler cette location ?", "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            locDAO.annuler(id); refresh();
        }
    }
}
