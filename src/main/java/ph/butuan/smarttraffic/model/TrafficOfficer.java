package ph.butuan.smarttraffic.model;

public final class TrafficOfficer extends SystemUser {
    public TrafficOfficer(long id, String username, String passwordHash, String fullName, boolean active) {
        super(id, username, passwordHash, fullName, active);
    }

    @Override
    public boolean canManageUsers() {
        return false;
    }

    @Override
    public boolean canDeleteIncidents() {
        return false;
    }

    @Override
    public boolean canUpdateIncidentStatus() {
        return true;
    }

    @Override
    public String getRoleName() {
        return "TRAFFIC_OFFICER";
    }
}
