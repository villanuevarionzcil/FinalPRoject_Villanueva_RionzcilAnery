package gui;

import dao.PaymentDAO;
import dao.TenantDAO;
import models.Payment;
import models.Tenant;
import utils.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * PaymentPanel - CRUD panel for recording and viewing monthly payments.
 * FK: tenant_id -> tenants (transaction detail table)
 */
public class PaymentPanel extends JPanel {

    private static final Color BG       = new Color(15, 23, 42);
    private static final Color CARD_BG  = new Color(30, 41, 59);
    private static final Color ACCENT   = new Color(99, 102, 241);
    private static final Color TEAL     = new Color(20, 184, 166);
    private static final Color RED      = new Color(239, 68, 68);
    private static final Color TEXT     = new Color(248, 250, 252);
    private static final Color MUTED    = new Color(148, 163, 184);
    private static final Color INPUT_BG = new Color(51, 65, 85);

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final TenantDAO  tenantDAO  = new TenantDAO();

    private JTextField tfSearch, tfAmount, tfDate, tfRemarks;
    private JComboBox<Tenant> cbTenant;
    private JComboBox<String> cbMethod;
    private JLabel lblTotal;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1;

    public PaymentPanel() {
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
        refreshTable("");
    }

    private JPanel buildFormPanel() {
        JPanel card = createCard(300);
        JLabel title = new JLabel("Payment Record");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT);
        card.add(title);
        card.add(Box.createVerticalStrut(16));

        // Tenant dropdown (active tenants)
        JLabel tLbl = new JLabel("Tenant *");
        tLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tLbl.setForeground(MUTED); tLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(tLbl); card.add(Box.createVerticalStrut(4));
        cbTenant = new JComboBox<>(); styleCombo(cbTenant); loadTenants();
        card.add(cbTenant); card.add(Box.createVerticalStrut(12));

        tfAmount  = addField(card, "Amount (PHP) *");
        tfDate    = addField(card, "Payment Date *  (yyyy-MM-dd)");
        tfDate.setText(LocalDate.now().toString());  // default to today

        JLabel mLbl = new JLabel("Payment Method *");
        mLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mLbl.setForeground(MUTED); mLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(mLbl); card.add(Box.createVerticalStrut(4));
        cbMethod = new JComboBox<>(new String[]{"Cash", "Bank Transfer", "GCash", "Maya"});
        styleCombo(cbMethod);
        card.add(cbMethod); card.add(Box.createVerticalStrut(12));

        tfRemarks = addField(card, "Remarks");

        // Total revenue display
        card.add(Box.createVerticalStrut(12));
        lblTotal = new JLabel("Total Revenue: PHP 0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotal.setForeground(TEAL);
        lblTotal.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lblTotal);
        card.add(Box.createVerticalStrut(16));
        updateTotalLabel();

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
        tfSearch.setToolTipText("Search by student name, room, method, or date...");
        JButton btnSearch = createBtn("🔍 Search", ACCENT);
        btnSearch.addActionListener(e -> refreshTable(tfSearch.getText()));
        tfSearch.addActionListener(e -> refreshTable(tfSearch.getText()));
        searchRow.add(tfSearch, BorderLayout.CENTER);
        searchRow.add(btnSearch, BorderLayout.EAST);
        panel.add(searchRow, BorderLayout.NORTH);

        String[] cols = {"ID", "Tenant", "Student", "Room", "Amount", "Date", "Method", "Remarks"};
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
            Tenant sel = (Tenant) cbTenant.getSelectedItem();
            Payment p = new Payment(
                sel.getTenantId(),
                Double.parseDouble(tfAmount.getText().trim()),
                tfDate.getText().trim(),
                (String) cbMethod.getSelectedItem(),
                tfRemarks.getText().trim()
            );
            paymentDAO.add(p);
            Validator.showInfo(this, "Payment recorded!");
            clearForm(); refreshTable(""); updateTotalLabel();
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void updateRecord() {
        if (selectedId < 0) { Validator.showError(this, "Select a payment first."); return; }
        if (!validateForm()) return;
        try {
            Tenant sel = (Tenant) cbTenant.getSelectedItem();
            Payment p = new Payment(selectedId,
                sel.getTenantId(),
                Double.parseDouble(tfAmount.getText().trim()),
                tfDate.getText().trim(),
                (String) cbMethod.getSelectedItem(),
                tfRemarks.getText().trim()
            );
            paymentDAO.update(p);
            Validator.showInfo(this, "Payment updated!");
            clearForm(); refreshTable(""); updateTotalLabel();
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteRecord() {
        if (selectedId < 0) { Validator.showError(this, "Select a payment first."); return; }
        if (!Validator.confirm(this, "Delete this payment record?")) return;
        try {
            paymentDAO.delete(selectedId);
            Validator.showInfo(this, "Payment deleted.");
            clearForm(); refreshTable(""); updateTotalLabel();
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        boolean ok = true;
        ok &= Validator.isPositiveDouble(tfAmount.getText()); Validator.highlightField(tfAmount, Validator.isPositiveDouble(tfAmount.getText()));
        ok &= Validator.isValidDate(tfDate.getText());        Validator.highlightField(tfDate, Validator.isValidDate(tfDate.getText()));
        if (!ok) Validator.showError(this, "Amount must be positive. Date format: yyyy-MM-dd");
        return ok;
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        selectedId = (int) tableModel.getValueAt(row, 0);
        int tenantId = (int) tableModel.getValueAt(row, 1);
        for (int i = 0; i < cbTenant.getItemCount(); i++) {
            if (cbTenant.getItemAt(i).getTenantId() == tenantId) { cbTenant.setSelectedIndex(i); break; }
        }
        tfAmount.setText(tableModel.getValueAt(row, 4).toString().replace("PHP ", "").replace(",", ""));
        tfDate.setText((String) tableModel.getValueAt(row, 5));
        cbMethod.setSelectedItem(tableModel.getValueAt(row, 6));
        tfRemarks.setText(tableModel.getValueAt(row, 7) == null ? "" : tableModel.getValueAt(row, 7).toString());
    }

    private void clearForm() {
        selectedId = -1;
        tfAmount.setText(""); tfDate.setText(LocalDate.now().toString()); tfRemarks.setText("");
        if (cbTenant.getItemCount() > 0) cbTenant.setSelectedIndex(0);
        cbMethod.setSelectedIndex(0);
        Validator.highlightField(tfAmount, true); Validator.highlightField(tfDate, true);
        table.clearSelection();
    }

    private void refreshTable(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Payment> list = keyword.isBlank() ? paymentDAO.getAll() : paymentDAO.search(keyword);
            for (Payment p : list) {
                tableModel.addRow(new Object[]{
                    p.getPaymentId(), p.getTenantId(), p.getStudentName(), p.getRoomNumber(),
                    String.format("PHP %,.2f", p.getAmount()),
                    p.getPaymentDate(), p.getPaymentMethod(), p.getRemarks()
                });
            }
        } catch (Exception ex) {
            Validator.showError(this, "Error: " + ex.getMessage());
        }
    }

    private void loadTenants() {
        cbTenant.removeAllItems();
        try {
            for (Tenant t : tenantDAO.getAll()) cbTenant.addItem(t);
        } catch (Exception ignored) {}
    }

    private void updateTotalLabel() {
        try {
            lblTotal.setText(String.format("Total Revenue: PHP %,.2f", paymentDAO.getTotalRevenue()));
        } catch (Exception ignored) {}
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
