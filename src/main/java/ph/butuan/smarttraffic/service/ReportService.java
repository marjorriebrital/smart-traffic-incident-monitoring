package ph.butuan.smarttraffic.service;

import ph.butuan.smarttraffic.model.ActivityLogRecord;
import ph.butuan.smarttraffic.model.ActivityLogSearchCriteria;
import ph.butuan.smarttraffic.model.Incident;
import ph.butuan.smarttraffic.model.IncidentSearchCriteria;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.enums.IncidentSeverity;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.model.enums.IncidentType;
import ph.butuan.smarttraffic.util.CsvExporter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ReportService {
    private final IncidentService incidentService;
    private final ActivityLogService activityLogService;

    public ReportService(IncidentService incidentService, ActivityLogService activityLogService) {
        if (incidentService == null || activityLogService == null) {
            throw new IllegalArgumentException("Incident and activity log services are required.");
        }
        this.incidentService = incidentService;
        this.activityLogService = activityLogService;
    }

    public Map<String, Long> incidentSummary(IncidentSearchCriteria criteria, SystemUser actor) {
        List<Incident> incidents = incidentService.searchIncidents(criteria, actor);
        Map<String, Long> summary = new LinkedHashMap<>();
        summary.put("Total incidents", (long) incidents.size());
        for (IncidentType type : IncidentType.values()) {
            summary.put(type.name(), incidents.stream().filter(i -> i.getType() == type).count());
        }
        for (IncidentStatus status : IncidentStatus.values()) {
            summary.put(status.name(), incidents.stream().filter(i -> i.getStatus() == status).count());
        }
        for (IncidentSeverity severity : IncidentSeverity.values()) {
            summary.put(severity.name() + " severity",
                    incidents.stream().filter(i -> i.getSeverity() == severity).count());
        }
        Set<Long> uniqueLocations = new HashSet<>();
        incidents.forEach(incident -> uniqueLocations.add(incident.getLocation().getId()));
        summary.put("Unique locations", (long) uniqueLocations.size());
        return summary;
    }

    public void exportIncidents(IncidentSearchCriteria criteria, SystemUser actor, Path destination)
            throws IOException {
        List<Incident> incidents = incidentService.searchIncidents(criteria, actor);
        List<List<String>> rows = new ArrayList<>();
        for (Incident incident : incidents) {
            rows.add(List.of(
                    Long.toString(incident.getId()),
                    incident.getType().name(),
                    incident.getLocation().getName(),
                    incident.getLocation().getBarangay(),
                    incident.getLocation().getStreetName(),
                    incident.getDescription(),
                    incident.getReportedBy().getUsername(),
                    incident.getReportedAt().toString(),
                    incident.getSeverity().name(),
                    incident.getStatus().name()));
        }
        CsvExporter.write(destination,
                List.of("Incident ID", "Type", "Location", "Barangay", "Street",
                        "Description", "Reported by", "Reported at", "Severity", "Status"),
                rows);
    }

    public void exportActivityLogs(ActivityLogSearchCriteria criteria, SystemUser actor, Path destination)
            throws IOException {
        List<ActivityLogRecord> records = activityLogService.search(criteria, actor);
        List<List<String>> rows = new ArrayList<>();
        for (ActivityLogRecord record : records) {
            rows.add(List.of(
                    Long.toString(record.getId()),
                    record.getUsername(),
                    record.getAction(),
                    record.getDescription(),
                    record.getOccurredAt().toString()));
        }
        CsvExporter.write(destination,
                List.of("Activity ID", "Username", "Action", "Description", "Timestamp"),
                rows);
    }
}
