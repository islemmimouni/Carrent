package ui.panels;

import utils.UITheme;
import dao.ClientDAO;
import models.Client;
import ui.AdminFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ClientsPanel extends JPanel implements AdminFrame.Refreshable {

    private ClientDAO dao = new ClientDAO();
    private JTable table;
    private DefaultTableModel model;

    public ClientsPanel(AdminFrame parent) {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        initUI();
    }

    private void initUI() {

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = UITheme.createLabel(
                "Gestion des Clients",
                new Font("Segoe UI", Font.BOLD, 22),
                UITheme.TEXT_PRIMARY
        );

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JTextField searchF = UITheme.createTextField(18);

        JButton searchBtn = UITheme.createButton("🔍", UITheme.BG_INPUT);
        searchBtn.setForeground(UITheme.TEXT_SECONDARY);

        searchBtn.addActionListener(e -> filterTable(searchF.getText()));

        actions.add(searchF);
        actions.add(searchBtn);

        header.add(title, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        // TABLE
        String[] cols = {"ID", "Nom Complet", "Email", "Téléphone", "CIN", "Permis", "Date Inscription"};

        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        UITheme.styleTable(table);

        table.getColumnModel().getColumn(0).setMaxWidth(50);

        JScrollPane sp = UITheme.styleScrollPane(new JScrollPane(table));

        // BUTTONS
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnBar.setOpaque(false);

        JButton editBtn = UITheme.createButton("✏ Modifier", UITheme.INFO);
        JButton deleteBtn = UITheme.createButton("🗑 Supprimer", UITheme.DANGER);

        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());

        btnBar.add(editBtn);
        btnBar.add(deleteBtn);

        add(header, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(btnBar, BorderLayout.SOUTH);

        refresh();
    }

    // ================= REFRESH =================
    public void refresh() {
        model.setRowCount(0);

        for (Client c : dao.findAll()) {
            model.addRow(new Object[]{
                    c.getId(),
                    c.getNomComplet(),
                    c.getEmail(),
                    c.getTelephone(),
                    c.getCin(),
                    c.getPermis(),
                    c.getDateInscription()
            });
        }
    }

    // ================= SEARCH =================
    private void filterTable(String q) {
        model.setRowCount(0);
        q = q.toLowerCase();

        for (Client c : dao.findAll()) {
            if (c.getNomComplet().toLowerCase().contains(q)
                    || c.getEmail().toLowerCase().contains(q)
                    || c.getCin().toLowerCase().contains(q)) {

                model.addRow(new Object[]{
                        c.getId(),
                        c.getNomComplet(),
                        c.getEmail(),
                        c.getTelephone(),
                        c.getCin(),
                        c.getPermis(),
                        c.getDateInscription()
                });
            }
        }
    }

    // ================= EDIT =================
    private void editSelected() {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un client.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        Client c = dao.findById(id);

        if (c == null) return;

        JDialog dlg = new JDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                "Modifier Client",
                true
        );

        dlg.setSize(440, 420);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 5, 7, 5);
        gbc.weightx = 1.0;

        JTextField nomF = UITheme.createTextField(15);
        nomF.setText(c.getNom());

        JTextField prenomF = UITheme.createTextField(15);
        prenomF.setText(c.getPrenom());

        JTextField emailF = UITheme.createTextField(20);
        emailF.setText(c.getEmail());

        JTextField telF = UITheme.createTextField(15);
        telF.setText(c.getTelephone());

        JTextField cinF = UITheme.createTextField(15);
        cinF.setText(c.getCin());

        JTextField permisF = UITheme.createTextField(15);
        permisF.setText(c.getPermis());

        Object[][] rows = {
                {"Nom", nomF},
                {"Prénom", prenomF},
                {"Email", emailF},
                {"Téléphone", telF},
                {"CIN", cinF},
                {"Permis", permisF}
        };

        for (int i = 0; i < rows.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0.3;

            p.add(UITheme.createLabel(
                    (String) rows[i][0],
                    UITheme.FONT_SMALL,
                    UITheme.TEXT_SECONDARY
            ), gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.7;

            p.add((Component) rows[i][1], gbc);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btns.setBackground(UITheme.BG_CARD);

        JButton cancel = UITheme.createButton("Annuler", UITheme.BG_INPUT);
        cancel.setForeground(UITheme.TEXT_SECONDARY);

        JButton save = UITheme.createButton("Enregistrer", UITheme.ACCENT);

        cancel.addActionListener(e -> dlg.dispose());

        save.addActionListener(e -> {

            // validation simple
            if (emailF.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Email obligatoire !");
                return;
            }

            c.setNom(nomF.getText().trim());
            c.setPrenom(prenomF.getText().trim());
            c.setEmail(emailF.getText().trim());
            c.setTelephone(telF.getText().trim());
            c.setCin(cinF.getText().trim());
            c.setPermis(permisF.getText().trim());

            if (dao.update(c)) {
                dlg.dispose();
                refresh();
            } else {
                JOptionPane.showMessageDialog(dlg, "Erreur lors de la mise à jour !");
            }
        });

        btns.add(cancel);
        btns.add(save);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BG_CARD);
        main.add(p, BorderLayout.CENTER);
        main.add(btns, BorderLayout.SOUTH);

        dlg.setContentPane(main);
        dlg.setVisible(true);
    }

    // ================= DELETE =================
    private void deleteSelected() {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un client.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Supprimer ce client ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            boolean ok = dao.delete(id);

            if (ok) {
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Erreur suppression !");
            }
        }
    }
}