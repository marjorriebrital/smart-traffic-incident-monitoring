package ph.butuan.smarttraffic.dao;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import ph.butuan.smarttraffic.config.DatabaseConnection;
import ph.butuan.smarttraffic.model.AdminUser;
import ph.butuan.smarttraffic.model.Location;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.UserProfile;
import ph.butuan.smarttraffic.model.ActivityLogSearchCriteria;
import ph.butuan.smarttraffic.model.enums.UserRole;
import ph.butuan.smarttraffic.service.ActivityLogService;
import ph.butuan.smarttraffic.service.UserService;
import ph.butuan.smarttraffic.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationDataIntegrationTest {
    @Test
    void userAuthenticationAndLocationManagementWorkAgainstConfiguredMySql() throws Exception {
        Assumptions.assumeTrue(Boolean.getBoolean("smarttraffic.integration"),
                "Set -Dsmarttraffic.integration=true to run database integration tests.");

        String marker = "it-" + UUID.randomUUID();
        long adminId = 0;
        long officerId = 0;
        long locationId = 0;
        ActivityLogService activityLogService =
                new ActivityLogService(new JdbcActivityLogDao());
        char[] adminPassword = "integration-admin-password".toCharArray();
        char[] officerPassword = "integration-officer-password".toCharArray();
        try {
            UserDao userDao = new JdbcUserDao();
            UserProfile adminProfile = userDao.create(marker + "-admin", PasswordHasher.hash(adminPassword),
                    "Integration Test Administrator", UserRole.ADMINISTRATOR);
            adminId = adminProfile.getId();
            SystemUser admin = new AdminUser(adminId, adminProfile.getUsername(),
                    PasswordHasher.hash(adminPassword), adminProfile.getFullName(), true);

            UserService userService = new UserService(userDao, activityLogService);
            assertTrue(userService.authenticate(admin.getUsername(), adminPassword).isPresent());
            UserProfile officerProfile = userService.registerUser(marker + "-officer",
                    "Integration Test Officer", officerPassword, UserRole.TRAFFIC_OFFICER, admin);
            officerId = officerProfile.getId();
            long createdOfficerId = officerId;
            assertTrue(userService.authenticate(officerProfile.getUsername(), officerPassword).isPresent());

            userService.updateUser(officerId, "Updated Integration Officer",
                    UserRole.TRAFFIC_OFFICER, false, admin);
            assertFalse(userService.authenticate(officerProfile.getUsername(), officerPassword).isPresent());
            assertEquals("Updated Integration Officer",
                    userService.listUsers(admin).stream()
                            .filter(profile -> profile.getId() == createdOfficerId)
                            .findFirst().orElseThrow().getFullName());
            assertTrue(activityLogService.search(
                    new ActivityLogSearchCriteria(marker, "", null, null), admin).size() >= 3);

            LocationDao locationDao = new JdbcLocationDao();
            Location location = locationDao.create(new Location(0, marker,
                    "Integration Test Barangay", "Integration Test Road", "Temporary integration test location."));
            locationId = location.getId();
            long createdLocationId = locationId;
            location.setDescription("Updated temporary location.");
            locationDao.update(location);
            assertTrue(locationDao.findAll().stream()
                    .anyMatch(found -> found.getId() == createdLocationId
                            && found.getDescription().equals("Updated temporary location.")));
            locationDao.deleteById(locationId);
            assertFalse(locationDao.findAll().stream().anyMatch(found -> found.getId() == createdLocationId));
        } finally {
            deleteLogs(marker);
            deleteById("locations", "location_id", locationId);
            deleteById("users", "user_id", officerId);
            deleteById("users", "user_id", adminId);
            java.util.Arrays.fill(adminPassword, '\0');
            java.util.Arrays.fill(officerPassword, '\0');
        }
    }

    private static void deleteLogs(String usernamePrefix) throws SQLException, java.io.IOException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM activity_logs WHERE username LIKE ?")) {
            statement.setString(1, usernamePrefix + "%");
            statement.executeUpdate();
        }
    }

    private static void deleteById(String table, String column, long id) throws SQLException, java.io.IOException {
        if (id <= 0) {
            return;
        }
        String sql = "DELETE FROM " + table + " WHERE " + column + " = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }
}
