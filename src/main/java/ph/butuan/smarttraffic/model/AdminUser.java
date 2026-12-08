package ph.butuan.smarttraffic.model;

public final class AdminUser extends SystemUser {
    public AdminUser(long id, String username, String passwordHash, String fullName, boolean active) {
        super(id, username, passwordHash, fullName, active);
    }

    @Override
    public boolean canManageUsers() {
        return true;
    }

    @Override
    public boolean canDeleteIncidents() {
        return true;
    }

    @Override
    public boolean canUpdateIncidentStatus() {
        return true;
    }

    @Override
    public String getRoleName() {
        return "ADMINISTRATOR";
    }
}
