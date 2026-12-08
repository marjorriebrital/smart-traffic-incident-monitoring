package ph.butuan.smarttraffic.model;

import ph.butuan.smarttraffic.model.enums.IncidentSeverity;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.model.enums.IncidentType;

import java.time.LocalDateTime;

public final class TrafficCongestionIncident extends Incident {
    public TrafficCongestionIncident(long id, Location location, String description, UserIdentity reportedBy,
                                     LocalDateTime reportedAt, IncidentSeverity severity, IncidentStatus status) {
        super(id, location, description, reportedBy, reportedAt, severity, status);
    }

    @Override
    public IncidentType getType() {
        return IncidentType.TRAFFIC_CONGESTION;
    }

    @Override
    public String getCategoryDescription() {
        return "Traffic congestion slowing movement through the area.";
    }
}
