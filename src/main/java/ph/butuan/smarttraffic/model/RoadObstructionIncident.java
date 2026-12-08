package ph.butuan.smarttraffic.model;

import ph.butuan.smarttraffic.model.enums.IncidentSeverity;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.model.enums.IncidentType;

import java.time.LocalDateTime;

public final class RoadObstructionIncident extends Incident {
    public RoadObstructionIncident(long id, Location location, String description, UserIdentity reportedBy,
                                   LocalDateTime reportedAt, IncidentSeverity severity, IncidentStatus status) {
        super(id, location, description, reportedBy, reportedAt, severity, status);
    }

    @Override
    public IncidentType getType() {
        return IncidentType.ROAD_OBSTRUCTION;
    }

    @Override
    public String getCategoryDescription() {
        return "Road obstruction affecting access or traffic flow.";
    }
}
