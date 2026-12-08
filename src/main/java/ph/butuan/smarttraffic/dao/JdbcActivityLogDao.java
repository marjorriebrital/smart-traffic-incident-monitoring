package ph.butuan.smarttraffic.dao;

import ph.butuan.smarttraffic.config.ConnectionProvider;
import ph.butuan.smarttraffic.config.DatabaseConnection;
import ph.butuan.smarttraffic.model.ActivityLogRecord;
import ph.butuan.smarttraffic.model.ActivityLogSearchCriteria;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public final class JdbcActivityLogDao implements ActivityLogDao {
    private final ConnectionProvider connectionProvider;

    public JdbcActivityLogDao() {
        this(DatabaseConnection::getConnection);
    }

    public JdbcActivityLogDao(ConnectionProvider connectionProvider) {
        if (connectionProvider == null) {
            throw new IllegalArgumentException("Connection provider is required.");
        }
        this.connectionProvider = connectionProvider;
    }

    @Override
    public void record(Long userId, String username, String action, String description) {
        if (username == null || username.isBlank() || action == null || action.isBlank()
                || description == null || description.isBlank()) {
            throw new IllegalArgumentException("Activity username, action, and description are required.");
        }
        String sql = "INSERT INTO activity_logs (user_id, username, action, description) VALUES (?, ?, ?, ?)";
        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (userId == null) {
                statement.setNull(1, java.sql.Types.BIGINT);
            } else {
                statement.setLong(1, userId);
            }
            statement.setString(2, username.trim());
            statement.setString(3, action.trim());
            statement.setString(4, description.trim());
            statement.executeUpdate();
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not write activity log.", exception);
        }
    }

    @Override
    public List<ActivityLogRecord> search(ActivityLogSearchCriteria criteria) {
        if (criteria == null) {
            throw new IllegalArgumentException("Activity search criteria are required.");
        }
        StringBuilder sql = new StringBuilder(
                "SELECT activity_log_id, user_id, username, action, description, occurred_at "
                        + "FROM activity_logs WHERE 1 = 1");
        List<Object> parameters = new ArrayList<>();
        if (!criteria.getSearchText().isBlank()) {
            sql.append(" AND (username LIKE ? OR action LIKE ? OR description LIKE ?)");
            String pattern = "%" + criteria.getSearchText() + "%";
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }
        if (!criteria.getAction().isBlank()) {
            sql.append(" AND action = ?");
            parameters.add(criteria.getAction());
        }
        if (criteria.getFromDate() != null) {
            sql.append(" AND occurred_at >= ?");
            parameters.add(Timestamp.valueOf(criteria.getFromDate().atStartOfDay()));
        }
        if (criteria.getToDate() != null) {
            sql.append(" AND occurred_at < ?");
            parameters.add(Timestamp.valueOf(criteria.getToDate().plusDays(1).atStartOfDay()));
        }
        sql.append(" ORDER BY occurred_at DESC, activity_log_id DESC");

        try (Connection connection = connectionProvider.open();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int index = 0; index < parameters.size(); index++) {
                statement.setObject(index + 1, parameters.get(index));
            }
            try (ResultSet result = statement.executeQuery()) {
                List<ActivityLogRecord> records = new ArrayList<>();
                while (result.next()) {
                    long rawUserId = result.getLong("user_id");
                    Long userId = result.wasNull() ? null : rawUserId;
                    records.add(new ActivityLogRecord(result.getLong("activity_log_id"), userId,
                            result.getString("username"), result.getString("action"),
                            result.getString("description"), result.getTimestamp("occurred_at").toLocalDateTime()));
                }
                return records;
            }
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Could not search activity logs.", exception);
        }
    }
}
