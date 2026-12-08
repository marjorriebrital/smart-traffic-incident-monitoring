package ph.butuan.smarttraffic.ui;

import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.UserProfile;
import ph.butuan.smarttraffic.model.enums.UserRole;
import ph.butuan.smarttraffic.service.UserService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.List;

final class UserManagementPanel extends JPanel implements RefreshablePanel {
    private final SystemUser actor;
    private final UserService userService;
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Username", "Full name", "Role", "Active"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private List<UserProfile> users = List.of();

    UserManagementPanel(SystemUser actor, UserService userService) {
        super(new BorderLayout(0, 12));
        this.actor = actor;
        this.userService = userService;
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        table.setRowHeight(27);
        table.setFillsViewportHeight(true);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton add = UiStyle.button("Register user", true);
        JButton edit = UiStyle.button("Edit selected", false);
        add.addActionListener(event -> openDialog(null));
        edit.addActionListener(event -> editSelected());
        actions.add(add);
        actions.add(edit);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            users = userService.listUsers(actor);
            model.setRowCount(0);
            for (UserProfile user : users) {
                model.addRow(new Object[]{
                        user.getId(), user.getUsername(), user.getFullName(), user.getRoleName(), user.isActive()
                });
            }
        } catch (RuntimeException exception) {
            showError("User accounts could not be loaded.", exception);
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a user first.",
                    "No user selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        long id = ((Number) model.getValueAt(modelRow, 0)).longValue();
        users.stream().filter(user -> user.getId() == id).findFirst().ifPresent(this::openDialog);
    }

    private void openDialog(UserProfile existing) {
        UserDialog dialog = new UserDialog(this, existing);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            char[] password = dialog.getPassword();
            try {
                if (existing == null) {
                    userService.registerUser(dialog.getUsername(), dialog.getFullName(),
                            password, dialog.getRole(), actor);
                } else {
                    userService.updateUser(existing.getId(), dialog.getFullName(),
                            dialog.getRole(), dialog.isAccountActive(), actor);
                }
                refresh();
            } catch (RuntimeException exception) {
                showError("User account could not be saved.", exception);
            } finally {
                Arrays.fill(password, '\0');
                dialog.clearPassword();
            }
        }
    }

    private void showError(String message, RuntimeException exception) {
        JOptionPane.showMessageDialog(this, message + "\n" + exception.getMessage(),
                "User management", JOptionPane.ERROR_MESSAGE);
    }
}

final class UserDialog extends JDialog {
    private final UserProfile existing;
    private final JTextField username = new JTextField();
    private final JTextField fullName = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JComboBox<UserRole> role = new JComboBox<>(UserRole.values());
    private final JCheckBox active = new JCheckBox("Account active");
    private boolean saved;

    UserDialog(java.awt.Component parent, UserProfile existing) {
        super(javax.swing.SwingUtilities.getWindowAncestor(parent),
                existing == null ? "Register user" : "Edit user",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        this.existing = existing;
        buildInterface();
    }

    boolean isSaved() {
        return saved;
    }

    String getUsername() {
        return username.getText();
    }

    String getFullName() {
        return fullName.getText();
    }

    char[] getPassword() {
        return password.getPassword();
    }

    UserRole getRole() {
        return (UserRole) role.getSelectedItem();
    }

    boolean isAccountActive() {
        return active.isSelected();
    }

    void clearPassword() {
        password.setText("");
    }

    private void buildInterface() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 10));
        fields.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        fields.add(new JLabel("Username"));
        fields.add(username);
        fields.add(new JLabel("Full name"));
        fields.add(fullName);
        if (existing == null) {
            fields.add(new JLabel("Password (at least 10 characters)"));
            fields.add(password);
        }
        fields.add(new JLabel("Role"));
        fields.add(role);
        fields.add(new JLabel("Status"));
        fields.add(active);

        if (existing == null) {
            active.setSelected(true);
        } else {
            username.setText(existing.getUsername());
            username.setEditable(false);
            fullName.setText(existing.getFullName());
            role.setSelectedItem(UserRole.valueOf(existing.getRoleName()));
            active.setSelected(existing.isActive());
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancel = UiStyle.button("Cancel", false);
        JButton save = UiStyle.button("Save", true);
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> {
            if (username.getText().isBlank() || fullName.getText().isBlank()
                    || (existing == null && password.getPassword().length == 0)) {
                JOptionPane.showMessageDialog(this, "Complete all required fields.",
                        "User details", JOptionPane.WARNING_MESSAGE);
                return;
            }
            saved = true;
            dispose();
        });
        buttons.add(cancel);
        buttons.add(save);
        add(fields, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(getOwner());
    }
}
