package gui;

import dao.RoomDAO;
import dao.StudentDAO;
import dao.TenantDAO;
import models.Room;
import models.Student;
import models.Tenant;
import utils.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * TenantPanel - Transaction header management linking students to rooms.
 * Demonstrates multi-table FK interaction and transaction-oriented DB operation.
 */
public class TenantPanel extends JPanel {

    private static final Color BG       = new Color(15, 23, 42);
    private static final Color CARD_BG  = new Color(30, 41, 59);
    private static final Color ACCENT   = new Color(99, 102, 241);
    private static final Color TEAL     = new Color(20, 184, 166);
    private static final Color RED      = new Color(239, 68, 68);
    private static final Color AMBER    = new Color(245, 158, 11);
    private static final Color TEXT     = new Color(248, 250, 252);
    private static final Color MUTED    = new Color(148, 163, 184);
    private static final Color INPUT_BG = new Color(51, 65, 85);

    private final TenantDAO  tenantDAO  = new TenantDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final RoomDAO    roomDAO    = new RoomDAO();

    private JTextField tfSearch, tfStart, tfEnd;
    private JComboBox<Student> cbStudent;
    private JComboBox<Room>    cbRoom;
    private JComboBox<String>  cbStatus;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1;

    public TenantPanel() {
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
        refreshTable("");
    }

    private JPanel buildFormPanel() {
        JPanel card = createCard(310);
        JLabel title = new JLabel("Tenant Assignment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT);
        card.add(title);
        card.add(Box.createVerticalStrut(16));

        // Student dropdown
        addComboLabel(card, "Student *");
        cbStudent = new JComboBox<>(); styleCombo(cbStudent); loadStudents();
        card.add(cbStudent); card.add(Box.createVerticalStrut(12));

        // Room dropdown (available rooms)
        addComboLabel(card, "Room *");
        cbRoom = new JComboBox<>(); styleCombo(cbRoom); loadRooms();
        card.add(cbRoom); card.add(Box.createVerticalStrut(12));

        tfStart = addField(card, "Start Date *  (yyyy-MM-dd)");
        tfEnd   = addField(card, "End Date (yyyy-MM-dd, blank if active)");

        addComboLabel(card, "Status *");
        cbStatus = new JComboBox<>(new String[]{"Active", "Ended", "Evicted"});
        styleCombo(cbStatus); card.add(cbStatus); card.add(Box.createVerticalStrut(16));

        // Info label
        JLabel note = new JLabel("<html><i>Note: Assigning a tenant sets room to Occupied.<br>Ending/Evicting resets it to Available.</i></html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(MUTED); note.setAlignmentX(LEFT_ALIGNMENT);
        card.add(note); card.add(Box.createVerticalStrut(16));

        JButton btnSave   = createBtn("💾 Assign",  ACCENT);
        JButton btnUpdate = createBtn("✏ Update",   TEAL);
        JButton btnDelete = createBtn("🗑 Delete",  RED);
        JButton btnClear  = createBtn("✕ Clear",   new Color(71, 85, 105));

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
        tfSearch.setToolTipText("Search by student name, code, room, or status...");
        JButton btnSearch = createBtn("🔍 Search", ACCENT);
        btnSearch.addActionListener(e -> refreshTable(tfSearch.getText()));
        tfSearch.addActionListener(e -> refreshTable(tfSearch.getText()));
        searchRow.add(tfSearch, BorderLayout.CENTER);
        searchRow.add(btnSearch, BorderLayout.EAST);
        panel.add(searchRow, BorderLayout.NORTH);

        String[] cols = {"ID", "Student Code", "Student Name", "Room", "Type", "Rate/mo", "Start", "End", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildStyledTable(tableModel);
        table.getColumnModel().getColumn(8).setCellRenderer(new TenantStatusRenderer());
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
            Student sel = (Student) cbStudent.getSelectedItem();
            Room    rm  = (Room)    cbRoom.getSelectedItem();
            Tenant t = new Tenant(
                sel.getStudentId(), rm.getRoomId(),
                tfStart.getText().trim(),
                tfEnd.getText().trim().isEmpty() ? null : tfEnd.getText().trim(),
                (String) cbStatus.getSelectedItem()
            );
            tenantDAO.add(t);
            Validator.showInfo(this, "Tenant assigned successfully!");
            clearForm(); refreshTable(""); loadRooms();
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void updateRecord() {
        if (selectedId < 0) { Validator.showError(this, "Select a record."); return; }
        if (!validateForm()) return;
        try {
            Student sel = (Student) cbStudent.getSelectedItem();
            Room    rm  = (Room)    cbRoom.getSelectedItem();
            Tenant t = new Tenant(selectedId,
                sel.getStudentId(), rm.getRoomId(),
                tfStart.getText().trim(),
                tfEnd.getText().trim().isEmpty() ? null : tfEnd.getText().trim(),
                (String) cbStatus.getSelectedItem()
            );
            tenantDAO.update(t);
            Validator.showInfo(this, "Tenant record updated!");
            clearForm(); refreshTable(""); loadRooms();
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteRecord() {
        if (selectedId < 0) { Validator.showError(this, "Select a record."); return; }
        if (!Validator.confirm(this, "Delete this tenant record? Linked payments will also be deleted.")) return;
        try {
            tenantDAO.delete(selectedId);
            Validator.showInfo(this, "Tenant deleted.");
            clearForm(); refreshTable(""); loadRooms();
        } catch (Exception ex) {
            Validator.showError(this, "Cannot delete: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        boolean ok = true;
        ok &= Validator.isValidDate(tfStart.getText()); Validator.highlightField(tfStart, Validator.isValidDate(tfStart.getText()));
        if (!tfEnd.getText().isBlank()) {
            boolean endOk = Validator.isValidDate(tfEnd.getText()) && Validator.isDateRangeValid(tfStart.getText(), tfEnd.getText());
            Validator.highlightField(tfEnd, endOk);
            ok &= endOk;
        }
        if (!ok) Validator.showError(this, "Check date fields. End must be after Start.");
        return ok;
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        selectedId = (int) tableModel.getValueAt(row, 0);
        String code = (String) tableModel.getValueAt(row, 1);
        for (int i = 0; i < cbStudent.getItemCount(); i++) {
            if (cbStudent.getItemAt(i).getStudentCode().equals(code)) { cbStudent.setSelectedIndex(i); break; }
        }
        String roomNum = (String) tableModel.getValueAt(row, 3);
        for (int i = 0; i < cbRoom.getItemCount(); i++) {
            if (cbRoom.getItemAt(i).getRoomNumber().equals(roomNum)) { cbRoom.setSelectedIndex(i); break; }
        }
        tfStart.setText(tableModel.getValueAt(row, 6) == null ? "" : tableModel.getValueAt(row, 6).toString());
        tfEnd.setText(tableModel.getValueAt(row, 7) == null ? "" : tableModel.getValueAt(row, 7).toString());
        cbStatus.setSelectedItem(tableModel.getValueAt(row, 8));
    }

    private void clearForm() {
        selectedId = -1;
        if (cbStudent.getItemCount() > 0) cbStudent.setSelectedIndex(0);
        loadRooms();
        tfStart.setText(""); tfEnd.setText("");
        cbStatus.setSelectedIndex(0);
        Validator.highlightField(tfStart, true); Validator.highlightField(tfEnd, true);
        table.clearSelection();
    }

    private void refreshTable(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Tenant> list = keyword.isBlank() ? tenantDAO.getAll() : tenantDAO.search(keyword);
            for (Tenant t : list) {
                tableModel.addRow(new Object[]{
                    t.getTenantId(), t.getStudentCode(), t.getStudentName(),
                    t.getRoomNumber(), t.getRoomTypeName(),
                    String.format("PHP %,.2f", t.getMonthlyRate()),
                    t.getStartDate(), t.getEndDate(), t.getStatus()
                });
            }
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void loadStudents() {
        cbStudent.removeAllItems();
        try {
            for (Student s : studentDAO.getAll()) cbStudent.addItem(s);
        } catch (Exception ignored) {}
    }

    private void loadRooms() {
        cbRoom.removeAllItems();
        try {
            // When editing (selectedId >= 0), show all rooms; otherwise show available only
            List<Room> rooms = selectedId >= 0 ? roomDAO.getAll() : roomDAO.getAvailableRooms();
            for (Room r : rooms) cbRoom.addItem(r);
        } catch (Exception ignored) {}
    }

    // ─── Status renderer ─────────────────────────────────────────────────────
    static class TenantStatusRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            String s = v == null ? "" : v.toString();
            switch (s) {
                case "Active"  -> setForeground(new Color(20, 184, 166));
                case "Ended"   -> setForeground(new Color(148, 163, 184));
                case "Evicted" -> setForeground(new Color(239, 68, 68));
                default        -> setForeground(new Color(248, 250, 252));
            }
            setBackground(sel ? new Color(99, 102, 241, 80) : new Color(30, 41, 59));
            return this;
        }
    }

    // ─── UI Helpers ──────────────────────────────────────────────────────────
    private void addComboLabel(JPanel p, String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(MUTED); l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(4));
    }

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
        p.add(tf); p.add(Box.createVerticalStrut(12));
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
