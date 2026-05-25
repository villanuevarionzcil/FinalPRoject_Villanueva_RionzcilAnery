package gui;

import dao.RoomDAO;
import dao.RoomTypeDAO;
import models.Room;
import models.RoomType;
import utils.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * RoomPanel - CRUD panel for rooms table, with room type FK dropdown.
 */
public class RoomPanel extends JPanel {

    private static final Color BG       = new Color(15, 23, 42);
    private static final Color CARD_BG  = new Color(30, 41, 59);
    private static final Color ACCENT   = new Color(99, 102, 241);
    private static final Color TEAL     = new Color(20, 184, 166);
    private static final Color RED      = new Color(239, 68, 68);
    private static final Color TEXT     = new Color(248, 250, 252);
    private static final Color MUTED    = new Color(148, 163, 184);
    private static final Color INPUT_BG = new Color(51, 65, 85);

    private final RoomDAO     roomDAO     = new RoomDAO();
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();

    private JTextField tfSearch, tfRoomNum, tfFloor, tfNotes;
    private JComboBox<RoomType>  cbRoomType;
    private JComboBox<String>    cbStatus;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1;

    public RoomPanel() {
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
        refreshTable("");
    }

    private JPanel buildFormPanel() {
        JPanel card = createCard(300);

        JLabel title = new JLabel("Room Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT);
        card.add(title);
        card.add(Box.createVerticalStrut(16));

        tfRoomNum = addField(card, "Room Number *");
        tfFloor   = addField(card, "Floor *");

        // Room Type dropdown
        JLabel rtLbl = new JLabel("Room Type *");
        rtLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        rtLbl.setForeground(MUTED);
        rtLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(rtLbl);
        card.add(Box.createVerticalStrut(4));
        cbRoomType = new JComboBox<>();
        styleCombo(cbRoomType);
        card.add(cbRoomType);
        card.add(Box.createVerticalStrut(12));
        loadRoomTypes();

        // Status dropdown
        JLabel stLbl = new JLabel("Status *");
        stLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        stLbl.setForeground(MUTED);
        stLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(stLbl);
        card.add(Box.createVerticalStrut(4));
        cbStatus = new JComboBox<>(new String[]{"Available", "Occupied", "Under Maintenance"});
        styleCombo(cbStatus);
        card.add(cbStatus);
        card.add(Box.createVerticalStrut(12));

        tfNotes = addField(card, "Notes");
        card.add(Box.createVerticalStrut(8));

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
        tfSearch.setToolTipText("Search by room number, type, or status...");
        JButton btnSearch = createBtn("🔍 Search", ACCENT);
        btnSearch.addActionListener(e -> refreshTable(tfSearch.getText()));
        tfSearch.addActionListener(e -> refreshTable(tfSearch.getText()));
        searchRow.add(tfSearch, BorderLayout.CENTER);
        searchRow.add(btnSearch, BorderLayout.EAST);
        panel.add(searchRow, BorderLayout.NORTH);

        String[] cols = {"ID", "Room No.", "Floor", "Type", "Status", "Notes"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildStyledTable(tableModel);
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());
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
            Room r = new Room(
                tfRoomNum.getText().trim(),
                Integer.parseInt(tfFloor.getText().trim()),
                ((RoomType)cbRoomType.getSelectedItem()).getRoomTypeId(),
                (String)cbStatus.getSelectedItem(),
                tfNotes.getText().trim()
            );
            roomDAO.add(r);
            Validator.showInfo(this, "Room saved!");
            clearForm(); refreshTable("");
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void updateRecord() {
        if (selectedId < 0) { Validator.showError(this, "Select a room first."); return; }
        if (!validateForm()) return;
        try {
            Room r = new Room(
                tfRoomNum.getText().trim(),
                Integer.parseInt(tfFloor.getText().trim()),
                ((RoomType)cbRoomType.getSelectedItem()).getRoomTypeId(),
                (String)cbStatus.getSelectedItem(),
                tfNotes.getText().trim()
            );
            r.setRoomId(selectedId);
            roomDAO.update(r);
            Validator.showInfo(this, "Room updated!");
            clearForm(); refreshTable("");
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteRecord() {
        if (selectedId < 0) { Validator.showError(this, "Select a room first."); return; }
        if (!Validator.confirm(this, "Delete this room? This may affect linked tenants.")) return;
        try {
            roomDAO.delete(selectedId);
            Validator.showInfo(this, "Room deleted.");
            clearForm(); refreshTable("");
        } catch (Exception ex) {
            Validator.showError(this, "Cannot delete: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        boolean ok = true;
        ok &= !Validator.isEmpty(tfRoomNum.getText()); Validator.highlightField(tfRoomNum, !Validator.isEmpty(tfRoomNum.getText()));
        ok &= Validator.isPositiveInt(tfFloor.getText()); Validator.highlightField(tfFloor, Validator.isPositiveInt(tfFloor.getText()));
        if (!ok) Validator.showError(this, "Please fill all required fields correctly.");
        return ok;
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        selectedId = (int) tableModel.getValueAt(row, 0);
        tfRoomNum.setText((String) tableModel.getValueAt(row, 1));
        tfFloor.setText(tableModel.getValueAt(row, 2).toString());
        String typeName = (String) tableModel.getValueAt(row, 3);
        for (int i = 0; i < cbRoomType.getItemCount(); i++) {
            if (cbRoomType.getItemAt(i).getTypeName().equals(typeName)) {
                cbRoomType.setSelectedIndex(i); break;
            }
        }
        cbStatus.setSelectedItem(tableModel.getValueAt(row, 4));
        tfNotes.setText(tableModel.getValueAt(row, 5) == null ? "" : tableModel.getValueAt(row, 5).toString());
    }

    private void clearForm() {
        selectedId = -1;
        tfRoomNum.setText(""); tfFloor.setText(""); tfNotes.setText("");
        if (cbRoomType.getItemCount() > 0) cbRoomType.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        Validator.highlightField(tfRoomNum, true); Validator.highlightField(tfFloor, true);
        table.clearSelection();
    }

    private void refreshTable(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Room> list = keyword.isBlank() ? roomDAO.getAll() : roomDAO.search(keyword);
            for (Room r : list) {
                tableModel.addRow(new Object[]{r.getRoomId(), r.getRoomNumber(), r.getFloor(),
                    r.getRoomTypeName(), r.getStatus(), r.getNotes()});
            }
        } catch (Exception ex) {
            Validator.showError(this, "Error loading rooms: " + ex.getMessage());
        }
    }

    private void loadRoomTypes() {
        try {
            for (RoomType rt : roomTypeDAO.getAll()) cbRoomType.addItem(rt);
        } catch (Exception ignored) {}
    }

    // ─── Status color renderer ───────────────────────────────────────────────
    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            String s = v == null ? "" : v.toString();
            switch (s) {
                case "Available"        -> setForeground(new Color(20, 184, 166));
                case "Occupied"         -> setForeground(new Color(245, 158, 11));
                case "Under Maintenance"-> setForeground(new Color(239, 68, 68));
                default                 -> setForeground(new Color(248, 250, 252));
            }
            setBackground(sel ? new Color(99, 102, 241, 80) : new Color(30, 41, 59));
            return this;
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
