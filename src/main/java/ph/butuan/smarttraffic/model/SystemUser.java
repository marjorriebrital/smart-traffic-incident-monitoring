package ph.butuan.smarttraffic.model;

import ph.butuan.smarttraffic.model.interfaces.Authenticatable;

public abstract class SystemUser implements Authenticatable, UserIdentity {
    private long id;
    private String username;
    private String passwordHash;
    private String fullName;
    private boolean active;

    protected SystemUser(long id, String username, String passwordHash, String fullName, boolean active) {
        setId(id);
        setUsername(username);
        setPasswordHash(passwordHash);
        setFullName(fullName);
        this.active = active;
    }

    public abstract boolean canManageUsers();

    public abstract boolean canDeleteIncidents();

    public abstract boolean canUpdateIncidentStatus();

    public abstract String getRoleName();

    @Override
    public boolean canAuthenticate() {
        return active;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("User ID cannot be negative.");
        }
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = requireText(username, "Username");
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = requireText(passwordHash, "Password hash");
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = requireText(fullName, "Full name");
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
