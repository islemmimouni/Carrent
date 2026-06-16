package ui.panels;

import utils.UITheme;
import dao.VoitureDAO;
import models.Voiture;
import ui.AdminFrame;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class VoituresPanel extends JPanel implements AdminFrame.Refreshable {
    private VoitureDAO dao = new VoitureDAO();
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public VoituresPanel(AdminFrame parent) {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        initUI();
    }

    private void initUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = UITheme.createLabel("Gestion des Véhicules", new Font("Segoe UI", Font.BOLD, 22), UITheme.TEXT_PRIMARY);
        
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        searchField = UITheme.createTextField(18);
        searchField.putClientProperty("hint", "Rechercher...");
        JButton searchBtn = UITheme.createButton("🔍 Rechercher", UITheme.BG_INPUT);
        searchBtn.setForeground(UITheme.TEXT_SECONDARY);
        JButton addBtn = UITheme.createButton("+ Ajouter", UITheme.ACCENT);
        searchBtn.addActionListener(e -> filterTable(searchField.getText()));
        addBtn.addActionListener(e -> showVoitureDialog(null));
        actions.add(searchField); actions.add(searchBtn); actions.add(addBtn);
        header.add(title, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        // Table
        String[] cols = {"ID", "Marque", "Modèle", "Immat.", "Année", "Catégorie", "Prix/Jour (TND)", "Carburant", "Km", "Statut"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);

        // Status column custom renderer
        table.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                boolean dispo = "Disponible".equals(v);
                l.setForeground(dispo ? UITheme.SUCCESS : UITheme.DANGER);
                l.setFont(UITheme.FONT_BOLD);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                return l;
            }
        });

        JScrollPane sp = UITheme.styleScrollPane(new JScrollPane(table));

        // Button bar
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnBar.setOpaque(false);
        JButton editBtn = UITheme.createButton("✏ Modifier", UITheme.INFO);
        JButton deleteBtn = UITheme.createButton("🗑 Supprimer", UITheme.DANGER);
        JButton toggleBtn = UITheme.createButton("↕ Changer Dispo.", new Color(100, 70, 180));
        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());
        toggleBtn.addActionListener(e -> toggleDisponible());
        btnBar.add(editBtn); btnBar.add(deleteBtn); btnBar.add(toggleBtn);

        add(header, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(btnBar, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        for (Voiture v : dao.findAll()) {
            model.addRow(new Object[]{
                v.getId(), v.getMarque(), v.getModele(), v.getImmatriculation(),
                v.getAnnee(), v.getCategorie(), String.format("%.2f", v.getPrixParJour()),
                v.getCarburant(), v.getKilometrage(),
                v.isDisponible() ? "Disponible" : "Indisponible"
            });
        }
    }

    private void filterTable(String q) {
        model.setRowCount(0);
        q = q.toLowerCase();
        for (Voiture v : dao.findAll()) {
            if (v.getMarque().toLowerCase().contains(q) || v.getModele().toLowerCase().contains(q) ||
                v.getImmatriculation().toLowerCase().contains(q) || v.getCategorie().toLowerCase().contains(q)) {
                model.addRow(new Object[]{
                    v.getId(), v.getMarque(), v.getModele(), v.getImmatriculation(),
                    v.getAnnee(), v.getCategorie(), String.format("%.2f", v.getPrixParJour()),
                    v.getCarburant(), v.getKilometrage(),
                    v.isDisponible() ? "Disponible" : "Indisponible"
                });
            }
        }
    }

    private void showVoitureDialog(Voiture v) {
        JDialog dlg = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), v == null ? "Ajouter Véhicule" : "Modifier Véhicule", true);
        dlg.setSize(480, 520);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 5, 7, 5);
        gbc.weightx = 1.0;

        JTextField marqueF = UITheme.createTextField(15);
        JTextField modeleF = UITheme.createTextField(15);
        JTextField immatF = UITheme.createTextField(15);
        JTextField anneeF = UITheme.createTextField(6);
        JTextField couleurF = UITheme.createTextField(12);
        JComboBox<String> catBox = UITheme.createComboBox(new String[]{"Économique","Compacte","SUV","Premium","Luxe","Utilitaire"});
        JTextField prixF = UITheme.createTextField(10);
        JTextField kmF = UITheme.createTextField(10);
        JComboBox<String> carbBox = UITheme.createComboBox(new String[]{"Essence","Diesel","Hybride","Électrique"});
        JCheckBox dispoBox = new JCheckBox("Disponible", true);
        dispoBox.setBackground(UITheme.BG_CARD);
        dispoBox.setForeground(UITheme.TEXT_PRIMARY);

        if (v != null) {
            marqueF.setText(v.getMarque()); modeleF.setText(v.getModele());
            immatF.setText(v.getImmatriculation()); anneeF.setText(String.valueOf(v.getAnnee()));
            couleurF.setText(v.getCouleur()); catBox.setSelectedItem(v.getCategorie());
            prixF.setText(String.valueOf(v.getPrixParJour())); kmF.setText(String.valueOf(v.getKilometrage()));
            carbBox.setSelectedItem(v.getCarburant()); dispoBox.setSelected(v.isDisponible());
        }

        Object[][] rows = {{"Marque*", marqueF}, {"Modèle*", modeleF}, {"Immatriculation*", immatF},
            {"Année", anneeF}, {"Couleur", couleurF}, {"Catégorie", catBox},
            {"Prix/Jour (TND)*", prixF}, {"Kilométrage", kmF}, {"Carburant", carbBox}};

        for (int i = 0; i < rows.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.35;
            p.add(UITheme.createLabel((String) rows[i][0], UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
            gbc.gridx = 1; gbc.weightx = 0.65;
            p.add((Component) rows[i][1], gbc);
        }
        gbc.gridx = 1; gbc.gridy = rows.length;
        p.add(dispoBox, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btns.setBackground(UITheme.BG_CARD);
        JButton cancel = UITheme.createButton("Annuler", UITheme.BG_INPUT);
        cancel.setForeground(UITheme.TEXT_SECONDARY);
        JButton save = UITheme.createButton("Enregistrer", UITheme.ACCENT);
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            try {
                Voiture nv = v != null ? v : new Voiture();
                nv.setMarque(marqueF.getText().trim()); nv.setModele(modeleF.getText().trim());
                nv.setImmatriculation(immatF.getText().trim());
                nv.setAnnee(anneeF.getText().isEmpty() ? 2024 : Integer.parseInt(anneeF.getText().trim()));
                nv.setCouleur(couleurF.getText().trim());
                nv.setCategorie((String) catBox.getSelectedItem());
                nv.setPrixParJour(Double.parseDouble(prixF.getText().trim()));
                nv.setKilometrage(kmF.getText().isEmpty() ? 0 : Integer.parseInt(kmF.getText().trim()));
                nv.setCarburant((String) carbBox.getSelectedItem());
                nv.setDisponible(dispoBox.isSelected());
                boolean ok = v == null ? dao.insert(nv) : dao.update(nv);
                if (ok) { dlg.dispose(); refresh(); }
                else JOptionPane.showMessageDialog(dlg, "Erreur lors de l'enregistrement.", "Erreur", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Vérifiez les champs numériques.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(cancel); btns.add(save);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BG_CARD);
        JScrollPane sp = UITheme.styleScrollPane(new JScrollPane(p));
        sp.setBorder(null);
        main.add(sp, BorderLayout.CENTER);
        main.add(btns, BorderLayout.SOUTH);
        dlg.setContentPane(main);
        dlg.setVisible(true);
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un véhicule."); return; }
        int id = (int) model.getValueAt(row, 0);
        showVoitureDialog(dao.findById(id));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un véhicule."); return; }
        int id = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Supprimer ce véhicule ?", "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dao.delete(id);
            refresh();
        }
    }

    private void toggleDisponible() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un véhicule."); return; }
        int id = (int) model.getValueAt(row, 0);
        Voiture v = dao.findById(id);
        if (v != null) { dao.setDisponible(id, !v.isDisponible()); refresh(); }
    }
}
