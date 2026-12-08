package ph.butuan.smarttraffic.dao;

import ph.butuan.smarttraffic.config.ConnectionProvider;
import ph.butuan.smarttraffic.config.DatabaseConnection;
import ph.butuan.smarttraffic.model.Location;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class JdbcLocationDao implements LocationDao {
    private final ConnectionProvider connectionProvider;

    public JdbcLocationDao() {
        this(DatabaseConnection::getConnection);
    }

    public JdbcLocationDao(ConnectionProvider connectionProvider) {
        if (connectionProvider == null) {
            throw new IllegalArgumentException("Connection provider is required.");
        }
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<Location> findAll() {
        String sql = "SELECT location_id, location_name, barangay, street_name, description "
                + "FROM locations ORDER BY barangay, location_name";
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Location> locations = new ArrayList<>();
            while (result.next()) {
                locations.add(mapLocation(result));
            }
            return locations;
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not load locations.", exception);
        }
    }

    @Override
    public Location create(Location location) {
        requireLocation(location);
        String sql = "INSERT INTO locations (location_name, barangay, street_name, description) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, location);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("MySQL did not return the new location ID.");
                }
                location.setId(keys.getLong(1));
                return location;
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not create location.", exception);
        }
    }

    @Override
    public void update(Location location) {
        requireLocation(location);
        if (location.getId() <= 0) {
            throw new IllegalArgumentException("Location ID must be positive before updating.");
        }
        String sql = "UPDATE locations SET location_name = ?, barangay = ?, street_name = ?, description = ? "
                + "WHERE location_id = ?";
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, location);
            statement.setLong(5, location.getId());
            if (statement.executeUpdate() == 0) {
                throw new DataAccessException("Location " + location.getId() + " was not found.");
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not update location " + location.getId() + ".", exception);
        }
    }

    @Override
    public void deleteById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Location ID must be positive.");
        }
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM locations WHERE location_id = ?")) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) {
                throw new DataAccessException("Location " + id + " was not found.");
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException(
                    "Could not delete location " + id + ". It may still be used by incidents.", exception);
        }
    }

    private static Location mapLocation(ResultSet result) throws SQLException {
        return new Location(result.getLong("location_id"), result.getString("location_name"),
                result.getString("barangay"), result.getString("street_name"), result.getString("description"));
    }

    private static void bind(PreparedStatement statement, Location location) throws SQLException {
        statement.setString(1, location.getName());
        statement.setString(2, location.getBarangay());
        statement.setString(3, location.getStreetName());
        statement.setString(4, location.getDescription());
    }

    private static void requireLocation(Location location) {
        if (location == null) {
            throw new IllegalArgumentException("Location is required.");
        }
    }
}
