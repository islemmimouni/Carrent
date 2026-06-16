package ui;

import utils.UITheme;
import dao.*;
import models.*;
import ui.dialogs.RegisterDialog;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passField;
    private JComboBox<String> roleBox;

    public LoginFrame() {
        UITheme.applyTheme();
        setTitle("CarRental Pro - Connexion");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel main = new JPanel(new GridLayout(1, 2));
        main.add(createLeftPanel());
        main.add(createRightPanel());
        setContentPane(main);
    }

    private JPanel createLeftPanel() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(10, 12, 22), getWidth(), getHeight(), new Color(30, 25, 15));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Decorative circles
                g2.setColor(new Color(230, 160, 50, 20));
                g2.fillOval(-60, -60, 300, 300);
                g2.setColor(new Color(230, 160, 50, 10));
                g2.fillOval(100, 300, 250, 250);
            }
        };

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(60, 50, 60, 50));

        JLabel icon = new JLabel("🚗") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
                g2.setColor(UITheme.ACCENT);
                g2.drawString("🚗", 0, 64);
            }
        };
        icon.setPreferredSize(new Dimension(80, 80));
        icon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("CarRental Pro");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(UITheme.ACCENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Gestion de Location de Véhicules");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(Box.createVerticalStrut(20));
        content.add(icon);
        content.add(Box.createVerticalStrut(20));
        content.add(title);
        content.add(Box.createVerticalStrut(8));
        content.add(sub);
        content.add(Box.createVerticalStrut(40));

        // Stats cards
        String[][] stats = {{"🚙", "5+", "Véhicules"}, {"👥", "Clients", "Inscrits"}, {"📋", "Locations", "Gérées"}};
        for (String[] s : stats) {
            JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
            card.setOpaque(false);
            card.setMaximumSize(new Dimension(300, 50));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel ico = new JLabel(s[0]);
            ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
            JPanel txt = new JPanel(new GridLayout(2, 1));
            txt.setOpaque(false);
            JLabel val = new JLabel(s[1]);
            val.setFont(UITheme.FONT_BOLD);
            val.setForeground(UITheme.ACCENT);
            JLabel lbl = new JLabel(s[2]);
            lbl.setFont(UITheme.FONT_SMALL);
            lbl.setForeground(UITheme.TEXT_SECONDARY);
            txt.add(val); txt.add(lbl);
            card.add(ico); card.add(txt);
            content.add(card);
        }

        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private JPanel createRightPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG_CARD);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));
        form.setMaximumSize(new Dimension(380, 500));

        JLabel title = new JLabel("Connexion");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Accédez à votre espace");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Role selector
        JPanel rolePanel = createField("Rôle", null);
        roleBox = UITheme.createComboBox(new String[]{"Client", "Administrateur"});
        styleComboForLogin(roleBox);

        emailField = UITheme.createTextField(20);
        emailField.setText("admin@carrental.com");
        JPanel emailPanel = createField("Email / Identifiant", emailField);

        passField = UITheme.createPasswordField(20);
        passField.setText("admin123");
        JPanel passPanel = createField("Mot de passe", passField);

        JButton loginBtn = UITheme.createButton("  Se Connecter  ", UITheme.ACCENT);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(300, 48));
        loginBtn.addActionListener(e -> doLogin());

        JButton registerBtn = new JButton("Créer un compte client");
        registerBtn.setBackground(UITheme.BG_CARD);
        registerBtn.setForeground(UITheme.ACCENT);
        registerBtn.setFont(UITheme.FONT_BODY);
        registerBtn.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        registerBtn.setFocusPainted(false);
        registerBtn.setContentAreaFilled(false);
        registerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> new RegisterDialog(this).setVisible(true));

        form.add(title);
        form.add(Box.createVerticalStrut(6));
        form.add(sub);
        form.add(Box.createVerticalStrut(32));
        form.add(createFieldWithLabel("Rôle", roleBox));
        form.add(Box.createVerticalStrut(14));
        form.add(createFieldWithLabel("Email / Identifiant", emailField));
        form.add(Box.createVerticalStrut(14));
        form.add(createFieldWithLabel("Mot de passe", passField));
        form.add(Box.createVerticalStrut(28));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(16));
        form.add(registerBtn);

        passField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin(); }
        });

        p.add(form);
        return p;
    }

    private JPanel createField(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(300, 70));
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lbl = UITheme.createLabel(label, UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
        p.add(lbl, BorderLayout.NORTH);
        if (field != null) p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel createFieldWithLabel(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lbl = UITheme.createLabel(label, UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(300, 42));
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        p.add(field);
        return p;
    }

    private void styleComboForLogin(JComboBox<String> cb) {
        cb.setBackground(UITheme.BG_INPUT);
        cb.setForeground(UITheme.TEXT_PRIMARY);
        cb.setFont(UITheme.FONT_BODY);
        cb.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        cb.addActionListener(e -> {
            boolean isAdmin = roleBox.getSelectedIndex() == 1;
            emailField.setText(isAdmin ? "admin" : "");
            passField.setText(isAdmin ? "admin123" : "");
        });
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String pass = new String(passField.getPassword());
        boolean isAdmin = roleBox.getSelectedIndex() == 1;

        if (email.isEmpty() || pass.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        if (isAdmin) {
            Admin admin = new AdminDAO().authenticate(email, pass);
            if (admin != null) {
                dispose();
                new AdminFrame(admin).setVisible(true);
            } else {
                showError("Identifiants administrateur incorrects.");
            }
        } else {
            Client client = new ClientDAO().authenticate(email, pass);
            if (client != null) {
                dispose();
                new ClientFrame(client).setVisible(true);
            } else {
                showError("Email ou mot de passe incorrect.");
            }
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
