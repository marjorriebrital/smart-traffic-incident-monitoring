package ph.butuan.smarttraffic.service;

import org.junit.jupiter.api.Test;
import ph.butuan.smarttraffic.dao.IncidentDao;
import ph.butuan.smarttraffic.service.ActivityLogService;
import ph.butuan.smarttraffic.support.InMemoryActivityLogDao;
import ph.butuan.smarttraffic.model.AccidentIncident;
import ph.butuan.smarttraffic.model.Incident;
import ph.butuan.smarttraffic.model.IncidentSearchCriteria;
import ph.butuan.smarttraffic.model.Location;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.TrafficOfficer;
import ph.butuan.smarttraffic.model.AdminUser;
import ph.butuan.smarttraffic.model.enums.IncidentSeverity;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncidentServiceTest {
    private final Location location = new Location(4, "Demo location", "Barangay 26",
            "J.C. Aquino Avenue", "Test location");
    private final TrafficOfficer reporter = new TrafficOfficer(
            7, "officer", "hashed-password", "Traffic Officer", true);
    private final TrafficOfficer otherOfficer = new TrafficOfficer(
            8, "other", "hashed-password", "Other Officer", true);
    private final AdminUser admin = new AdminUser(
            9, "admin", "hashed-password", "System Admin", true);
    private final InMemoryIncidentDao dao = new InMemoryIncidentDao();
    private final IncidentService service = new IncidentService(
            dao, new ActivityLogService(new InMemoryActivityLogDao()));

    @Test
    void trafficOfficerCanUpdateOwnIncidentStatusAndAuditIsAddedToModel() {
        Incident incident = incident(11, reporter);
        dao.incidents.add(incident);

        service.updateStatus(11, IncidentStatus.IN_PROGRESS, reporter);

        assertEquals(IncidentStatus.IN_PROGRESS, incident.getStatus());
        assertEquals(1, incident.getActivityLogs().size());
        assertTrue(dao.updated);
    }

    @Test
    void trafficOfficerCannotChangeAnotherUsersIncidentOrDeleteIncidents() {
        dao.incidents.add(incident(12, reporter));

        assertThrows(SecurityException.class,
                () -> service.updateStatus(12, IncidentStatus.RESOLVED, otherOfficer));
        assertThrows(SecurityException.class, () -> service.deleteIncident(12, adminInactive()));
    }

    @Test
    void onlyAdministratorCanEditIncidentDetailsOrDelete() {
        Incident incident = incident(13, reporter);
        dao.incidents.add(incident);

        assertThrows(SecurityException.class, () -> service.updateIncident(incident, reporter));
        assertThrows(SecurityException.class, () -> service.deleteIncident(13, reporter));

        service.updateIncident(incident, admin);
        service.deleteIncident(13, admin);

        assertTrue(dao.updated);
        assertFalse(dao.incidents.contains(incident));
    }

    @Test
    void incidentCannotBeReportedOnBehalfOfAnotherUser() {
        assertThrows(SecurityException.class,
                () -> service.createIncident(incident(0, reporter), otherOfficer));

        Incident created = service.createIncident(incident(0, reporter), reporter);
        assertEquals(1, created.getId());
    }

    @Test
    void searchRequiresAnActiveUserAndCriteria() {
        assertThrows(SecurityException.class,
                () -> service.searchIncidents(IncidentSearchCriteria.all(), adminInactive()));
        assertThrows(IllegalArgumentException.class,
                () -> service.searchIncidents(null, admin));
    }

    private Incident incident(long id, SystemUser reportedBy) {
        return new AccidentIncident(id, location, "Vehicle collision", reportedBy, LocalDateTime.now(),
                IncidentSeverity.HIGH, IncidentStatus.REPORTED);
    }

    private AdminUser adminInactive() {
        return new AdminUser(10, "inactive-admin", "hashed-password", "Inactive Admin", false);
    }

    private static final class InMemoryIncidentDao implements IncidentDao {
        private final List<Incident> incidents = new ArrayList<>();
        private boolean updated;

        @Override
        public Incident create(Incident incident) {
            incident.setId(incidents.size() + 1L);
            incidents.add(incident);
            return incident;
        }

        @Override
        public Optional<Incident> findById(long id) {
            return incidents.stream().filter(incident -> incident.getId() == id).findFirst();
        }

        @Override
        public List<Incident> search(IncidentSearchCriteria criteria) {
            return List.copyOf(incidents);
        }

        @Override
        public void update(Incident incident) {
            updated = true;
        }

        @Override
        public void deleteById(long id) {
            incidents.removeIf(incident -> incident.getId() == id);
        }
    }
}
