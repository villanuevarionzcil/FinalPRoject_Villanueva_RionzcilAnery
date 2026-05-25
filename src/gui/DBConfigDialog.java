package gui;

import database.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/**
 * DBConfigDialog - A sleek, modern database configuration wizard.
 * Allows the user to configure MySQL credentials, test the connection,
 * and automatically initialize the database schema and sample data.
 */
public class DBConfigDialog extends JDialog {

    // ─── Modern Theme Colors ──────────────────────────────────────────────────
    private static final Color BG_DARK      = new Color(15, 23, 42);   // Slate 900
    private static final Color CARD_BG      = new Color(30, 41, 59);   // Slate 800
    private static final Color BORDER_COLOR = new Color(51, 65, 85);   // Slate 700
    private static final Color TEXT_WHITE   = new Color(248, 250, 252);
    private static final Color TEXT_MUTED   = new Color(148, 163, 184);
    private static final Color ACCENT_BLUE  = new Color(99, 102, 241); // Indigo
    private static final Color ACCENT_TEAL  = new Color(20, 184, 166); // Teal
    private static final Color ACCENT_RED   = new Color(239, 68, 68);  // Red

    private JTextField txtHost;
    private JTextField txtPort;
    private JTextField txtUser;
    private JPasswordField txtPassword;
    private JTextField txtDbName;

    private JLabel lblStatus;
    private JProgressBar progressBar;
    private JButton btnTest;
    private JButton btnInit;
    private JButton btnSave;

    private boolean succeeded = false;

    public DBConfigDialog(Frame owner) {
        super(owner, "Database Connection Wizard", true);
        initUI();
    }

    private void initUI() {
        setSize(480, 580);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (!succeeded) {
                    System.exit(0);
                }
            }
        });

        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(BG_DARK);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Header Panel (Icon and Title)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("<html><b>⚙️ Database Configuration</b></html>");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(TEXT_WHITE);
        headerPanel.add(lblTitle, BorderLayout.NORTH);

        JLabel lblSubtitle = new JLabel("Set up your MySQL connection parameters below.");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(TEXT_MUTED);
        lblSubtitle.setBorder(new EmptyBorder(4, 0, 12, 0));
        headerPanel.add(lblSubtitle, BorderLayout.CENTER);

        contentPanel.add(headerPanel);
        contentPanel.add(Box.createVerticalStrut(8));

        // Form Panel (Card Layout)
        JPanel formCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        formCard.setOpaque(false);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        formCard.setAlignmentX(LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        // Prep data
        txtHost = createStyledTextField(DBConnection.getHost());
        txtPort = createStyledTextField(DBConnection.getPort());
        txtUser = createStyledTextField(DBConnection.getUser());
        txtPassword = createStyledPasswordField(DBConnection.getPassword());
        txtDbName = createStyledTextField(DBConnection.getDbName());

        addFormField(formCard, "Server Host:", txtHost, gbc, 0);
        addFormField(formCard, "Server Port:", txtPort, gbc, 1);
        addFormField(formCard, "Username:", txtUser, gbc, 2);
        addFormField(formCard, "Password:", txtPassword, gbc, 3);
        addFormField(formCard, "Database Name:", txtDbName, gbc, 4);

        contentPanel.add(formCard);
        contentPanel.add(Box.createVerticalStrut(16));

        // Progress bar
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        progressBar.setAlignmentX(LEFT_ALIGNMENT);
        progressBar.setForeground(ACCENT_BLUE);
        progressBar.setBackground(CARD_BG);
        progressBar.setBorderPainted(false);
        contentPanel.add(progressBar);
        contentPanel.add(Box.createVerticalStrut(8));

        // Status Panel
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setOpaque(false);
        statusPanel.setAlignmentX(LEFT_ALIGNMENT);

        lblStatus = new JLabel("<html><b>Status:</b> <font color='#ef4444'>❌ Not Connected</font></html>");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblStatus.setForeground(TEXT_WHITE);
        statusPanel.add(lblStatus, BorderLayout.WEST);

        contentPanel.add(statusPanel);
        contentPanel.add(Box.createVerticalStrut(18));

        // Actions Row
        JPanel actionsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.setAlignmentX(LEFT_ALIGNMENT);

        btnTest = buildButton("🔌 Test Connection", CARD_BG, TEXT_WHITE);
        btnInit = buildButton("⚡ Init Database", ACCENT_TEAL, Color.WHITE);
        btnSave = buildButton("💾 Save & Connect", ACCENT_BLUE, Color.WHITE);

        btnTest.addActionListener(e -> onTestConnection());
        btnInit.addActionListener(e -> onInitDatabase());
        btnSave.addActionListener(e -> onSaveAndConnect());

        actionsPanel.add(btnTest);
        actionsPanel.add(btnInit);
        actionsPanel.add(btnSave);

        contentPanel.add(actionsPanel);

        // Cancel Button / Footer Panel
        contentPanel.add(Box.createVerticalStrut(14));
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setOpaque(false);
        footerPanel.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnExit = new JButton("Cancel & Exit");
        btnExit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnExit.setForeground(TEXT_MUTED);
        btnExit.setBackground(BG_DARK);
        btnExit.setBorderPainted(false);
        btnExit.setFocusPainted(false);
        btnExit.setContentAreaFilled(false);
        btnExit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExit.addActionListener(e -> System.exit(0));
        footerPanel.add(btnExit);

        contentPanel.add(footerPanel);

        setContentPane(contentPanel);
    }

    private void addFormField(JPanel panel, String labelStr, JComponent field, GridBagConstraints gbc, int row) {
        JLabel label = new JLabel(labelStr);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_MUTED);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(field, gbc);
    }

    private JTextField createStyledTextField(String text) {
        JTextField tf = new JTextField(text);
        styleInput(tf);
        return tf;
    }

    private JPasswordField createStyledPasswordField(String text) {
        JPasswordField pf = new JPasswordField(text);
        styleInput(pf);
        return pf;
    }

    private void styleInput(JComponent c) {
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setBackground(BG_DARK);
        c.setForeground(TEXT_WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    private JButton buildButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void setUIEnabled(boolean enabled) {
        txtHost.setEnabled(enabled);
        txtPort.setEnabled(enabled);
        txtUser.setEnabled(enabled);
        txtPassword.setEnabled(enabled);
        txtDbName.setEnabled(enabled);
        btnTest.setEnabled(enabled);
        btnInit.setEnabled(enabled);
        btnSave.setEnabled(enabled);
    }

    private void onTestConnection() {
        setUIEnabled(false);
        progressBar.setVisible(true);
        lblStatus.setText("<html>Status: <font color='#6366f1'>⏳ Testing connection...</font></html>");

        String host = txtHost.getText().trim();
        String port = txtPort.getText().trim();
        String user = txtUser.getText().trim();
        String pwd  = new String(txtPassword.getPassword());
        String db   = txtDbName.getText().trim();

        new Thread(() -> {
            try {
                DBConnection.testConnection(host, port, user, pwd, db);
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("<html>Status: <font color='#14b8a6'>✅ Connection Successful!</font></html>");
                    JOptionPane.showMessageDialog(this, "Successfully connected to MySQL database!", "Success", JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("<html>Status: <font color='#ef4444'>❌ Connection Failed</font></html>");
                    JOptionPane.showMessageDialog(this, "Failed to connect to MySQL:\n" + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
                });
            } finally {
                SwingUtilities.invokeLater(() -> {
                    setUIEnabled(true);
                    progressBar.setVisible(false);
                });
            }
        }).start();
    }

    private void onInitDatabase() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to initialize the database?\n" +
            "⚠️ WARNING: This will DROP the database if it already exists\n" +
            "and create all tables + load sample dormitory data.",
            "Initialize Database?", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        setUIEnabled(false);
        progressBar.setVisible(true);
        lblStatus.setText("<html>Status: <font color='#6366f1'>⚡ Initializing tables...</font></html>");

        String host = txtHost.getText().trim();
        String port = txtPort.getText().trim();
        String user = txtUser.getText().trim();
        String pwd  = new String(txtPassword.getPassword());
        String db   = txtDbName.getText().trim();

        new Thread(() -> {
            try {
                DBConnection.initializeDatabase(host, port, user, pwd, db);
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("<html>Status: <font color='#14b8a6'>✅ DB Initialized & Connected!</font></html>");
                    JOptionPane.showMessageDialog(this, "Database initialized successfully!\n5 relational tables created and sample data loaded.", "Initialization Complete", JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("<html>Status: <font color='#ef4444'>❌ Init Failed</font></html>");
                    JOptionPane.showMessageDialog(this, "Failed to initialize database:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                });
            } finally {
                SwingUtilities.invokeLater(() -> {
                    setUIEnabled(true);
                    progressBar.setVisible(false);
                });
            }
        }).start();
    }

    private void onSaveAndConnect() {
        String host = txtHost.getText().trim();
        String port = txtPort.getText().trim();
        String user = txtUser.getText().trim();
        String pwd  = new String(txtPassword.getPassword());
        String db   = txtDbName.getText().trim();

        setUIEnabled(false);
        progressBar.setVisible(true);
        lblStatus.setText("<html>Status: <font color='#6366f1'>⏳ Connecting & saving config...</font></html>");

        new Thread(() -> {
            try {
                // Test connection one last time to make sure it works before closing
                DBConnection.testConnection(host, port, user, pwd, db);
                
                // Save properties
                DBConnection.saveConfig(host, port, user, pwd, db);
                
                // Reconnect standard singleton
                DBConnection.getConnection();

                SwingUtilities.invokeLater(() -> {
                    succeeded = true;
                    dispose(); // Close dialog
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("<html>Status: <font color='#ef4444'>❌ Save Failed</font></html>");
                    JOptionPane.showMessageDialog(this,
                        "Could not connect to database with these settings.\n" +
                        "Please verify your credentials or click 'Init Database' first.\n\nError: " + e.getMessage(),
                        "Connection Failed", JOptionPane.ERROR_MESSAGE);
                    setUIEnabled(true);
                    progressBar.setVisible(false);
                });
            }
        }).start();
    }

    public boolean isSucceeded() {
        return succeeded;
    }
}
