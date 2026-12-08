package ph.butuan.smarttraffic.ui;

import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.service.ActivityLogService;
import ph.butuan.smarttraffic.service.IncidentService;
import ph.butuan.smarttraffic.service.LocationService;
import ph.butuan.smarttraffic.service.ReportService;
import ph.butuan.smarttraffic.service.UserService;
import ph.butuan.smarttraffic.util.WindowPreferencesStore;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class MainFrame extends JFrame {
    private final SystemUser user;
    private final UserService userService;
    private final IncidentService incidentService;
    private final LocationService locationService;
    private final ActivityLogService activityLogService;
    private final WindowPreferencesStore windowPreferences = new WindowPreferencesStore(
            Path.of(System.getProperty("user.home"), ".smart-traffic", "ui.properties"));
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final JLabel pageTitle = new JLabel("Dashboard");

    public MainFrame(SystemUser user, UserService userService,
                     IncidentService incidentService, LocationService locationService,
                     ActivityLogService activityLogService) {
        super("Smart Traffic and Road Incident Monitoring System");
        this.user = user;
        this.userService = userService;
        this.incidentService = incidentService;
        this.locationService = locationService;
        this.activityLogService = activityLogService;
        buildInterface();
    }

    private void buildInterface() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        try {
            setSize(windowPreferences.load());
        } catch (IOException exception) {
            setSize(1280, 800);
            JOptionPane.showMessageDialog(this, "Saved window preferences could not be loaded.\n"
                            + exception.getMessage(),
                    "Preferences", JOptionPane.WARNING_MESSAGE);
        }
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                try {
                    windowPreferences.save(getSize());
                } catch (IOException | RuntimeException exception) {
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Window preferences could not be saved.\n" + exception.getMessage(),
                            "Preferences", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BACKGROUND);
        JPanel sidebar = createSidebar();
        JPanel header = createHeader();

        DashboardPanel dashboard = new DashboardPanel(user, incidentService);
        IncidentPanel incidentPanel = new IncidentPanel(user, incidentService, locationService, false);
        IncidentPanel monitoringPanel = new IncidentPanel(user, incidentService, locationService, true);
        ReportService reportService = new ReportService(incidentService, activityLogService);
        ReportsPanel reportsPanel = new ReportsPanel(user, reportService);
        content.add(dashboard, "dashboard");
        content.add(incidentPanel, "incidents");
        content.add(monitoringPanel, "monitoring");
        content.add(reportsPanel, "reports");
        if (user.canManageUsers()) {
            content.add(new UserManagementPanel(user, userService), "users");
            content.add(new LocationManagementPanel(user, locationService), "locations");
            content.add(new ActivityLogPanel(user, activityLogService, reportService), "activity");
        }

        root.add(sidebar, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        dashboard.refresh();
        showPage("dashboard", "Dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UiStyle.NAVY);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));

        JLabel brand = new JLabel("<html><b>SMART TRAFFIC</b><br><span style='font-size:10px'>BUTUAN CITY</span></html>");
        brand.setForeground(java.awt.Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        brand.setBorder(BorderFactory.createEmptyBorder(4, 10, 26, 4));

        JPanel links = new JPanel(new GridLayout(0, 1, 0, 6));
        links.setOpaque(false);
        addNavigation(links, "Dashboard", "dashboard");
        addNavigation(links, "Incidents", "incidents");
        addNavigation(links, "Traffic monitoring", "monitoring");
        addNavigation(links, "Reports", "reports");
        if (user.canManageUsers()) {
            addNavigation(links, "User management", "users");
            addNavigation(links, "Locations", "locations");
            addNavigation(links, "Activity logs", "activity");
        }

        JLabel footer = new JLabel("<html>Desktop monitoring<br>Database-backed records</html>");
        footer.setForeground(new java.awt.Color(190, 202, 220));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 4));
        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(links, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavigation(JPanel links, String label, String card) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setForeground(java.awt.Color.WHITE);
        button.setBackground(UiStyle.NAVY);
        button.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 8));
        button.setFocusPainted(false);
        button.addActionListener(event -> showPage(card, label));
        links.add(button);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(java.awt.Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyle.BORDER),
                BorderFactory.createEmptyBorder(14, 22, 14, 20)));

        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        pageTitle.setForeground(UiStyle.TEXT);
        JPanel account = new JPanel(new GridLayout(1, 2, 12, 0));
        account.setOpaque(false);
        JLabel identity = new JLabel(user.getFullName() + "  -  " + user.getRoleName());
        identity.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        identity.setForeground(UiStyle.MUTED);
        JButton logout = UiStyle.button("Log out", false);
        logout.addActionListener(event -> logout());
        account.add(identity);
        account.add(logout);

        header.add(pageTitle, BorderLayout.WEST);
        header.add(account, BorderLayout.EAST);
        return header;
    }

    private void showPage(String card, String title) {
        pageTitle.setText(title);
        cardLayout.show(content, card);
        for (java.awt.Component component : content.getComponents()) {
            if (component instanceof RefreshablePanel refreshable && component.isVisible()) {
                refreshable.refresh();
            }
        }
    }

    private void logout() {
        int answer = JOptionPane.showConfirmDialog(this, "Log out of the system?",
                "Confirm logout", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                activityLogService.record(user, "LOGOUT", "User signed out.");
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(this, "Logout could not be recorded.\n" + exception.getMessage(),
                        "Activity log", JOptionPane.ERROR_MESSAGE);
                return;
            }
            dispose();
            new LoginFrame(userService, incidentService, locationService, activityLogService).setVisible(true);
        }
    }
}
