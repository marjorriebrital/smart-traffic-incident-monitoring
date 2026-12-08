package ph.butuan.smarttraffic.service;

import ph.butuan.smarttraffic.dao.LocationDao;
import ph.butuan.smarttraffic.model.Location;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.AdminUser;

import java.util.List;

public final class LocationService {
    private final LocationDao locationDao;
    private final ActivityLogService activityLogService;

    public LocationService(LocationDao locationDao, ActivityLogService activityLogService) {
        if (locationDao == null || activityLogService == null) {
            throw new IllegalArgumentException("Location DAO and activity log service are required.");
        }
        this.locationDao = locationDao;
        this.activityLogService = activityLogService;
    }

    public List<Location> listLocations(SystemUser actor) {
        requireActiveUser(actor);
        return locationDao.findAll();
    }

    public Location createLocation(Location location, SystemUser actor) {
        requireAdministrator(actor);
        Location created = locationDao.create(location);
        activityLogService.record(actor, "LOCATION_CREATED", "Created location #" + created.getId() + ".");
        return created;
    }

    public void updateLocation(Location location, SystemUser actor) {
        requireAdministrator(actor);
        if (location == null || location.getId() <= 0) {
            throw new IllegalArgumentException("A saved location is required for editing.");
        }
        locationDao.update(location);
        activityLogService.record(actor, "LOCATION_UPDATED", "Updated location #" + location.getId() + ".");
    }

    public void deleteLocation(long id, SystemUser actor) {
        requireAdministrator(actor);
        if (id <= 0) {
            throw new IllegalArgumentException("Location ID must be positive.");
        }
        locationDao.deleteById(id);
        activityLogService.record(actor, "LOCATION_DELETED", "Deleted location #" + id + ".");
    }

    private static void requireActiveUser(SystemUser actor) {
        if (actor == null || !actor.canAuthenticate()) {
            throw new SecurityException("An active authenticated user is required.");
        }
    }

    private static void requireAdministrator(SystemUser actor) {
        if (!(actor instanceof AdminUser) || !actor.canAuthenticate()) {
            throw new SecurityException("An active administrator account is required.");
        }
    }
}
