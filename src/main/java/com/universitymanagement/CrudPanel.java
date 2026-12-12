package com.universitymanagement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;

public class CrudPanel extends JPanel {
    public record Module(String title, String table, String[] columns, String[] labels, String[] fields) {}

    private final Module module;
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField search = new JTextField(20);

    public CrudPanel(Module module) {
        this.module = module;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 26, 24, 26));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);
        JLabel heading = new JLabel(module.title());
        heading.setForeground(Theme.TEXT);
        heading.setFont(Theme.font(24, true));
        JLabel desc = new JLabel("Manage and maintain " + module.title().toLowerCase() + " records.");
        desc.setForeground(Theme.MUTED);
        desc.setFont(Theme.font(12, false));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(heading);
        titles.add(Box.createVerticalStrut(5));
        titles.add(desc);
        top.add(titles, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        styleSearch(search);
        JButton find = button("Search", false);
        JButton reset = button("Clear", false);
        JButton add = button("+ Add New", true);
        actions.add(search); actions.add(find); actions.add(reset); actions.add(add);
        top.add(actions, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(module.columns(), 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(34);
        table.setBackground(Theme.PANEL);
        table.setForeground(Theme.TEXT);
        table.setSelectionBackground(new Color(91, 75, 42));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(54, 54, 59));
        table.setFont(Theme.font(12, false));
        table.getTableHeader().setBackground(Theme.PANEL_2);
        table.getTableHeader().setForeground(Theme.GOLD);
        table.getTableHeader().setFont(Theme.font(11, true));
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.PANEL);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(55, 55, 60)));
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottom.setOpaque(false);
        JButton edit = button("Edit Selected", false);
        JButton delete = button("Delete Selected", false);
        bottom.add(edit); bottom.add(delete);
        add(bottom, BorderLayout.SOUTH);

        find.addActionListener(e -> load(search.getText().trim()));
        search.addActionListener(e -> load(search.getText().trim()));
        reset.addActionListener(e -> { search.setText(""); load(""); });
        add.addActionListener(e -> showEditor(null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        load("");
    }

    private JButton button(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setFont(Theme.font(11, true));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBackground(primary ? Theme.GOLD : Theme.PANEL_2);
        b.setForeground(primary ? Theme.BG : Theme.TEXT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleSearch(JTextField f) {
        f.setBackground(Theme.PANEL_2); f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.GOLD); f.setFont(Theme.font(12, false));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(65,65,70)), new EmptyBorder(7,8,7,8)));
    }

    private void load(String term) {
        model.setRowCount(0);
        String sql = "SELECT id," + String.join(",", module.fields()) + " FROM " + module.table();
        if (!term.isBlank()) {
            StringJoiner where = new StringJoiner(" OR ", " WHERE ", "");
            for (String field : module.fields()) where.add(field + " LIKE ?");
            sql += where;
        }
        sql += " ORDER BY id DESC";
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            if (!term.isBlank()) {
                for (int i=0; i<module.fields().length; i++) p.setString(i+1, "%" + term + "%");
            }
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    Object[] row = new Object[module.fields().length + 1];
                    row[0] = r.getInt("id");
                    for (int i=0; i<module.fields().length; i++) row[i+1] = r.getObject(module.fields()[i]);
                    model.addRow(row);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditor(Integer id) {
        JTextField[] inputs = new JTextField[module.fields().length];
        JPanel form = new JPanel(new GridLayout(module.fields().length, 2, 10, 9));
        form.setBackground(Theme.PANEL);
        form.setBorder(new EmptyBorder(12,12,12,12));
        for (int i=0; i<inputs.length; i++) {
            JLabel label = new JLabel(module.labels()[i]);
            label.setForeground(Theme.TEXT);
            inputs[i] = new JTextField();
            inputs[i].setColumns(18);
            inputs[i].setFont(Theme.font(12,false));
            form.add(label); form.add(inputs[i]);
        }
        if (id != null) {
            try (Connection c = Database.connect();
                 PreparedStatement p = c.prepareStatement("SELECT " + String.join(",", module.fields()) +
                         " FROM " + module.table() + " WHERE id=?")) {
                p.setInt(1,id);
                try (ResultSet r=p.executeQuery()) {
                    if (r.next()) for (int i=0;i<inputs.length;i++) inputs[i].setText(
                            Objects.toString(r.getObject(module.fields()[i]), ""));
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage()); return;
            }
        }
        int choice = JOptionPane.showConfirmDialog(this, form, (id == null ? "Add " : "Edit ") + module.title(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;
        try (Connection c = Database.connect()) {
            String sql;
            if (id == null) {
                String marks = String.join(",", Collections.nCopies(inputs.length, "?"));
                sql = "INSERT INTO " + module.table() + "(" + String.join(",",module.fields()) + ") VALUES(" + marks + ")";
            } else {
                StringJoiner sets = new StringJoiner(",");
                for (String f : module.fields()) sets.add(f + "=?");
                sql = "UPDATE " + module.table() + " SET " + sets + " WHERE id=?";
            }
            try (PreparedStatement p = c.prepareStatement(sql)) {
                for (int i=0;i<inputs.length;i++) {
                    String value = inputs[i].getText().trim();
                    if (value.isEmpty()) p.setNull(i+1, Types.NULL);
                    else p.setString(i+1, value);
                }
                if (id != null) p.setInt(inputs.length+1,id);
                p.executeUpdate();
            }
            load(search.getText().trim());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not save record:\n" + ex.getMessage(),
                    "Save error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a record first."); return; }
        showEditor((Integer) model.getValueAt(row,0));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a record first."); return; }
        int id = (Integer) model.getValueAt(row,0);
        if (JOptionPane.showConfirmDialog(this, "Delete selected record?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection c=Database.connect();
             PreparedStatement p=c.prepareStatement("DELETE FROM " + module.table() + " WHERE id=?")) {
            p.setInt(1,id); p.executeUpdate(); load(search.getText().trim());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Delete failed:\n" + ex.getMessage(),
                    "Delete error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
