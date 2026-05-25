package gui;

import dao.StudentDAO;
import models.Student;
import utils.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * StudentPanel - Full CRUD and search for students table.
 */
public class StudentPanel extends JPanel {

    private static final Color BG       = new Color(15, 23, 42);
    private static final Color CARD_BG  = new Color(30, 41, 59);
    private static final Color ACCENT   = new Color(99, 102, 241);
    private static final Color TEAL     = new Color(20, 184, 166);
    private static final Color RED      = new Color(239, 68, 68);
    private static final Color TEXT     = new Color(248, 250, 252);
    private static final Color MUTED    = new Color(148, 163, 184);
    private static final Color INPUT_BG = new Color(51, 65, 85);

    private final StudentDAO dao = new StudentDAO();

    private JTextField tfSearch, tfCode, tfFirst, tfLast, tfEmail, tfPhone, tfAddress, tfDate;
    private JComboBox<String> cbGender;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1;

    public StudentPanel() {
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
        refreshTable("");
    }

    private JPanel buildFormPanel() {
        JPanel card = createCard(300);
        JLabel title = new JLabel("Student Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT);
        card.add(title);
        card.add(Box.createVerticalStrut(12));

        tfCode    = addField(card, "Student Code *  (e.g. 2024-0001)");
        tfFirst   = addField(card, "First Name *");
        tfLast    = addField(card, "Last Name *");
        tfEmail   = addField(card, "Email *");
        tfPhone   = addField(card, "Phone");
        tfAddress = addField(card, "Address");

        JLabel gLbl = new JLabel("Gender *");
        gLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gLbl.setForeground(MUTED); gLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(gLbl); card.add(Box.createVerticalStrut(4));
        cbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        styleCombo(cbGender);
        card.add(cbGender); card.add(Box.createVerticalStrut(12));

        tfDate    = addField(card, "Enrollment Date *  (yyyy-MM-dd)");

        JButton btnSave   = createBtn("💾 Save",   ACCENT);
        JButton btnUpdate = createBtn("✏ Update", TEAL);
        JButton btnDelete = createBtn("🗑 Delete", RED);
        JButton btnClear  = createBtn("✕ Clear",  new Color(71, 85, 105));

        btnSave.addActionListener(e -> saveRecord());
        btnUpdate.addActionListener(e -> updateRecord());
        btnDelete.addActionListener(e -> deleteRecord());
        btnClear.addActionListener(e -> clearForm());

        JPanel r1 = new JPanel(new GridLayout(1,2,8,0)); r1.setOpaque(false);
        r1.add(btnSave); r1.add(btnUpdate);
        JPanel r2 = new JPanel(new GridLayout(1,2,8,0)); r2.setOpaque(false);
        r2.add(btnDelete); r2.add(btnClear);
        card.add(r1); card.add(Box.createVerticalStrut(8)); card.add(r2);
        return card;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        tfSearch = styleInput(new JTextField());
        tfSearch.setToolTipText("Search by name, code, email, or gender...");
        JButton btnSearch = createBtn("🔍 Search", ACCENT);
        btnSearch.addActionListener(e -> refreshTable(tfSearch.getText()));
        tfSearch.addActionListener(e -> refreshTable(tfSearch.getText()));
        searchRow.add(tfSearch, BorderLayout.CENTER);
        searchRow.add(btnSearch, BorderLayout.EAST);
        panel.add(searchRow, BorderLayout.NORTH);

        String[] cols = {"ID", "Code", "First Name", "Last Name", "Email", "Phone", "Gender", "Enrolled"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildStyledTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) populateForm();
        });

        JScrollPane scroll = new JScrollPane(table);
        styleScrollPane(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ─── CRUD ────────────────────────────────────────────────────────────────
    private void saveRecord() {
        if (!validateForm()) return;
        try {
            dao.add(new Student(tfCode.getText().trim(), tfFirst.getText().trim(),
                tfLast.getText().trim(), tfEmail.getText().trim(), tfPhone.getText().trim(),
                tfAddress.getText().trim(), (String)cbGender.getSelectedItem(), tfDate.getText().trim()));
            Validator.showInfo(this, "Student saved!");
            clearForm(); refreshTable("");
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void updateRecord() {
        if (selectedId < 0) { Validator.showError(this, "Select a student."); return; }
        if (!validateForm()) return;
        try {
            Student s = new Student(selectedId, tfCode.getText().trim(), tfFirst.getText().trim(),
                tfLast.getText().trim(), tfEmail.getText().trim(), tfPhone.getText().trim(),
                tfAddress.getText().trim(), (String)cbGender.getSelectedItem(), tfDate.getText().trim());
            dao.update(s);
            Validator.showInfo(this, "Student updated!");
            clearForm(); refreshTable("");
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteRecord() {
        if (selectedId < 0) { Validator.showError(this, "Select a student."); return; }
        if (!Validator.confirm(this, "Delete this student? Linked tenancy records will be affected.")) return;
        try {
            dao.delete(selectedId);
            Validator.showInfo(this, "Student deleted.");
            clearForm(); refreshTable("");
        } catch (Exception ex) {
            Validator.showError(this, "Cannot delete: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        boolean ok = true;
        ok &= !Validator.isEmpty(tfCode.getText());   Validator.highlightField(tfCode, !Validator.isEmpty(tfCode.getText()));
        ok &= !Validator.isEmpty(tfFirst.getText());  Validator.highlightField(tfFirst, !Validator.isEmpty(tfFirst.getText()));
        ok &= !Validator.isEmpty(tfLast.getText());   Validator.highlightField(tfLast, !Validator.isEmpty(tfLast.getText()));
        ok &= Validator.isValidEmail(tfEmail.getText()); Validator.highlightField(tfEmail, Validator.isValidEmail(tfEmail.getText()));
        ok &= Validator.isValidDate(tfDate.getText()); Validator.highlightField(tfDate, Validator.isValidDate(tfDate.getText()));
        if (!ok) Validator.showError(this, "Please fix highlighted fields. Date format: yyyy-MM-dd");
        return ok;
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        selectedId = (int) tableModel.getValueAt(row, 0);
        tfCode.setText((String) tableModel.getValueAt(row, 1));
        tfFirst.setText((String) tableModel.getValueAt(row, 2));
        tfLast.setText((String) tableModel.getValueAt(row, 3));
        tfEmail.setText((String) tableModel.getValueAt(row, 4));
        tfPhone.setText(tableModel.getValueAt(row, 5) == null ? "" : (String) tableModel.getValueAt(row, 5));
        cbGender.setSelectedItem(tableModel.getValueAt(row, 6));
        tfDate.setText((String) tableModel.getValueAt(row, 7));
    }

    private void clearForm() {
        selectedId = -1;
        for (JTextField tf : new JTextField[]{tfCode, tfFirst, tfLast, tfEmail, tfPhone, tfAddress, tfDate})
            tf.setText("");
        cbGender.setSelectedIndex(0);
        for (JTextField tf : new JTextField[]{tfCode, tfFirst, tfLast, tfEmail, tfDate})
            Validator.highlightField(tf, true);
        table.clearSelection();
    }

    private void refreshTable(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Student> list = keyword.isBlank() ? dao.getAll() : dao.search(keyword);
            for (Student s : list) {
                tableModel.addRow(new Object[]{s.getStudentId(), s.getStudentCode(),
                    s.getFirstName(), s.getLastName(), s.getEmail(), s.getPhone(),
                    s.getGender(), s.getEnrollmentDate()});
            }
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    // ─── UI Helpers ──────────────────────────────────────────────────────────
    private JPanel createCard(int w) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.setPreferredSize(new Dimension(w, 0));
        return card;
    }

    private JTextField addField(JPanel p, String label) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(MUTED); l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(4));
        JTextField tf = styleInput(new JTextField());
        tf.setAlignmentX(LEFT_ALIGNMENT);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(tf); p.add(Box.createVerticalStrut(10));
        return tf;
    }

    private JTextField styleInput(JTextField tf) {
        tf.setBackground(INPUT_BG); tf.setForeground(TEXT); tf.setCaretColor(TEXT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105)),
            new EmptyBorder(4, 10, 4, 10)));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return tf;
    }

    private <T> void styleCombo(JComboBox<T> cb) {
        cb.setBackground(INPUT_BG); cb.setForeground(TEXT);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setAlignmentX(LEFT_ALIGNMENT);
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    private JButton createBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JTable buildStyledTable(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setBackground(CARD_BG); t.setForeground(TEXT);
        t.setGridColor(new Color(51, 65, 85)); t.setRowHeight(34);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setSelectionBackground(new Color(99, 102, 241, 80));
        t.setSelectionForeground(TEXT);
        t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setBackground(new Color(22, 33, 62)); h.setForeground(MUTED);
        h.setFont(new Font("Segoe UI", Font.BOLD, 12));
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
        return t;
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        sp.getViewport().setBackground(CARD_BG);
    }
}
