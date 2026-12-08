package ph.butuan.smarttraffic.model;

import org.junit.jupiter.api.Test;
import ph.butuan.smarttraffic.model.enums.IncidentSeverity;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.model.enums.IncidentType;
import ph.butuan.smarttraffic.model.interfaces.Reportable;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncidentModelTest {
    private final AdminUser admin = new AdminUser(1, "admin", "hashed-password", "System Admin", true);
    private final Location location = new Location(1, "Demo location", "Barangay 26",
            "J.C. Aquino Avenue", "Test location");

    @Test
    void incidentSubclassesExposeDifferentTypesAndReportPolymorphically() {
        List<Reportable> incidents = List.of(
                new AccidentIncident(1, location, "Vehicle collision", admin, LocalDateTime.now(),
                        IncidentSeverity.HIGH, IncidentStatus.REPORTED),
                new RoadObstructionIncident(2, location, "Fallen tree", admin, LocalDateTime.now(),
                        IncidentSeverity.MODERATE, IncidentStatus.IN_PROGRESS),
                new TrafficCongestionIncident(3, location, "Slow traffic", admin, LocalDateTime.now(),
                        IncidentSeverity.LOW, IncidentStatus.RESOLVED));

        assertEquals(IncidentType.ACCIDENT, ((Incident) incidents.get(0)).getType());
        assertEquals(IncidentType.ROAD_OBSTRUCTION, ((Incident) incidents.get(1)).getType());
        assertEquals(IncidentType.TRAFFIC_CONGESTION, ((Incident) incidents.get(2)).getType());
        assertTrue(incidents.get(0).toReportLine().contains("ACCIDENT"));
        assertTrue(incidents.get(1).toReportLine().contains("IN_PROGRESS"));
    }

    @Test
    void statusUpdateOverloadAddsAnActivityRecordAndExposesReadOnlyHistory() {
        Incident incident = new AccidentIncident(0, location, "Vehicle collision", admin,
                LocalDateTime.now(), IncidentSeverity.HIGH, IncidentStatus.REPORTED);

        incident.setStatus(IncidentStatus.IN_PROGRESS, admin);

        assertEquals(IncidentStatus.IN_PROGRESS, incident.getStatus());
        assertEquals(1, incident.getActivityLogs().size());
        assertEquals("STATUS_UPDATED", incident.getActivityLogs().get(0).getAction());
        assertThrows(UnsupportedOperationException.class,
                () -> incident.getActivityLogs().clear());
    }

    @Test
    void incidentRejectsMissingRequiredData() {
        assertThrows(IllegalArgumentException.class,
                () -> new AccidentIncident(0, location, " ", admin, LocalDateTime.now(),
                        IncidentSeverity.HIGH, IncidentStatus.REPORTED));
        assertThrows(IllegalArgumentException.class,
                () -> new AccidentIncident(0, null, "Vehicle collision", admin, LocalDateTime.now(),
                        IncidentSeverity.HIGH, IncidentStatus.REPORTED));
    }

    @Test
    void rolesProvideDifferentPermissionsAndInactiveUsersCannotAuthenticate() {
        TrafficOfficer officer = new TrafficOfficer(2, "officer", "hashed-password", "Traffic Officer", true);
        TrafficOfficer inactiveOfficer = new TrafficOfficer(3, "inactive", "hashed-password",
                "Inactive Officer", false);

        assertTrue(admin.canManageUsers());
        assertTrue(admin.canDeleteIncidents());
        assertFalse(officer.canManageUsers());
        assertFalse(officer.canDeleteIncidents());
        assertTrue(officer.canUpdateIncidentStatus());
        assertTrue(officer.canAuthenticate());
        assertFalse(inactiveOfficer.canAuthenticate());
    }
}
