package ph.butuan.smarttraffic.ui;

import ph.butuan.smarttraffic.model.Incident;
import ph.butuan.smarttraffic.model.IncidentSearchCriteria;
import ph.butuan.smarttraffic.model.Location;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.enums.IncidentSeverity;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.model.enums.IncidentType;
import ph.butuan.smarttraffic.service.IncidentService;
import ph.butuan.smarttraffic.service.LocationService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

final class IncidentPanel extends JPanel implements RefreshablePanel {
    private final SystemUser user;
    private final IncidentService incidentService;
    private final LocationService locationService;
    private final boolean readOnly;
    private final JTextField searchField = new JTextField(16);
    private final JTextField fromDateField = new JTextField(10);
    private final JTextField toDateField = new JTextField(10);
    private final JComboBox<IncidentType> typeFilter = new JComboBox<>(
            new IncidentType[]{null, IncidentType.ACCIDENT, IncidentType.ROAD_OBSTRUCTION,
                    IncidentType.TRAFFIC_CONGESTION});
    private final JComboBox<IncidentStatus> statusFilter = new JComboBox<>(
            new IncidentStatus[]{null, IncidentStatus.REPORTED, IncidentStatus.IN_PROGRESS,
                    IncidentStatus.RESOLVED});
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Type", "Location", "Barangay", "Severity", "Status", "Reported at", "Reported by"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final List<Incident> displayedIncidents = new ArrayList<>();

    IncidentPanel(SystemUser user, IncidentService incidentService, LocationService locationService,
                  boolean readOnly) {
        super(new BorderLayout(0, 12));
        this.user = user;
        this.incidentService = incidentService;
        this.locationService = locationService;
        this.readOnly = readOnly;
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        buildInterface();
    }

    private void buildInterface() {
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setBackground(java.awt.Color.WHITE);
        UiStyle.styleField(searchField);
        UiStyle.styleField(fromDateField);
        UiStyle.styleField(toDateField);
        fromDateField.setToolTipText("Optional start date: yyyy-MM-dd");
        toDateField.setToolTipText("Optional end date: yyyy-MM-dd");
        filters.add(new JLabel("Search"));
        filters.add(searchField);
        filters.add(new JLabel("Type"));
        filters.add(typeFilter);
        filters.add(new JLabel("Status"));
        filters.add(statusFilter);
        filters.add(new JLabel("From"));
        filters.add(fromDateField);
        filters.add(new JLabel("To"));
        filters.add(toDateField);
        var searchButton = UiStyle.button("Apply filters", true);
        filters.add(searchButton);

        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        if (!readOnly) {
            var reportButton = UiStyle.button("Report incident", true);
            reportButton.addActionListener(event -> openIncidentDialog(null));
            actions.add(reportButton);
            if (user.canManageUsers()) {
                var editButton = UiStyle.button("Edit details", false);
                var deleteButton = UiStyle.button("Delete", false);
                editButton.addActionListener(event -> editSelected());
                deleteButton.addActionListener(event -> deleteSelected());
                actions.add(editButton);
                actions.add(deleteButton);
            }
            if (user.canUpdateIncidentStatus()) {
                var statusButton = UiStyle.button("Update status", false);
                statusButton.addActionListener(event -> updateSelectedStatus());
                actions.add(statusButton);
            }
        }

        searchButton.addActionListener(event -> refresh());
        searchField.addActionListener(event -> refresh());
        add(filters, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            LocalDate from = parseDate(fromDateField.getText());
            LocalDate to = parseDate(toDateField.getText());
            IncidentSearchCriteria criteria = new IncidentSearchCriteria(
                    searchField.getText(), (IncidentType) typeFilter.getSelectedItem(),
                    (IncidentStatus) statusFilter.getSelectedItem(), from, to);
            displayedIncidents.clear();
            displayedIncidents.addAll(incidentService.searchIncidents(criteria, user));
            tableModel.setRowCount(0);
            for (Incident incident : displayedIncidents) {
                tableModel.addRow(new Object[]{
                        incident.getId(), incident.getType(), incident.getLocation().getName(),
                        incident.getLocation().getBarangay(), incident.getSeverity(), incident.getStatus(),
                        incident.getReportedAt(), incident.getReportedBy().getUsername()
                });
            }
        } catch (RuntimeException exception) {
            showError("Incident records could not be loaded.", exception);
        }
    }

    private void openIncidentDialog(Incident original) {
        try {
            List<Location> locations = locationService.listLocations(user);
            if (locations.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Add a location before reporting an incident.",
                        "No locations available", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            IncidentDialog dialog = new IncidentDialog(this, locations, original, user);
            dialog.setVisible(true);
            Incident result = dialog.getResult();
            if (result != null) {
                if (original == null) {
                    incidentService.createIncident(result, user);
                } else {
                    incidentService.updateIncident(result, user);
                }
                refresh();
            }
        } catch (RuntimeException exception) {
            showError("Incident could not be saved.", exception);
        }
    }

    private void editSelected() {
        Incident selected = getSelectedIncident();
        if (selected != null) {
            openIncidentDialog(selected);
        }
    }

    private void deleteSelected() {
        Incident selected = getSelectedIncident();
        if (selected == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete incident #" + selected.getId() + "? This cannot be undone.",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                incidentService.deleteIncident(selected.getId(), user);
                refresh();
            } catch (RuntimeException exception) {
                showError("Incident could not be deleted.", exception);
            }
        }
    }

    private void updateSelectedStatus() {
        Incident selected = getSelectedIncident();
        if (selected == null) {
            return;
        }
        IncidentStatus next = (IncidentStatus) JOptionPane.showInputDialog(this,
                "Select the new status:", "Update incident status", JOptionPane.PLAIN_MESSAGE,
                null, IncidentStatus.values(), selected.getStatus());
        if (next != null) {
            try {
                incidentService.updateStatus(selected.getId(), next, user);
                refresh();
            } catch (RuntimeException exception) {
                showError("Incident status could not be updated.", exception);
            }
        }
    }

    private Incident getSelectedIncident() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select an incident first.",
                    "No incident selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int modelRow = table.convertRowIndexToModel(selectedRow);
        long id = ((Number) tableModel.getValueAt(modelRow, 0)).longValue();
        return displayedIncidents.stream().filter(incident -> incident.getId() == id).findFirst().orElse(null);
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

    private void showError(String message, RuntimeException exception) {
        JOptionPane.showMessageDialog(this,
                message + "\n" + exception.getMessage(), "Incident management", JOptionPane.ERROR_MESSAGE);
    }
}

final class IncidentDialog extends JDialog {
    private final SystemUser actor;
    private final Incident original;
    private final JComboBox<IncidentType> type = new JComboBox<>(IncidentType.values());
    private final JComboBox<Location> location;
    private final JComboBox<IncidentSeverity> severity = new JComboBox<>(IncidentSeverity.values());
    private final JComboBox<IncidentStatus> status = new JComboBox<>(IncidentStatus.values());
    private final JTextArea description = new JTextArea(5, 28);
    private Incident result;

    IncidentDialog(java.awt.Component parent, List<Location> locations, Incident original, SystemUser actor) {
        super(javax.swing.SwingUtilities.getWindowAncestor(parent),
                original == null ? "Report incident" : "Edit incident",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        this.original = original;
        this.actor = actor;
        this.location = new JComboBox<>(locations.toArray(Location[]::new));
        buildInterface();
    }

    Incident getResult() {
        return result;
    }

    private void buildInterface() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 10));
        fields.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        fields.add(new JLabel("Incident type"));
        fields.add(type);
        fields.add(new JLabel("Location"));
        fields.add(location);
        fields.add(new JLabel("Severity"));
        fields.add(severity);
        fields.add(new JLabel("Status"));
        fields.add(status);
        fields.add(new JLabel("Description"));
        fields.add(new JScrollPane(description));
        if (original == null) {
            status.setSelectedItem(IncidentStatus.REPORTED);
            status.setEnabled(false);
        } else {
            type.setSelectedItem(original.getType());
            location.setSelectedItem(original.getLocation());
            severity.setSelectedItem(original.getSeverity());
            status.setSelectedItem(original.getStatus());
            description.setText(original.getDescription());
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        var cancel = UiStyle.button("Cancel", false);
        var save = UiStyle.button("Save", true);
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> saveIncident());
        buttons.add(cancel);
        buttons.add(save);

        add(fields, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private void saveIncident() {
        try {
            IncidentType selectedType = (IncidentType) type.getSelectedItem();
            Location selectedLocation = (Location) location.getSelectedItem();
            IncidentSeverity selectedSeverity = (IncidentSeverity) severity.getSelectedItem();
            IncidentStatus selectedStatus = (IncidentStatus) status.getSelectedItem();
            long id = original == null ? 0 : original.getId();
            var reporter = original == null ? actor : original.getReportedBy();
            LocalDateTime reportedAt = original == null ? LocalDateTime.now() : original.getReportedAt();
            String text = description.getText();
            result = switch (selectedType) {
                case ACCIDENT -> new ph.butuan.smarttraffic.model.AccidentIncident(
                        id, selectedLocation, text, reporter, reportedAt, selectedSeverity, selectedStatus);
                case ROAD_OBSTRUCTION -> new ph.butuan.smarttraffic.model.RoadObstructionIncident(
                        id, selectedLocation, text, reporter, reportedAt, selectedSeverity, selectedStatus);
                case TRAFFIC_CONGESTION -> new ph.butuan.smarttraffic.model.TrafficCongestionIncident(
                        id, selectedLocation, text, reporter, reportedAt, selectedSeverity, selectedStatus);
            };
            dispose();
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Check incident details", JOptionPane.WARNING_MESSAGE);
        }
    }
}
