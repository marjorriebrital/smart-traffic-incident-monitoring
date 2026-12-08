package ph.butuan.smarttraffic.service;

import ph.butuan.smarttraffic.dao.IncidentDao;
import ph.butuan.smarttraffic.model.Incident;
import ph.butuan.smarttraffic.model.IncidentSearchCriteria;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.enums.IncidentStatus;

import java.util.List;
import java.util.Optional;

public final class IncidentService {
    private final IncidentDao incidentDao;
    private final ActivityLogService activityLogService;

    public IncidentService(IncidentDao incidentDao, ActivityLogService activityLogService) {
        if (incidentDao == null || activityLogService == null) {
            throw new IllegalArgumentException("Incident DAO and activity log service are required.");
        }
        this.incidentDao = incidentDao;
        this.activityLogService = activityLogService;
    }

    public Incident createIncident(Incident incident, SystemUser actor) {
        requireActiveUser(actor);
        if (incident == null) {
            throw new IllegalArgumentException("Incident is required.");
        }
        if (incident.getReportedBy().getId() != actor.getId()) {
            throw new SecurityException("Users may only report incidents under their own account.");
        }
        Incident created = incidentDao.create(incident);
        activityLogService.record(actor, "INCIDENT_CREATED", "Created incident #" + created.getId() + ".");
        return created;
    }

    public Optional<Incident> findIncident(long id, SystemUser actor) {
        requireActiveUser(actor);
        if (id <= 0) {
            throw new IllegalArgumentException("Incident ID must be positive.");
        }
        return incidentDao.findById(id);
    }

    public List<Incident> searchIncidents(IncidentSearchCriteria criteria, SystemUser actor) {
        requireActiveUser(actor);
        if (criteria == null) {
            throw new IllegalArgumentException("Search criteria are required.");
        }
        return incidentDao.search(criteria);
    }

    public void updateIncident(Incident incident, SystemUser actor) {
        requireActiveUser(actor);
        requireAdministrator(actor, "Only administrators may edit incident details.");
        if (incident == null || incident.getId() <= 0) {
            throw new IllegalArgumentException("A saved incident is required for editing.");
        }
        incidentDao.update(incident);
        activityLogService.record(actor, "INCIDENT_UPDATED", "Updated incident #" + incident.getId() + ".");
    }

    public void updateStatus(long incidentId, IncidentStatus status, SystemUser actor) {
        requireActiveUser(actor);
        if (!actor.canUpdateIncidentStatus()) {
            throw new SecurityException("This user is not permitted to update incident status.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Incident status is required.");
        }
        Incident incident = incidentDao.findById(incidentId)
                .orElseThrow(() -> new IllegalArgumentException("Incident " + incidentId + " was not found."));
        if (!actor.canManageUsers() && incident.getReportedBy().getId() != actor.getId()) {
            throw new SecurityException("Traffic officers may update only incidents they reported.");
        }
        incident.setStatus(status, actor);
        incidentDao.update(incident);
        activityLogService.record(actor, "INCIDENT_STATUS_UPDATED",
                "Changed incident #" + incidentId + " status to " + status + ".");
    }

    public void deleteIncident(long incidentId, SystemUser actor) {
        requireActiveUser(actor);
        requireAdministrator(actor, "Only administrators may delete incidents.");
        if (incidentId <= 0) {
            throw new IllegalArgumentException("Incident ID must be positive.");
        }
        incidentDao.deleteById(incidentId);
        activityLogService.record(actor, "INCIDENT_DELETED", "Deleted incident #" + incidentId + ".");
    }

    private static void requireActiveUser(SystemUser actor) {
        if (actor == null || !actor.canAuthenticate()) {
            throw new SecurityException("An active authenticated user is required.");
        }
    }

    private static void requireAdministrator(SystemUser actor, String message) {
        if (!actor.canManageUsers()) {
            throw new SecurityException(message);
        }
    }
}
