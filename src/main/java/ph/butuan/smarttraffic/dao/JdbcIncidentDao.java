package ph.butuan.smarttraffic.dao;

import ph.butuan.smarttraffic.config.ConnectionProvider;
import ph.butuan.smarttraffic.config.DatabaseConnection;
import ph.butuan.smarttraffic.model.AccidentIncident;
import ph.butuan.smarttraffic.model.Incident;
import ph.butuan.smarttraffic.model.IncidentSearchCriteria;
import ph.butuan.smarttraffic.model.Location;
import ph.butuan.smarttraffic.model.RoadObstructionIncident;
import ph.butuan.smarttraffic.model.TrafficCongestionIncident;
import ph.butuan.smarttraffic.model.UserProfile;
import ph.butuan.smarttraffic.model.enums.IncidentSeverity;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.model.enums.IncidentType;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcIncidentDao implements IncidentDao {
    private static final String SELECT_COLUMNS = """
            SELECT i.incident_id, i.incident_type, i.description, i.reported_at,
                   i.severity, i.status,
                   l.location_id, l.location_name, l.barangay, l.street_name, l.description AS location_description,
                   u.user_id AS reporter_id, u.username AS reporter_username,
                   u.full_name AS reporter_full_name, u.role AS reporter_role
            FROM incidents i
            JOIN locations l ON l.location_id = i.location_id
            JOIN users u ON u.user_id = i.reported_by_user_id
            """;

    private final ConnectionProvider connectionProvider;

    public JdbcIncidentDao() {
        this(DatabaseConnection::getConnection);
    }

    public JdbcIncidentDao(ConnectionProvider connectionProvider) {
        if (connectionProvider == null) {
            throw new IllegalArgumentException("Connection provider is required.");
        }
        this.connectionProvider = connectionProvider;
    }

    @Override
    public Incident create(Incident incident) {
        requireIncident(incident);
        String sql = """
                INSERT INTO incidents
                    (incident_type, location_id, description, reported_by_user_id, reported_at, severity, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindIncident(statement, incident);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("MySQL did not return the new incident ID.");
                }
                incident.setId(keys.getLong(1));
                return incident;
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not create incident.", exception);
        }
    }

    @Override
    public Optional<Incident> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Incident ID must be positive.");
        }
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " WHERE i.incident_id = ?")) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapIncident(result)) : Optional.empty();
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not load incident " + id + ".", exception);
        }
    }

    @Override
    public List<Incident> search(IncidentSearchCriteria criteria) {
        if (criteria == null) {
            throw new IllegalArgumentException("Search criteria are required.");
        }
        StringBuilder sql = new StringBuilder(SELECT_COLUMNS).append(" WHERE 1 = 1");
        List<Object> parameters = new ArrayList<>();

        if (!criteria.getSearchText().isBlank()) {
            sql.append(" AND (i.description LIKE ? OR l.location_name LIKE ? OR l.barangay LIKE ?")
                    .append(" OR u.username LIKE ? OR u.full_name LIKE ?)");
            String pattern = "%" + criteria.getSearchText() + "%";
            for (int index = 0; index < 5; index++) {
                parameters.add(pattern);
            }
        }
        if (criteria.getType() != null) {
            sql.append(" AND i.incident_type = ?");
            parameters.add(criteria.getType().name());
        }
        if (criteria.getStatus() != null) {
            sql.append(" AND i.status = ?");
            parameters.add(criteria.getStatus().name());
        }
        if (criteria.getFromDate() != null) {
            sql.append(" AND i.reported_at >= ?");
            parameters.add(Timestamp.valueOf(criteria.getFromDate().atStartOfDay()));
        }
        if (criteria.getToDate() != null) {
            sql.append(" AND i.reported_at < ?");
            parameters.add(Timestamp.valueOf(criteria.getToDate().plusDays(1).atStartOfDay()));
        }
        sql.append(" ORDER BY i.reported_at DESC, i.incident_id DESC");

        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int index = 0; index < parameters.size(); index++) {
                statement.setObject(index + 1, parameters.get(index));
            }
            try (ResultSet result = statement.executeQuery()) {
                List<Incident> incidents = new ArrayList<>();
                while (result.next()) {
                    incidents.add(mapIncident(result));
                }
                return incidents;
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not search incidents.", exception);
        }
    }

    @Override
    public void update(Incident incident) {
        requireIncident(incident);
        if (incident.getId() <= 0) {
            throw new IllegalArgumentException("Incident ID must be positive before updating.");
        }
        String sql = """
                UPDATE incidents
                SET incident_type = ?, location_id = ?, description = ?, reported_by_user_id = ?,
                    reported_at = ?, severity = ?, status = ?
                WHERE incident_id = ?
                """;
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindIncident(statement, incident);
            statement.setLong(8, incident.getId());
            if (statement.executeUpdate() == 0) {
                throw new DataAccessException("Incident " + incident.getId() + " was not found.");
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not update incident " + incident.getId() + ".", exception);
        }
    }

    @Override
    public void deleteById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Incident ID must be positive.");
        }
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM incidents WHERE incident_id = ?")) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) {
                throw new DataAccessException("Incident " + id + " was not found.");
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not delete incident " + id + ".", exception);
        }
    }

    private static void bindIncident(PreparedStatement statement, Incident incident) throws SQLException {
        statement.setString(1, incident.getType().name());
        statement.setLong(2, incident.getLocation().getId());
        statement.setString(3, incident.getDescription());
        statement.setLong(4, incident.getReportedBy().getId());
        statement.setTimestamp(5, Timestamp.valueOf(incident.getReportedAt()));
        statement.setString(6, incident.getSeverity().name());
        statement.setString(7, incident.getStatus().name());
    }

    private static Incident mapIncident(ResultSet result) throws SQLException {
        Location location = new Location(
                result.getLong("location_id"),
                result.getString("location_name"),
                result.getString("barangay"),
                result.getString("street_name"),
                result.getString("location_description"));
        UserProfile reporter = new UserProfile(
                result.getLong("reporter_id"),
                result.getString("reporter_username"),
                result.getString("reporter_full_name"),
                result.getString("reporter_role"));
        long id = result.getLong("incident_id");
        String description = result.getString("description");
        var reportedAt = result.getTimestamp("reported_at").toLocalDateTime();
        IncidentSeverity severity = IncidentSeverity.valueOf(result.getString("severity"));
        IncidentStatus status = IncidentStatus.valueOf(result.getString("status"));
        IncidentType type = IncidentType.valueOf(result.getString("incident_type"));

        return switch (type) {
            case ACCIDENT -> new AccidentIncident(id, location, description, reporter, reportedAt, severity, status);
            case ROAD_OBSTRUCTION ->
                    new RoadObstructionIncident(id, location, description, reporter, reportedAt, severity, status);
            case TRAFFIC_CONGESTION ->
                    new TrafficCongestionIncident(id, location, description, reporter, reportedAt, severity, status);
        };
    }

    private static void requireIncident(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident is required.");
        }
    }
}
