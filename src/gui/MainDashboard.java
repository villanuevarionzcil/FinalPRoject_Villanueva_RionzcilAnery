package gui;

import dao.*;
import database.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * MainDashboard - The primary navigation frame of the Dormitory Management System.
 * Uses a sidebar for navigation and shows live statistics cards.
 */
public class MainDashboard extends JFrame {

    // ─── Colors ──────────────────────────────────────────────────────────────
    private static final Color BG_DARK      = new Color(15, 23, 42);
    private static final Color BG_SIDEBAR   = new Color(22, 33, 62);
    private static final Color ACCENT_BLUE  = new Color(99, 102, 241);
    private static final Color ACCENT_TEAL  = new Color(20, 184, 166);
    private static final Color ACCENT_AMBER = new Color(245, 158, 11);
    private static final Color ACCENT_RED   = new Color(239, 68, 68);
    private static final Color TEXT_WHITE   = new Color(248, 250, 252);
    private static final Color TEXT_MUTED   = new Color(148, 163, 184);
    private static final Color SIDEBAR_HOVER= new Color(99, 102, 241, 60);
    private static final Color CARD_BG      = new Color(30, 41, 59);

    private JPanel contentArea;
    private JLabel pageTitle;

    public MainDashboard() {
        initUI();
        loadDashboardContent();
    }

    private void initUI() {
        setTitle("Dormitory Management System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                if (Validator.confirm(MainDashboard.this, "Are you sure you want to exit?")) {
                    DBConnection.closeConnection();
                    System.exit(0);
                }
            }
        });

        getContentPane().setBackground(BG_DARK);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);
    }

    // ─── Sidebar ─────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Logo / App Name
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setBackground(BG_SIDEBAR);
        logoPanel.setBorder(new EmptyBorder(24, 20, 24, 20));
        JLabel appName = new JLabel("<html><b>🏠 DormSystem</b></html>");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 17));
        appName.setForeground(TEXT_WHITE);
        logoPanel.add(appName, BorderLayout.CENTER);
        sidebar.add(logoPanel);

        // Divider
        sidebar.add(createDivider());

        // Nav label
        JLabel navLabel = new JLabel("NAVIGATION");
        navLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        navLabel.setForeground(TEXT_MUTED);
        navLabel.setBorder(new EmptyBorder(16, 20, 8, 0));
        navLabel.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(navLabel);

        // Nav buttons
        sidebar.add(buildNavButton("📊  Dashboard",     "dashboard"));
        sidebar.add(buildNavButton("🛏  Room Types",    "roomtypes"));
        sidebar.add(buildNavButton("🚪  Rooms",          "rooms"));
        sidebar.add(buildNavButton("🎓  Students",       "students"));
        sidebar.add(buildNavButton("📋  Tenants",        "tenants"));
        sidebar.add(buildNavButton("💳  Payments",       "payments"));

        sidebar.add(Box.createVerticalGlue());

        // Footer
        JLabel version = new JLabel("v1.0  |  OOP Final Project");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        version.setForeground(TEXT_MUTED);
        version.setBorder(new EmptyBorder(0, 20, 16, 0));
        version.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(version);

        return sidebar;
    }

    private JButton buildNavButton(String text, String action) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(SIDEBAR_HOVER);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(TEXT_WHITE);
        btn.setBackground(new Color(0, 0, 0, 0));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(220, 44));
        btn.setPreferredSize(new Dimension(220, 44));
        btn.setBorder(new EmptyBorder(0, 20, 0, 0));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.addActionListener(e -> navigate(action));
        return btn;
    }

    // ─── Main Area ──────────────────────────────────────────────────────────
    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG_DARK);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_DARK);
        topBar.setBorder(new EmptyBorder(20, 28, 12, 28));

        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        pageTitle.setForeground(TEXT_WHITE);
        topBar.add(pageTitle, BorderLayout.WEST);

        JLabel dateLabel = new JLabel(java.time.LocalDate.now().toString());
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateLabel.setForeground(TEXT_MUTED);
        topBar.add(dateLabel, BorderLayout.EAST);

        main.add(topBar, BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BG_DARK);
        contentArea.setBorder(new EmptyBorder(0, 20, 20, 20));
        main.add(contentArea, BorderLayout.CENTER);

        return main;
    }

    // ─── Navigation ──────────────────────────────────────────────────────────
    private void navigate(String action) {
        contentArea.removeAll();
        switch (action) {
            case "dashboard"  -> { pageTitle.setText("Dashboard");    loadDashboardContent(); }
            case "roomtypes"  -> { pageTitle.setText("Room Types");   contentArea.add(new RoomTypePanel()); }
            case "rooms"      -> { pageTitle.setText("Rooms");         contentArea.add(new RoomPanel()); }
            case "students"   -> { pageTitle.setText("Students");      contentArea.add(new StudentPanel()); }
            case "tenants"    -> { pageTitle.setText("Tenants");       contentArea.add(new TenantPanel()); }
            case "payments"   -> { pageTitle.setText("Payments");      contentArea.add(new PaymentPanel()); }
        }
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ─── Dashboard Content ───────────────────────────────────────────────────
    private void loadDashboardContent() {
        contentArea.removeAll();

        JPanel dashPanel = new JPanel();
        dashPanel.setLayout(new BoxLayout(dashPanel, BoxLayout.Y_AXIS));
        dashPanel.setBackground(BG_DARK);
        dashPanel.setOpaque(false);

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        statsRow.setAlignmentX(LEFT_ALIGNMENT);

        try {
            StudentDAO stu = new StudentDAO();
            RoomDAO rom    = new RoomDAO();
            TenantDAO ten  = new TenantDAO();
            PaymentDAO pay = new PaymentDAO();

            statsRow.add(buildStatCard("Total Students",  String.valueOf(stu.countAll()),        "🎓", ACCENT_BLUE));
            statsRow.add(buildStatCard("Available Rooms", String.valueOf(rom.countByStatus("Available")), "🚪", ACCENT_TEAL));
            statsRow.add(buildStatCard("Active Tenants",  String.valueOf(ten.countActive()),     "📋", ACCENT_AMBER));
            statsRow.add(buildStatCard("Total Revenue",   String.format("PHP %.2f", pay.getTotalRevenue()), "💳", ACCENT_RED));
        } catch (Exception e) {
            statsRow.add(buildStatCard("Students",  "—", "🎓", ACCENT_BLUE));
            statsRow.add(buildStatCard("Available", "—", "🚪", ACCENT_TEAL));
            statsRow.add(buildStatCard("Tenants",   "—", "📋", ACCENT_AMBER));
            statsRow.add(buildStatCard("Revenue",   "—", "💳", ACCENT_RED));
        }

        dashPanel.add(statsRow);
        dashPanel.add(Box.createVerticalStrut(24));

        // Quick-action buttons
        JLabel quickLabel = new JLabel("Quick Actions");
        quickLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        quickLabel.setForeground(TEXT_WHITE);
        quickLabel.setAlignmentX(LEFT_ALIGNMENT);
        dashPanel.add(quickLabel);
        dashPanel.add(Box.createVerticalStrut(12));

        JPanel quickRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        quickRow.setOpaque(false);
        quickRow.setAlignmentX(LEFT_ALIGNMENT);
        quickRow.add(buildQuickBtn("➕ Add Student",  "students"));
        quickRow.add(buildQuickBtn("🏠 Assign Room",  "tenants"));
        quickRow.add(buildQuickBtn("💳 Record Payment","payments"));
        quickRow.add(buildQuickBtn("🔍 View Rooms",   "rooms"));
        dashPanel.add(quickRow);

        contentArea.add(dashPanel);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private JPanel buildStatCard(String label, String value, String icon, Color accentColor) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(accentColor);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout(10, 0));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        card.setPreferredSize(new Dimension(200, 100));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        card.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valLabel.setForeground(accentColor);
        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLabel.setForeground(TEXT_MUTED);
        textPanel.add(valLabel);
        textPanel.add(lblLabel);
        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private JButton buildQuickBtn(String text, String action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(TEXT_WHITE);
        btn.setBackground(ACCENT_BLUE);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> navigate(action));
        return btn;
    }

    private JSeparator createDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 30));
        sep.setMaximumSize(new Dimension(220, 1));
        return sep;
    }

    // Validator usage here (used for window close confirm)
    static class Validator {
        static boolean confirm(Component parent, String msg) {
            return utils.Validator.confirm(parent, msg);
        }
    }
}
