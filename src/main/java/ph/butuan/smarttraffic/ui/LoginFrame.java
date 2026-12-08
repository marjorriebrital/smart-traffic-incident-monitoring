package ph.butuan.smarttraffic.ui;

import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.service.ActivityLogService;
import ph.butuan.smarttraffic.service.IncidentService;
import ph.butuan.smarttraffic.service.LocationService;
import ph.butuan.smarttraffic.service.UserService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Arrays;

public final class LoginFrame extends JFrame {
    private final UserService userService;
    private final IncidentService incidentService;
    private final LocationService locationService;
    private final ActivityLogService activityLogService;
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JCheckBox showPassword = new JCheckBox("Show password");
    private final JButton setupButton = UiStyle.button("Create first administrator", false);

    public LoginFrame(UserService userService, IncidentService incidentService, LocationService locationService,
                      ActivityLogService activityLogService) {
        super("Smart Traffic - Sign in");
        this.userService = userService;
        this.incidentService = incidentService;
        this.locationService = locationService;
        this.activityLogService = activityLogService;
        buildInterface();
        refreshSetupButton();
    }

    private void buildInterface() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(440, 470));
        setSize(480, 520);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel header = new JPanel(new GridLayout(0, 1, 0, 8));
        header.setOpaque(false);
        JLabel title = new JLabel("Smart Traffic", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UiStyle.NAVY);
        JLabel subtitle = new JLabel("Road Incident Monitoring System", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(UiStyle.MUTED);
        header.add(title);
        header.add(subtitle);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 9));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(24, 0, 18, 0));
        usernameField.setName("username");
        passwordField.setName("password");
        UiStyle.styleField(usernameField);
        UiStyle.styleField(passwordField);
        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        form.add(showPassword);
        JButton loginButton = UiStyle.button("Sign in", true);
        form.add(loginButton);

        JPanel footer = new JPanel(new GridLayout(0, 1, 0, 8));
        footer.setOpaque(false);
        setupButton.setVisible(false);
        footer.add(setupButton);
        JLabel notice = new JLabel("For authorized traffic monitoring personnel.", SwingConstants.CENTER);
        notice.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        notice.setForeground(UiStyle.MUTED);
        footer.add(notice);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        loginButton.addActionListener(event -> signIn());
        passwordField.addActionListener(event -> signIn());
        showPassword.addActionListener(event ->
                passwordField.setEchoChar(showPassword.isSelected() ? (char) 0 : '\u2022'));
        setupButton.addActionListener(event -> createFirstAdministrator());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent event) {
                usernameField.requestFocusInWindow();
            }
        });
    }

    private void refreshSetupButton() {
        try {
            setupButton.setVisible(userService.requiresInitialSetup());
        } catch (RuntimeException exception) {
            showError("Could not connect to the database. Check your MySQL settings and try again.", exception);
        }
    }

    private void signIn() {
        char[] password = passwordField.getPassword();
        try {
            SystemUser user = userService.authenticate(usernameField.getText(), password).orElse(null);
            if (user == null) {
                passwordField.setText("");
                JOptionPane.showMessageDialog(this, "Username or password is incorrect.",
                        "Sign-in failed", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dispose();
            new MainFrame(user, userService, incidentService, locationService, activityLogService).setVisible(true);
        } catch (RuntimeException exception) {
            showError("Sign-in could not be completed.", exception);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void createFirstAdministrator() {
        JTextField username = new JTextField();
        JTextField fullName = new JTextField();
        JPasswordField password = new JPasswordField();
        JPasswordField confirmation = new JPasswordField();
        Object[] fields = {
                "Username", username,
                "Full name", fullName,
                "Password (at least 10 characters)", password,
                "Confirm password", confirmation
        };
        int choice = JOptionPane.showConfirmDialog(this, fields,
                "Initial administrator setup", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        char[] secret = password.getPassword();
        char[] confirmed = confirmation.getPassword();
        try {
            if (!Arrays.equals(secret, confirmed)) {
                throw new IllegalArgumentException("The passwords do not match.");
            }
            userService.createFirstAdministrator(username.getText(), fullName.getText(), secret);
            JOptionPane.showMessageDialog(this, "Administrator account created. You can now sign in.",
                    "Setup complete", JOptionPane.INFORMATION_MESSAGE);
            refreshSetupButton();
        } catch (RuntimeException exception) {
            showError("Administrator account could not be created.", exception);
        } finally {
            Arrays.fill(secret, '\0');
            Arrays.fill(confirmed, '\0');
            password.setText("");
            confirmation.setText("");
        }
    }

    private void showError(String message, RuntimeException exception) {
        String details = exception.getMessage();
        JOptionPane.showMessageDialog(this, message + (details == null ? "" : "\n" + details),
                "Smart Traffic", JOptionPane.ERROR_MESSAGE);
    }
}
