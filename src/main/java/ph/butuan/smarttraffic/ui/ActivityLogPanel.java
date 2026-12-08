package ph.butuan.smarttraffic.ui;

import ph.butuan.smarttraffic.model.ActivityLogRecord;
import ph.butuan.smarttraffic.model.ActivityLogSearchCriteria;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.service.ActivityLogService;
import ph.butuan.smarttraffic.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

final class ActivityLogPanel extends JPanel implements RefreshablePanel {
    private static final String[] ACTIONS = {
            "", "LOGIN", "LOGIN_FAILED", "LOGOUT", "INCIDENT_CREATED", "INCIDENT_UPDATED",
            "INCIDENT_STATUS_UPDATED", "INCIDENT_DELETED", "USER_REGISTERED",
            "USER_UPDATED", "USER_DEACTIVATED", "LOCATION_CREATED", "LOCATION_UPDATED", "LOCATION_DELETED"
    };

    private final SystemUser actor;
    private final ActivityLogService activityLogService;
    private final ReportService reportService;
    private final JTextField search = new JTextField(15);
    private final JTextField from = new JTextField(10);
    private final JTextField to = new JTextField(10);
    private final JComboBox<String> action = new JComboBox<>(ACTIONS);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Timestamp", "Username", "Action", "Description"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    ActivityLogPanel(SystemUser actor, ActivityLogService activityLogService, ReportService reportService) {
        super(new BorderLayout(0, 12));
        this.actor = actor;
        this.activityLogService = activityLogService;
        this.reportService = reportService;
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        buildInterface();
    }

    private void buildInterface() {
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setBackground(Color.WHITE);
        UiStyle.styleField(search);
        UiStyle.styleField(from);
        UiStyle.styleField(to);
        from.setToolTipText("Optional start date: yyyy-MM-dd");
        to.setToolTipText("Optional end date: yyyy-MM-dd");
        filters.add(new JLabel("Search"));
        filters.add(search);
        filters.add(new JLabel("Action"));
        filters.add(action);
        filters.add(new JLabel("From"));
        filters.add(from);
        filters.add(new JLabel("To"));
        filters.add(to);
        var apply = UiStyle.button("Apply filters", true);
        var export = UiStyle.button("Export CSV", false);
        apply.addActionListener(event -> refresh());
        export.addActionListener(event -> exportCsv());
        filters.add(apply);
        filters.add(export);
        search.addActionListener(event -> refresh());
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        add(filters, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            List<ActivityLogRecord> records = activityLogService.search(criteria(), actor);
            model.setRowCount(0);
            for (ActivityLogRecord record : records) {
                model.addRow(new Object[]{record.getId(), record.getOccurredAt(),
                        record.getUsername(), record.getAction(), record.getDescription()});
            }
        } catch (RuntimeException exception) {
            showError("Activity logs could not be loaded.", exception);
        }
    }

    private ActivityLogSearchCriteria criteria() {
        return new ActivityLogSearchCriteria(search.getText(),
                (String) action.getSelectedItem(), parseDate(from.getText()), parseDate(to.getText()));
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export activity logs to CSV");
        chooser.setSelectedFile(new java.io.File("activity-logs.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                reportService.exportActivityLogs(criteria(), actor, chooser.getSelectedFile().toPath());
                JOptionPane.showMessageDialog(this, "Activity log CSV exported successfully.",
                        "Export complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException | RuntimeException exception) {
                showError("Activity log CSV could not be exported.", exception);
            }
        }
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Enter dates using yyyy-MM-dd format.");
        }
    }

    private void showError(String message, Exception exception) {
        JOptionPane.showMessageDialog(this, message + "\n" + exception.getMessage(),
                "Activity logs", JOptionPane.ERROR_MESSAGE);
    }
}
