package ph.butuan.smarttraffic.dao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import ph.butuan.smarttraffic.config.DatabaseConnection;
import ph.butuan.smarttraffic.model.AccidentIncident;
import ph.butuan.smarttraffic.model.Incident;
import ph.butuan.smarttraffic.model.IncidentSearchCriteria;
import ph.butuan.smarttraffic.model.Location;
import ph.butuan.smarttraffic.model.TrafficOfficer;
import ph.butuan.smarttraffic.model.ActivityLogSearchCriteria;
import ph.butuan.smarttraffic.model.enums.IncidentSeverity;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.model.enums.IncidentType;
import ph.butuan.smarttraffic.service.ActivityLogService;
import ph.butuan.smarttraffic.service.IncidentService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcIncidentDaoIntegrationTest {
    @Test
    void incidentCrudAndSearchWorkAgainstConfiguredMySql() throws Exception {
        Assumptions.assumeTrue(Boolean.getBoolean("smarttraffic.integration"),
                "Set -Dsmarttraffic.integration=true to run database integration tests.");

        String marker = "dao-test-" + UUID.randomUUID();
        long userId = 0;
        long locationId = 0;
        long incidentId = 0;
        try {
            try (Connection connection = DatabaseConnection.getConnection()) {
                try (PreparedStatement userStatement = connection.prepareStatement(
                        "INSERT INTO users (username, password_hash, full_name, role) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    userStatement.setString(1, marker);
                    userStatement.setString(2, "integration-test-only");
                    userStatement.setString(3, "Integration Test Officer");
                    userStatement.setString(4, "TRAFFIC_OFFICER");
                    userStatement.executeUpdate();
                    try (ResultSet keys = userStatement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new DataAccessException("MySQL did not return the integration user ID.");
                        }
                        userId = keys.getLong(1);
                    }
                }
                try (PreparedStatement locationStatement = connection.prepareStatement(
                        "INSERT INTO locations (location_name, barangay, street_name, description) "
                                + "VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    locationStatement.setString(1, marker);
                    locationStatement.setString(2, "Integration Test Barangay");
                    locationStatement.setString(3, "Integration Test Road");
                    locationStatement.setString(4, "Temporary location for DAO integration testing.");
                    locationStatement.executeUpdate();
                    try (ResultSet keys = locationStatement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new DataAccessException("MySQL did not return the integration location ID.");
                        }
                        locationId = keys.getLong(1);
                    }
                }
            }

            Location location = new Location(locationId, marker, "Integration Test Barangay",
                    "Integration Test Road", "Temporary integration test location.");
            TrafficOfficer reporter = new TrafficOfficer(
                    userId, marker, "integration-test-only", "Integration Test Officer", true);
            Incident incident = new AccidentIncident(0, location, marker, reporter, LocalDateTime.now(),
                    IncidentSeverity.MODERATE, IncidentStatus.REPORTED);
            IncidentDao dao = new JdbcIncidentDao();
            ActivityLogService activityLogService =
                    new ActivityLogService(new JdbcActivityLogDao());
            IncidentService incidentService = new IncidentService(dao, activityLogService);

            incidentId = incidentService.createIncident(incident, reporter).getId();
            long createdIncidentId = incidentId;
            Incident loaded = dao.findById(incidentId).orElseThrow();
            assertEquals(IncidentType.ACCIDENT, loaded.getType());
            assertEquals(marker, loaded.getReportedBy().getUsername());

            IncidentSearchCriteria criteria = new IncidentSearchCriteria(
                    marker, IncidentType.ACCIDENT, IncidentStatus.REPORTED,
                    LocalDate.now(), LocalDate.now());
            assertTrue(dao.search(criteria).stream().anyMatch(found -> found.getId() == createdIncidentId));

            loaded.setDescription(marker + "-updated");
            loaded.setStatus(IncidentStatus.IN_PROGRESS);
            dao.update(loaded);
            Incident updated = dao.findById(incidentId).orElseThrow();
            assertEquals(marker + "-updated", updated.getDescription());
            assertEquals(IncidentStatus.IN_PROGRESS, updated.getStatus());

            incidentService.updateStatus(incidentId, IncidentStatus.RESOLVED, reporter);
            assertEquals(IncidentStatus.RESOLVED, dao.findById(incidentId).orElseThrow().getStatus());
            var logRecords = new JdbcActivityLogDao().search(
                    new ActivityLogSearchCriteria(marker, "", null, null));
            assertTrue(logRecords.stream().anyMatch(record -> record.getAction().equals("INCIDENT_CREATED")));
            assertTrue(logRecords.stream().anyMatch(record -> record.getAction().equals("INCIDENT_STATUS_UPDATED")));

            dao.deleteById(incidentId);
            assertFalse(dao.findById(incidentId).isPresent());
        } finally {
            cleanup(incidentId, locationId, userId, marker);
        }
    }

    private static void cleanup(long incidentId, long locationId, long userId, String username) throws Exception {
        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM activity_logs WHERE user_id = ? OR username = ?")) {
                if (userId > 0) {
                    statement.setLong(1, userId);
                } else {
                    statement.setNull(1, java.sql.Types.BIGINT);
                }
                statement.setString(2, username);
                statement.executeUpdate();
            }
            if (incidentId > 0) {
                deleteById(connection, "incidents", "incident_id", incidentId);
            }
            if (locationId > 0) {
                deleteById(connection, "locations", "location_id", locationId);
            }
            if (userId > 0) {
                deleteById(connection, "users", "user_id", userId);
            }
        }
    }

    private static void deleteById(Connection connection, String table, String column, long id)
            throws Exception {
        String sql = "DELETE FROM " + table + " WHERE " + column + " = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }
}
