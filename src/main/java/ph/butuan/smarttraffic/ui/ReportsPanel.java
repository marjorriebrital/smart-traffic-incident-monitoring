package ph.butuan.smarttraffic.ui;

import ph.butuan.smarttraffic.model.IncidentSearchCriteria;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

final class ReportsPanel extends JPanel implements RefreshablePanel {
    private final SystemUser user;
    private final ReportService reportService;
    private final JTextField fromDate = new JTextField(10);
    private final JTextField toDate = new JTextField(10);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Summary", "Count"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    ReportsPanel(SystemUser user, ReportService reportService) {
        super(new BorderLayout(0, 12));
        this.user = user;
        this.reportService = reportService;
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        fromDate.setToolTipText("Optional start date: yyyy-MM-dd");
        toDate.setToolTipText("Optional end date: yyyy-MM-dd");
        UiStyle.styleField(fromDate);
        UiStyle.styleField(toDate);
        JButton apply = UiStyle.button("Apply date range", true);
        JButton print = UiStyle.button("Print report", false);
        JButton export = UiStyle.button("Export CSV", false);
        apply.addActionListener(event -> refresh());
        print.addActionListener(event -> {
            try {
                table.print();
            } catch (java.awt.print.PrinterException exception) {
                JOptionPane.showMessageDialog(this, "Report could not be printed.\n" + exception.getMessage(),
                        "Print report", JOptionPane.ERROR_MESSAGE);
            }
        });
        export.addActionListener(event -> exportCsv());
        buttons.add(new javax.swing.JLabel("From"));
        buttons.add(fromDate);
        buttons.add(new javax.swing.JLabel("To"));
        buttons.add(toDate);
        buttons.add(apply);
        buttons.add(print);
        buttons.add(export);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            Map<String, Long> summary = reportService.incidentSummary(criteria(), user);
            model.setRowCount(0);
            summary.forEach((name, count) -> model.addRow(new Object[]{display(name), count}));
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, "Report data could not be loaded.\n" + exception.getMessage(),
                    "Reports", JOptionPane.ERROR_MESSAGE);
        }
    }

    private IncidentSearchCriteria criteria() {
        return new IncidentSearchCriteria("", null, null,
                parseDate(fromDate.getText()), parseDate(toDate.getText()));
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export incident report to CSV");
        chooser.setSelectedFile(new java.io.File("incident-report.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                reportService.exportIncidents(criteria(), user, chooser.getSelectedFile().toPath());
                JOptionPane.showMessageDialog(this, "Incident CSV exported successfully.",
                        "Export complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException | RuntimeException exception) {
                JOptionPane.showMessageDialog(this, "Incident CSV could not be exported.\n"
                                + exception.getMessage(),
                        "Reports", JOptionPane.ERROR_MESSAGE);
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

    private static String display(String value) {
        return value.replace('_', ' ').toLowerCase(java.util.Locale.ROOT);
    }
}
