package ph.butuan.smarttraffic.service;

import org.junit.jupiter.api.Test;
import ph.butuan.smarttraffic.dao.IncidentDao;
import ph.butuan.smarttraffic.model.AccidentIncident;
import ph.butuan.smarttraffic.model.Incident;
import ph.butuan.smarttraffic.model.IncidentSearchCriteria;
import ph.butuan.smarttraffic.model.Location;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.TrafficCongestionIncident;
import ph.butuan.smarttraffic.model.AdminUser;
import ph.butuan.smarttraffic.model.enums.IncidentSeverity;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.support.InMemoryActivityLogDao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportServiceTest {
    @Test
    void incidentSummaryUsesFilteredDatabaseRecordsAndCountsUniqueLocations() {
        AdminUser admin = new AdminUser(1, "admin", "hash", "Admin", true);
        Location location = new Location(4, "Main Avenue", "Barangay 26", "Main Avenue", "");
        List<Incident> incidents = List.of(
                new AccidentIncident(1, location, "Vehicle collision", admin, LocalDateTime.now(),
                        IncidentSeverity.HIGH, IncidentStatus.REPORTED),
                new TrafficCongestionIncident(2, location, "Slow traffic", admin, LocalDateTime.now(),
                        IncidentSeverity.MODERATE, IncidentStatus.RESOLVED));
        IncidentDao dao = new InMemoryIncidentDao(incidents);
        IncidentService incidentService = new IncidentService(
                dao, new ActivityLogService(new InMemoryActivityLogDao()));
        ReportService reportService = new ReportService(
                incidentService, new ActivityLogService(new InMemoryActivityLogDao()));

        Map<String, Long> summary = reportService.incidentSummary(IncidentSearchCriteria.all(), admin);

        assertEquals(2L, summary.get("Total incidents"));
        assertEquals(1L, summary.get("ACCIDENT"));
        assertEquals(1L, summary.get("TRAFFIC_CONGESTION"));
        assertEquals(1L, summary.get("Unique locations"));
    }

    private static final class InMemoryIncidentDao implements IncidentDao {
        private final List<Incident> incidents;

        private InMemoryIncidentDao(List<Incident> incidents) {
            this.incidents = incidents;
        }

        @Override
        public Incident create(Incident incident) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<Incident> findById(long id) {
            return incidents.stream().filter(incident -> incident.getId() == id).findFirst();
        }

        @Override
        public List<Incident> search(IncidentSearchCriteria criteria) {
            return incidents;
        }

        @Override
        public void update(Incident incident) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void deleteById(long id) {
            throw new UnsupportedOperationException();
        }
    }
}
