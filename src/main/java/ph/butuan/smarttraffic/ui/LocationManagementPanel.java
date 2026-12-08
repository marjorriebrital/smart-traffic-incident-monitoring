package ph.butuan.smarttraffic.ui;

import ph.butuan.smarttraffic.model.Location;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.service.LocationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import java.util.List;

final class LocationManagementPanel extends JPanel implements RefreshablePanel {
    private final SystemUser actor;
    private final LocationService locationService;
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Location", "Barangay", "Street / Road", "Description"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private List<Location> locations = List.of();

    LocationManagementPanel(SystemUser actor, LocationService locationService) {
        super(new BorderLayout(0, 12));
        this.actor = actor;
        this.locationService = locationService;
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        table.setRowHeight(27);
        table.setFillsViewportHeight(true);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton add = UiStyle.button("Add location", true);
        JButton edit = UiStyle.button("Edit selected", false);
        JButton delete = UiStyle.button("Delete", false);
        add.addActionListener(event -> openDialog(null));
        edit.addActionListener(event -> editSelected());
        delete.addActionListener(event -> deleteSelected());
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            locations = locationService.listLocations(actor);
            model.setRowCount(0);
            for (Location location : locations) {
                model.addRow(new Object[]{location.getId(), location.getName(), location.getBarangay(),
                        location.getStreetName(), location.getDescription()});
            }
        } catch (RuntimeException exception) {
            showError("Locations could not be loaded.", exception);
        }
    }

    private void editSelected() {
        Location selected = selectedLocation();
        if (selected != null) {
            openDialog(selected);
        }
    }

    private Location selectedLocation() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a location first.",
                    "No location selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        long id = ((Number) model.getValueAt(table.convertRowIndexToModel(row), 0)).longValue();
        return locations.stream().filter(location -> location.getId() == id).findFirst().orElse(null);
    }

    private void openDialog(Location existing) {
        LocationDialog dialog = new LocationDialog(this, existing);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            try {
                if (existing == null) {
                    locationService.createLocation(dialog.buildLocation(), actor);
                } else {
                    Location updated = dialog.buildLocation();
                    updated.setId(existing.getId());
                    locationService.updateLocation(updated, actor);
                }
                refresh();
            } catch (RuntimeException exception) {
                showError("Location could not be saved.", exception);
            }
        }
    }

    private void deleteSelected() {
        Location selected = selectedLocation();
        if (selected == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete location \"" + selected.getName() + "\"?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                locationService.deleteLocation(selected.getId(), actor);
                refresh();
            } catch (RuntimeException exception) {
                showError("Location could not be deleted.", exception);
            }
        }
    }

    private void showError(String message, RuntimeException exception) {
        JOptionPane.showMessageDialog(this, message + "\n" + exception.getMessage(),
                "Location management", JOptionPane.ERROR_MESSAGE);
    }
}

final class LocationDialog extends JDialog {
    private final JTextField name = new JTextField();
    private final JTextField barangay = new JTextField();
    private final JTextField street = new JTextField();
    private final JTextArea description = new JTextArea(4, 24);
    private boolean saved;

    LocationDialog(java.awt.Component parent, Location existing) {
        super(javax.swing.SwingUtilities.getWindowAncestor(parent),
                existing == null ? "Add location" : "Edit location",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        if (existing != null) {
            name.setText(existing.getName());
            barangay.setText(existing.getBarangay());
            street.setText(existing.getStreetName());
            description.setText(existing.getDescription());
        }
        buildInterface();
    }

    boolean isSaved() {
        return saved;
    }

    Location buildLocation() {
        return new Location(0, name.getText(), barangay.getText(), street.getText(), description.getText());
    }

    private void buildInterface() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 10));
        fields.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        fields.add(new JLabel("Location name"));
        fields.add(name);
        fields.add(new JLabel("Barangay"));
        fields.add(barangay);
        fields.add(new JLabel("Street or road"));
        fields.add(street);
        fields.add(new JLabel("Description"));
        fields.add(new JScrollPane(description));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancel = UiStyle.button("Cancel", false);
        JButton save = UiStyle.button("Save", true);
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> {
            try {
                buildLocation();
                saved = true;
                dispose();
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage(),
                        "Location details", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttons.add(cancel);
        buttons.add(save);
        add(fields, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(getOwner());
    }
}
