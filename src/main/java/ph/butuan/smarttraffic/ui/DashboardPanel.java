package ph.butuan.smarttraffic.ui;

import ph.butuan.smarttraffic.model.Incident;
import ph.butuan.smarttraffic.model.IncidentSearchCriteria;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.model.enums.IncidentType;
import ph.butuan.smarttraffic.service.IncidentService;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

final class DashboardPanel extends JPanel implements RefreshablePanel {
    private final SystemUser user;
    private final IncidentService incidentService;
    private final Map<String, JLabel> values = new java.util.HashMap<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Type", "Location", "Severity", "Status", "Reported"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable recentTable = new JTable(tableModel);
    private final DistributionChart chart = new DistributionChart();

    DashboardPanel(SystemUser user, IncidentService incidentService) {
        super(new BorderLayout(0, 16));
        this.user = user;
        this.incidentService = incidentService;
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel cards = new JPanel(new GridLayout(0, 3, 12, 12));
        cards.setOpaque(false);
        for (String key : List.of("Total incidents", "Accidents", "Obstructions",
                "Congestion", "Reported", "In progress", "Resolved")) {
            cards.add(createCard(key));
        }
        recentTable.setRowHeight(27);
        recentTable.setFillsViewportHeight(true);

        JPanel lower = new JPanel(new GridLayout(1, 2, 14, 0));
        lower.setOpaque(false);
        lower.add(wrap("Incident distribution", chart));
        lower.add(wrap("Recent incidents", new JScrollPane(recentTable)));

        add(cards, BorderLayout.NORTH);
        add(lower, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            List<Incident> incidents = incidentService.searchIncidents(IncidentSearchCriteria.all(), user);
            long accidents = incidents.stream().filter(i -> i.getType() == IncidentType.ACCIDENT).count();
            long obstructions = incidents.stream().filter(i -> i.getType() == IncidentType.ROAD_OBSTRUCTION).count();
            long congestion = incidents.stream().filter(i -> i.getType() == IncidentType.TRAFFIC_CONGESTION).count();
            long reported = incidents.stream().filter(i -> i.getStatus() == IncidentStatus.REPORTED).count();
            long inProgress = incidents.stream().filter(i -> i.getStatus() == IncidentStatus.IN_PROGRESS).count();
            long resolved = incidents.stream().filter(i -> i.getStatus() == IncidentStatus.RESOLVED).count();
            setValue("Total incidents", incidents.size());
            setValue("Accidents", accidents);
            setValue("Obstructions", obstructions);
            setValue("Congestion", congestion);
            setValue("Reported", reported);
            setValue("In progress", inProgress);
            setValue("Resolved", resolved);
            chart.setValues(Map.of("Accidents", (int) accidents, "Obstructions", (int) obstructions,
                    "Congestion", (int) congestion));

            tableModel.setRowCount(0);
            incidents.stream().limit(8).forEach(incident -> tableModel.addRow(new Object[]{
                    incident.getId(), incident.getType(), incident.getLocation().getName(),
                    incident.getSeverity(), incident.getStatus(), incident.getReportedAt()
            }));
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, "Dashboard data could not be loaded.\n" + exception.getMessage(),
                    "Dashboard", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyle.BORDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel caption = new JLabel(title);
        caption.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        caption.setForeground(UiStyle.MUTED);
        JLabel value = new JLabel("0");
        value.setFont(new Font("Segoe UI", Font.BOLD, 26));
        value.setForeground(UiStyle.NAVY);
        values.put(title, value);
        card.add(caption, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel wrap(String title, java.awt.Component component) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyle.BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(heading, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private void setValue(String name, long value) {
        values.get(name).setText(Long.toString(value));
    }
}

final class DistributionChart extends JPanel {
    private Map<String, Integer> values = Map.of();

    DistributionChart() {
        setBackground(Color.WHITE);
        setPreferredSize(new java.awt.Dimension(320, 250));
    }

    void setValues(Map<String, Integer> values) {
        this.values = Map.copyOf(values);
        repaint();
    }

    @Override
    protected void paintComponent(java.awt.Graphics graphics) {
        super.paintComponent(graphics);
        java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
        try {
            int max = Math.max(1, values.values().stream().mapToInt(Integer::intValue).max().orElse(1));
            int row = 38;
            int y = 24;
            for (Map.Entry<String, Integer> entry : values.entrySet()) {
                int width = Math.max(2, (getWidth() - 150) * entry.getValue() / max);
                g.setColor(UiStyle.NAVY);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g.drawString(entry.getKey(), 8, y + 15);
                g.setColor(UiStyle.BLUE);
                g.fillRoundRect(112, y, width, 22, 8, 8);
                g.setColor(UiStyle.TEXT);
                g.drawString(Integer.toString(entry.getValue()), 118 + width, y + 16);
                y += row;
            }
        } finally {
            g.dispose();
        }
    }
}
