package ph.butuan.smarttraffic.dao;

import ph.butuan.smarttraffic.config.ConnectionProvider;
import ph.butuan.smarttraffic.config.DatabaseConnection;
import ph.butuan.smarttraffic.model.AdminUser;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.TrafficOfficer;
import ph.butuan.smarttraffic.model.UserProfile;
import ph.butuan.smarttraffic.model.enums.UserRole;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcUserDao implements UserDao {
    private final ConnectionProvider connectionProvider;

    public JdbcUserDao() {
        this(DatabaseConnection::getConnection);
    }

    public JdbcUserDao(ConnectionProvider connectionProvider) {
        if (connectionProvider == null) {
            throw new IllegalArgumentException("Connection provider is required.");
        }
        this.connectionProvider = connectionProvider;
    }

    @Override
    public Optional<SystemUser> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT user_id, username, password_hash, full_name, role, is_active "
                + "FROM users WHERE username = ?";
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapUser(result)) : Optional.empty();
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not load user account.", exception);
        }
    }

    @Override
    public List<UserProfile> findAll() {
        String sql = "SELECT user_id, username, full_name, role, is_active "
                + "FROM users ORDER BY full_name, username";
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<UserProfile> users = new ArrayList<>();
            while (result.next()) {
                users.add(mapProfile(result));
            }
            return users;
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not load user accounts.", exception);
        }
    }

    @Override
    public long countUsers() {
        return count("SELECT COUNT(*) FROM users");
    }

    @Override
    public long countActiveAdministrators() {
        return count("SELECT COUNT(*) FROM users WHERE role = 'ADMINISTRATOR' AND is_active = TRUE");
    }

    @Override
    public UserProfile create(String username, String passwordHash, String fullName, UserRole role) {
        String sql = "INSERT INTO users (username, password_hash, full_name, role) VALUES (?, ?, ?, ?)";
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, fullName);
            statement.setString(4, role.name());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("MySQL did not return the new user ID.");
                }
                return new UserProfile(keys.getLong(1), username, fullName, role.name(), true);
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not create user account.", exception);
        }
    }

    @Override
    public void updateAccount(long id, String fullName, UserRole role, boolean active) {
        String sql = "UPDATE users SET full_name = ?, role = ?, is_active = ? WHERE user_id = ?";
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setString(2, role.name());
            statement.setBoolean(3, active);
            statement.setLong(4, id);
            if (statement.executeUpdate() == 0) {
                throw new DataAccessException("User " + id + " was not found.");
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not update user account " + id + ".", exception);
        }
    }

    private long count(String sql) {
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                throw new DataAccessException("MySQL returned no count result.");
            }
            return result.getLong(1);
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not count user accounts.", exception);
        }
    }

    private static SystemUser mapUser(ResultSet result) throws SQLException {
        return createUser(result.getLong("user_id"), result.getString("username"),
                result.getString("password_hash"), result.getString("full_name"),
                UserRole.valueOf(result.getString("role")), result.getBoolean("is_active"));
    }

    private static UserProfile mapProfile(ResultSet result) throws SQLException {
        return new UserProfile(result.getLong("user_id"), result.getString("username"),
                result.getString("full_name"), result.getString("role"),
                result.getBoolean("is_active"));
    }

    private static SystemUser createUser(long id, String username, String passwordHash,
                                         String fullName, UserRole role, boolean active) {
        return switch (role) {
            case ADMINISTRATOR -> new AdminUser(id, username, passwordHash, fullName, active);
            case TRAFFIC_OFFICER -> new TrafficOfficer(id, username, passwordHash, fullName, active);
        };
    }
}
