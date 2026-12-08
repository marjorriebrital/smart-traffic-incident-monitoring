package ph.butuan.smarttraffic.model;

public final class UserProfile implements UserIdentity {
    private final long id;
    private final String username;
    private final String fullName;
    private final String roleName;
    private final boolean active;

    public UserProfile(long id, String username, String fullName, String roleName) {
        this(id, username, fullName, roleName, true);
    }

    public UserProfile(long id, String username, String fullName, String roleName, boolean active) {
        if (id < 0) {
            throw new IllegalArgumentException("User ID cannot be negative.");
        }
        this.id = id;
        this.username = requireText(username, "Username");
        this.fullName = requireText(fullName, "Full name");
        this.roleName = requireText(roleName, "Role");
        this.active = active;
    }

    @Override
    public long getId() {
        return id;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getFullName() {
        return fullName;
    }

    @Override
    public String getRoleName() {
        return roleName;
    }

    public boolean isActive() {
        return active;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
