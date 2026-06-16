package ui.dialogs;

import utils.UITheme;
import dao.ClientDAO;
import models.Client;
import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {
    private JTextField nomF, prenomF, emailF, telF, cinF, permisF;
    private JPasswordField passF, pass2F;

    public RegisterDialog(JFrame parent) {
        super(parent, "Créer un compte", true);
        setSize(500, 600);
        setLocationRelativeTo(parent);
        setBackground(UITheme.BG_CARD);
        initUI();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BG_CARD);
        main.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Title
        JLabel title = UITheme.createLabel("Nouveau Compte", UITheme.FONT_HEADING, UITheme.ACCENT);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.weightx = 1.0;

        nomF = UITheme.createTextField(15);
        prenomF = UITheme.createTextField(15);
        emailF = UITheme.createTextField(20);
        telF = UITheme.createTextField(15);
        cinF = UITheme.createTextField(15);
        permisF = UITheme.createTextField(15);
        passF = UITheme.createPasswordField(15);
        pass2F = UITheme.createPasswordField(15);

        String[][] fields = {{"Nom", "0"}, {"Prénom", "1"}, {"Email*", "2"}, {"Téléphone", "3"}, {"CIN*", "4"}, {"N° Permis", "5"}, {"Mot de passe*", "6"}, {"Confirmer MDP*", "7"}};
        JComponent[] comps = {nomF, prenomF, emailF, telF, cinF, permisF, passF, pass2F};

        for (int i = 0; i < fields.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.gridwidth = 1; gbc.weightx = 0.3;
            form.add(UITheme.createLabel(fields[i][0], UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            form.add(comps[i], gbc);
        }

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        btnPanel.setBackground(UITheme.BG_CARD);
        JButton cancel = UITheme.createButton("Annuler", UITheme.BG_INPUT);
        cancel.setForeground(UITheme.TEXT_SECONDARY);
        JButton save = UITheme.createButton("Créer le compte", UITheme.ACCENT);
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> doRegister());
        btnPanel.add(cancel);
        btnPanel.add(save);

        main.add(title, BorderLayout.NORTH);
        main.add(Box.createVerticalStrut(20), BorderLayout.CENTER);
        JScrollPane sp = new JScrollPane(form);
        UITheme.styleScrollPane(sp);
        sp.setBorder(null);
        main.add(sp, BorderLayout.CENTER);
        main.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(main);
    }

    private void doRegister() {
        String nom = nomF.getText().trim();
        String prenom = prenomF.getText().trim();
        String email = emailF.getText().trim();
        String tel = telF.getText().trim();
        String cin = cinF.getText().trim();
        String permis = permisF.getText().trim();
        String pass = new String(passF.getPassword());
        String pass2 = new String(pass2F.getPassword());

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || cin.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Remplissez tous les champs obligatoires (*).", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!pass.equals(pass2)) {
            JOptionPane.showMessageDialog(this, "Les mots de passe ne correspondent pas.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Client c = new Client();
        c.setNom(nom); c.setPrenom(prenom); c.setEmail(email);
        c.setTelephone(tel); c.setCin(cin); c.setPermis(permis); c.setMotDePasse(pass);

        if (new ClientDAO().insert(c)) {
            JOptionPane.showMessageDialog(this, "Compte créé ! Vous pouvez vous connecter.", "Succès", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Erreur : email ou CIN déjà utilisé.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
