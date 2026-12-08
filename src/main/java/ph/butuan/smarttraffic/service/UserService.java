package ph.butuan.smarttraffic.service;

import ph.butuan.smarttraffic.dao.UserDao;
import ph.butuan.smarttraffic.model.AdminUser;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.UserProfile;
import ph.butuan.smarttraffic.model.enums.UserRole;
import ph.butuan.smarttraffic.util.PasswordHasher;

import java.util.List;
import java.util.Optional;

public final class UserService {
    private static final int MIN_PASSWORD_LENGTH = 10;

    private final UserDao userDao;
    private final ActivityLogService activityLogService;

    public UserService(UserDao userDao, ActivityLogService activityLogService) {
        if (userDao == null || activityLogService == null) {
            throw new IllegalArgumentException("User DAO and activity log service are required.");
        }
        this.userDao = userDao;
        this.activityLogService = activityLogService;
    }

    public Optional<SystemUser> authenticate(String username, char[] password) {
        if (username == null || username.isBlank() || password == null || password.length == 0) {
            return Optional.empty();
        }
        Optional<SystemUser> result = userDao.findByUsername(username.trim());
        if (result.isEmpty()) {
            activityLogService.recordAuthentication(username, null, "LOGIN_FAILED", "Invalid sign-in attempt.");
            return Optional.empty();
        }
        SystemUser user = result.get();
        if (!user.canAuthenticate() || !PasswordHasher.verify(password, user.getPasswordHash())) {
            activityLogService.recordAuthentication(username, null, "LOGIN_FAILED", "Invalid sign-in attempt.");
            return Optional.empty();
        }
        activityLogService.record(user, "LOGIN", "User signed in.");
        return Optional.of(user);
    }

    public boolean requiresInitialSetup() {
        return userDao.countUsers() == 0;
    }

    public UserProfile createFirstAdministrator(String username, String fullName, char[] password) {
        if (userDao.countUsers() != 0) {
            throw new IllegalStateException("Initial administrator setup is available only before any accounts exist.");
        }
        validateAccount(username, fullName, password);
        UserProfile admin = userDao.create(username.trim(), PasswordHasher.hash(password), fullName.trim(),
                UserRole.ADMINISTRATOR);
        activityLogService.record(admin, "USER_REGISTERED", "Initial administrator account created.");
        return admin;
    }

    public UserProfile registerUser(String username, String fullName, char[] password,
                                    UserRole role, SystemUser actor) {
        requireAdministrator(actor);
        if (role == null) {
            throw new IllegalArgumentException("User role is required.");
        }
        validateAccount(username, fullName, password);
        UserProfile created = userDao.create(username.trim(), PasswordHasher.hash(password), fullName.trim(), role);
        activityLogService.record(actor, "USER_REGISTERED",
                "Registered user account \"" + created.getUsername() + "\".");
        return created;
    }

    public List<UserProfile> listUsers(SystemUser actor) {
        requireAdministrator(actor);
        return userDao.findAll();
    }

    public void updateUser(long id, String fullName, UserRole role, boolean active, SystemUser actor) {
        requireAdministrator(actor);
        if (id <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (role == null) {
            throw new IllegalArgumentException("User role is required.");
        }
        if (!active && id == actor.getId()) {
            throw new IllegalArgumentException("You cannot deactivate your own account.");
        }
        if (id == actor.getId() && role != UserRole.ADMINISTRATOR) {
            throw new IllegalArgumentException("You cannot remove your administrator role while signed in.");
        }
        Optional<UserProfile> existing = userDao.findAll().stream()
                .filter(user -> user.getId() == id)
                .findFirst();
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("User " + id + " was not found.");
        }
        if (existing.get().getRoleName().equals(UserRole.ADMINISTRATOR.name())
                && existing.get().isActive()
                && (role != UserRole.ADMINISTRATOR || !active)
                && userDao.countActiveAdministrators() <= 1) {
            throw new IllegalArgumentException("At least one active administrator account must remain.");
        }
        userDao.updateAccount(id, fullName.trim(), role, active);
        activityLogService.record(actor, active ? "USER_UPDATED" : "USER_DEACTIVATED",
                "Updated account #" + id + "; role=" + role + ", active=" + active + ".");
    }

    private void validateAccount(String username, String fullName, char[] password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (username.trim().length() > 50) {
            throw new IllegalArgumentException("Username cannot exceed 50 characters.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (fullName.trim().length() > 120) {
            throw new IllegalArgumentException("Full name cannot exceed 120 characters.");
        }
        if (password == null || password.length < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must contain at least 10 characters.");
        }
    }

    private void requireAdministrator(SystemUser actor) {
        if (!(actor instanceof AdminUser) || !actor.canAuthenticate()) {
            throw new SecurityException("An active administrator account is required.");
        }
    }
}
