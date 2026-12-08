package ph.butuan.smarttraffic.service;

import org.junit.jupiter.api.Test;
import ph.butuan.smarttraffic.dao.UserDao;
import ph.butuan.smarttraffic.support.InMemoryActivityLogDao;
import ph.butuan.smarttraffic.model.AdminUser;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.TrafficOfficer;
import ph.butuan.smarttraffic.model.UserProfile;
import ph.butuan.smarttraffic.model.enums.UserRole;
import ph.butuan.smarttraffic.util.PasswordHasher;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceTest {
    @Test
    void authenticationChecksHashAndInactiveStatus() {
        InMemoryUserDao dao = new InMemoryUserDao();
        char[] password = "strong-example-password".toCharArray();
        dao.users.add(new TrafficOfficer(1, "officer", PasswordHasher.hash(password), "Officer", true));
        dao.users.add(new TrafficOfficer(2, "inactive", PasswordHasher.hash(password), "Inactive", false));
        UserService service = new UserService(dao,
                new ActivityLogService(new InMemoryActivityLogDao()));

        assertTrue(service.authenticate("officer", password).isPresent());
        assertTrue(service.authenticate("officer", "wrong-password".toCharArray()).isEmpty());
        assertTrue(service.authenticate("inactive", password).isEmpty());
        assertTrue(service.authenticate("", password).isEmpty());
    }

    @Test
    void firstAdministratorIsAvailableOnlyForAnEmptyDatabase() {
        InMemoryUserDao emptyDao = new InMemoryUserDao();
        UserService setupService = new UserService(emptyDao,
                new ActivityLogService(new InMemoryActivityLogDao()));

        assertTrue(setupService.requiresInitialSetup());
        UserProfile admin = setupService.createFirstAdministrator(
                "admin", "System Admin", "strong-example-password".toCharArray());
        assertEquals(UserRole.ADMINISTRATOR.name(), admin.getRoleName());
        assertFalse(setupService.requiresInitialSetup());
        assertThrows(IllegalStateException.class, () -> setupService.createFirstAdministrator(
                "second", "Another Admin", "strong-example-password".toCharArray()));
    }

    @Test
    void administratorPermissionsAndPasswordRequirementsAreEnforced() {
        InMemoryUserDao dao = new InMemoryUserDao();
        AdminUser admin = new AdminUser(1, "admin", "stored-hash", "System Admin", true);
        TrafficOfficer officer = new TrafficOfficer(2, "officer", "stored-hash", "Officer", true);
        dao.users.add(admin);
        UserService service = new UserService(dao,
                new ActivityLogService(new InMemoryActivityLogDao()));

        assertThrows(SecurityException.class, () -> service.registerUser(
                "new-officer", "New Officer", "long-enough-password".toCharArray(),
                UserRole.TRAFFIC_OFFICER, officer));
        assertThrows(IllegalArgumentException.class, () -> service.registerUser(
                "new-officer", "New Officer", "short".toCharArray(),
                UserRole.TRAFFIC_OFFICER, admin));
        assertThrows(IllegalArgumentException.class, () -> service.updateUser(
                admin.getId(), admin.getFullName(), UserRole.TRAFFIC_OFFICER, true, admin));

        UserProfile created = service.registerUser(
                "new-officer", "New Officer", "long-enough-password".toCharArray(),
                UserRole.TRAFFIC_OFFICER, admin);
        assertEquals(UserRole.TRAFFIC_OFFICER.name(), created.getRoleName());
    }

    private static final class InMemoryUserDao implements UserDao {
        private final List<SystemUser> users = new ArrayList<>();

        @Override
        public Optional<SystemUser> findByUsername(String username) {
            return users.stream().filter(user -> user.getUsername().equals(username)).findFirst();
        }

        @Override
        public List<UserProfile> findAll() {
            return users.stream().map(user -> new UserProfile(user.getId(), user.getUsername(),
                    user.getFullName(), user.getRoleName(), user.isActive())).toList();
        }

        @Override
        public long countUsers() {
            return users.size();
        }

        @Override
        public long countActiveAdministrators() {
            return users.stream().filter(SystemUser::isActive)
                    .filter(user -> UserRole.ADMINISTRATOR.name().equals(user.getRoleName()))
                    .count();
        }

        @Override
        public UserProfile create(String username, String passwordHash, String fullName, UserRole role) {
            SystemUser user = switch (role) {
                case ADMINISTRATOR -> new AdminUser(users.size() + 1, username, passwordHash, fullName, true);
                case TRAFFIC_OFFICER ->
                        new TrafficOfficer(users.size() + 1, username, passwordHash, fullName, true);
            };
            users.add(user);
            return new UserProfile(user.getId(), user.getUsername(), user.getFullName(),
                    user.getRoleName(), user.isActive());
        }

        @Override
        public void updateAccount(long id, String fullName, UserRole role, boolean active) {
            throw new UnsupportedOperationException();
        }
    }
}
