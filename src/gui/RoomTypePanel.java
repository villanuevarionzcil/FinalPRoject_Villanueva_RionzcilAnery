package gui;

import dao.RoomTypeDAO;
import models.RoomType;
import utils.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * RoomTypePanel - CRUD management panel for room_types table.
 * Embedded inside MainDashboard's content area.
 */
public class RoomTypePanel extends JPanel {

    private static final Color BG       = new Color(15, 23, 42);
    private static final Color CARD_BG  = new Color(30, 41, 59);
    private static final Color ACCENT   = new Color(99, 102, 241);
    private static final Color TEAL     = new Color(20, 184, 166);
    private static final Color RED      = new Color(239, 68, 68);
    private static final Color TEXT     = new Color(248, 250, 252);
    private static final Color MUTED    = new Color(148, 163, 184);
    private static final Color INPUT_BG = new Color(51, 65, 85);

    private final RoomTypeDAO dao = new RoomTypeDAO();

    private JTextField tfSearch, tfName, tfRate, tfMax, tfDesc;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1;

    public RoomTypePanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(BG);
        setOpaque(false);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
        refreshTable("");
    }

    // ─── Form Panel ──────────────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel card = createCard(300);

        JLabel title = new JLabel("Room Type Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT);
        card.add(title);
        card.add(Box.createVerticalStrut(16));

        tfName = addField(card, "Type Name *");
        tfRate = addField(card, "Monthly Rate (PHP) *");
        tfMax  = addField(card, "Max Occupants *");
        tfDesc = addField(card, "Description");

        card.add(Box.createVerticalStrut(20));

        // Buttons
        JButton btnSave   = createBtn("💾 Save",   ACCENT);
        JButton btnUpdate = createBtn("✏ Update", TEAL);
        JButton btnDelete = createBtn("🗑 Delete", RED);
        JButton btnClear  = createBtn("✕ Clear",  new Color(71, 85, 105));

        btnSave.addActionListener(e -> saveRecord());
        btnUpdate.addActionListener(e -> updateRecord());
        btnDelete.addActionListener(e -> deleteRecord());
        btnClear.addActionListener(e -> clearForm());

        JPanel btnRow1 = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow1.setOpaque(false);
        btnRow1.add(btnSave); btnRow1.add(btnUpdate);
        JPanel btnRow2 = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow2.setOpaque(false);
        btnRow2.add(btnDelete); btnRow2.add(btnClear);
        card.add(btnRow1);
        card.add(Box.createVerticalStrut(8));
        card.add(btnRow2);

        return card;
    }

    // ─── Table Panel ─────────────────────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        // Search bar
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        tfSearch = styleInput(new JTextField());
        tfSearch.setToolTipText("Search by type name...");
        JButton btnSearch = createBtn("🔍 Search", ACCENT);
        btnSearch.addActionListener(e -> refreshTable(tfSearch.getText()));
        tfSearch.addActionListener(e -> refreshTable(tfSearch.getText()));
        searchRow.add(new JLabel("") {{ setOpaque(false); }}, BorderLayout.WEST);
        searchRow.add(tfSearch, BorderLayout.CENTER);
        searchRow.add(btnSearch, BorderLayout.EAST);
        panel.add(searchRow, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Type Name", "Monthly Rate", "Max Occupants", "Description"};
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

    // ─── CRUD Actions ────────────────────────────────────────────────────────
    private void saveRecord() {
        if (!validateForm()) return;
        try {
            RoomType rt = new RoomType(
                tfName.getText().trim(),
                Double.parseDouble(tfRate.getText().trim()),
                Integer.parseInt(tfMax.getText().trim()),
                tfDesc.getText().trim()
            );
            dao.add(rt);
            Validator.showInfo(this, "Room type saved successfully!");
            clearForm();
            refreshTable("");
        } catch (Exception ex) {
            Validator.showError(this, "Error saving: " + ex.getMessage());
        }
    }

    private void updateRecord() {
        if (selectedId < 0) { Validator.showError(this, "Select a record to update."); return; }
        if (!validateForm()) return;
        try {
            RoomType rt = new RoomType(
                selectedId,
                tfName.getText().trim(),
                Double.parseDouble(tfRate.getText().trim()),
                Integer.parseInt(tfMax.getText().trim()),
                tfDesc.getText().trim()
            );
            dao.update(rt);
            Validator.showInfo(this, "Room type updated!");
            clearForm();
            refreshTable("");
        } catch (Exception ex) {
            Validator.showError(this, "Error updating: " + ex.getMessage());
        }
    }

    private void deleteRecord() {
        if (selectedId < 0) { Validator.showError(this, "Select a record to delete."); return; }
        if (!Validator.confirm(this, "Delete this room type? This may affect linked rooms.")) return;
        try {
            dao.delete(selectedId);
            Validator.showInfo(this, "Room type deleted.");
            clearForm();
            refreshTable("");
        } catch (Exception ex) {
            Validator.showError(this, "Cannot delete: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        boolean ok = true;
        ok &= !Validator.isEmpty(tfName.getText()); Validator.highlightField(tfName, !Validator.isEmpty(tfName.getText()));
        ok &= Validator.isPositiveDouble(tfRate.getText()); Validator.highlightField(tfRate, Validator.isPositiveDouble(tfRate.getText()));
        ok &= Validator.isPositiveInt(tfMax.getText());     Validator.highlightField(tfMax, Validator.isPositiveInt(tfMax.getText()));
        if (!ok) Validator.showError(this, "Please fix highlighted fields.");
        return ok;
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        selectedId = (int) tableModel.getValueAt(row, 0);
        tfName.setText((String) tableModel.getValueAt(row, 1));
        tfRate.setText(tableModel.getValueAt(row, 2).toString().replace("PHP ", "").replace(",", ""));
        tfMax.setText(tableModel.getValueAt(row, 3).toString());
        tfDesc.setText((String) tableModel.getValueAt(row, 4));
    }

    private void clearForm() {
        selectedId = -1;
        tfName.setText(""); tfRate.setText(""); tfMax.setText(""); tfDesc.setText("");
        Validator.highlightField(tfName, true); Validator.highlightField(tfRate, true); Validator.highlightField(tfMax, true);
        table.clearSelection();
    }

    private void refreshTable(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<RoomType> list = keyword.isBlank() ? dao.getAll() : dao.search(keyword);
            for (RoomType rt : list) {
                tableModel.addRow(new Object[]{
                    rt.getRoomTypeId(),
                    rt.getTypeName(),
                    "PHP " + String.format("%,.2f", rt.getMonthlyRate()),
                    rt.getMaxOccupants(),
                    rt.getDescription()
                });
            }
        } catch (Exception ex) {
            Validator.showError(this, "Error loading data: " + ex.getMessage());
        }
    }

    // ─── Shared UI Helpers ───────────────────────────────────────────────────
    private JPanel createCard(int width) {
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
        card.setPreferredSize(new Dimension(width, 0));
        return card;
    }

    private JTextField addField(JPanel parent, String label) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(MUTED);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));
        JTextField tf = styleInput(new JTextField());
        tf.setAlignmentX(LEFT_ALIGNMENT);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        parent.add(tf);
        parent.add(Box.createVerticalStrut(12));
        return tf;
    }

    private JTextField styleInput(JTextField tf) {
        tf.setBackground(INPUT_BG);
        tf.setForeground(TEXT);
        tf.setCaretColor(TEXT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
            new EmptyBorder(4, 10, 4, 10)
        ));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return tf;
    }

    private JButton createBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JTable buildStyledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(CARD_BG);
        t.setForeground(TEXT);
        t.setGridColor(new Color(51, 65, 85));
        t.setRowHeight(34);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setSelectionBackground(new Color(99, 102, 241, 80));
        t.setSelectionForeground(TEXT);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setFillsViewportHeight(true);
        t.setIntercellSpacing(new Dimension(0, 1));
        JTableHeader hdr = t.getTableHeader();
        hdr.setBackground(new Color(22, 33, 62));
        hdr.setForeground(MUTED);
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 12));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
        return t;
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        sp.getViewport().setBackground(CARD_BG);
        sp.setBackground(CARD_BG);
    }
}
