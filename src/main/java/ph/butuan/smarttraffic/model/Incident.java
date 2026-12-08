package ph.butuan.smarttraffic.model;

import ph.butuan.smarttraffic.model.enums.IncidentSeverity;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.model.enums.IncidentType;
import ph.butuan.smarttraffic.model.interfaces.Reportable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Incident implements Reportable {
    private long id;
    private Location location;
    private String description;
    private final UserIdentity reportedBy;
    private final LocalDateTime reportedAt;
    private IncidentSeverity severity;
    private IncidentStatus status;
    private final List<ActivityLog> activityLogs = new ArrayList<>();

    protected Incident(long id, Location location, String description, UserIdentity reportedBy,
                       LocalDateTime reportedAt, IncidentSeverity severity, IncidentStatus status) {
        setId(id);
        setLocation(location);
        setDescription(description);
        if (reportedBy == null) {
            throw new IllegalArgumentException("Reporting user is required.");
        }
        if (reportedAt == null) {
            throw new IllegalArgumentException("Report date and time are required.");
        }
        this.reportedBy = reportedBy;
        this.reportedAt = reportedAt;
        setSeverity(severity);
        setStatus(status);
    }

    public abstract IncidentType getType();

    public abstract String getCategoryDescription();

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("Incident ID cannot be negative.");
        }
        this.id = id;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        if (location == null) {
            throw new IllegalArgumentException("Incident location is required.");
        }
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = requireText(description, "Incident description");
    }

    public UserIdentity getReportedBy() {
        return reportedBy;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public IncidentSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(IncidentSeverity severity) {
        if (severity == null) {
            throw new IllegalArgumentException("Incident severity is required.");
        }
        this.severity = severity;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Incident status is required.");
        }
        this.status = status;
    }

    public void setStatus(IncidentStatus status, UserIdentity changedBy) {
        setStatus(status);
        addActivityLog(changedBy, "STATUS_UPDATED", "Incident status changed to " + status + ".");
    }

    public List<ActivityLog> getActivityLogs() {
        return Collections.unmodifiableList(activityLogs);
    }

    public void addActivityLog(ActivityLog activityLog) {
        if (activityLog == null) {
            throw new IllegalArgumentException("Activity log is required.");
        }
        activityLogs.add(activityLog);
    }

    public void addActivityLog(UserIdentity actor, String action, String description) {
        addActivityLog(new ActivityLog(actor, action, description));
    }

    @Override
    public String toReportLine() {
        return String.format("%d | %s | %s | %s | %s | %s",
                id, getType(), status, severity, location.getName(), description);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
