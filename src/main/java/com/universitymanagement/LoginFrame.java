package com.universitymanagement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField username = new JTextField("admin", 18);
    private final JPasswordField password = new JPasswordField("admin123", 18);

    public LoginFrame() {
        setTitle("University-Management-System | Secure Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 510);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG);
        JPanel card = new JPanel();
        card.setBackground(Theme.PANEL);
        card.setBorder(new EmptyBorder(34, 42, 34, 42));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("!", SwingConstants.CENTER);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setOpaque(true);
        logo.setBackground(Theme.GOLD);
        logo.setForeground(Theme.BG);
        logo.setFont(Theme.font(30, true));
        logo.setPreferredSize(new Dimension(58, 58));
        logo.setMaximumSize(new Dimension(58, 58));

        JLabel title = new JLabel("University-Management-System");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(Theme.GOLD);
        title.setFont(Theme.font(20, true));
        JLabel subtitle = new JLabel("UNIVERSITY MANAGEMENT");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setForeground(Theme.MUTED);
        subtitle.setFont(Theme.font(10, true));

        styleField(username);
        styleField(password);
        JButton login = new JButton("SIGN IN");
        login.setAlignmentX(Component.CENTER_ALIGNMENT);
        login.setMaximumSize(new Dimension(300, 43));
        login.setBackground(Theme.GOLD);
        login.setForeground(Theme.BG);
        login.setFont(Theme.font(13, true));
        login.setFocusPainted(false);
        login.setBorderPainted(false);
        login.addActionListener(e -> signIn());

        card.add(logo);
        card.add(Box.createVerticalStrut(17));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(30));
        card.add(label("USERNAME"));
        card.add(Box.createVerticalStrut(7));
        card.add(username);
        card.add(Box.createVerticalStrut(18));
        card.add(label("PASSWORD"));
        card.add(Box.createVerticalStrut(7));
        card.add(password);
        card.add(Box.createVerticalStrut(25));
        card.add(login);
        card.add(Box.createVerticalStrut(18));
        JLabel hint = new JLabel("Demo login: admin  /  admin123");
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        hint.setForeground(Theme.MUTED);
        hint.setFont(Theme.font(11, false));
        card.add(hint);

        root.add(card);
        setContentPane(root);
        getRootPane().setDefaultButton(login);
    }

    private JLabel label(String value) {
        JLabel l = new JLabel(value);
        l.setForeground(Theme.MUTED);
        l.setFont(Theme.font(10, true));
        return l;
    }

    private void styleField(JTextField field) {
        field.setMaximumSize(new Dimension(300, 40));
        field.setBackground(Theme.PANEL_2);
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.GOLD);
        field.setFont(Theme.font(13, false));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(65, 65, 70)),
            new EmptyBorder(8, 10, 8, 10)));
    }

    private void signIn() {
        if (Database.authenticate(username.getText(), new String(password.getPassword()))) {
            dispose();
            new DashboardFrame(username.getText().trim()).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
