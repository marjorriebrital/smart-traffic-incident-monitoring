package ph.butuan.smarttraffic.service;

import ph.butuan.smarttraffic.dao.ActivityLogDao;
import ph.butuan.smarttraffic.model.ActivityLogRecord;
import ph.butuan.smarttraffic.model.ActivityLogSearchCriteria;
import ph.butuan.smarttraffic.model.AdminUser;
import ph.butuan.smarttraffic.model.SystemUser;
import ph.butuan.smarttraffic.model.UserIdentity;

import java.util.List;

public final class ActivityLogService {
    private final ActivityLogDao activityLogDao;

    public ActivityLogService(ActivityLogDao activityLogDao) {
        if (activityLogDao == null) {
            throw new IllegalArgumentException("Activity log DAO is required.");
        }
        this.activityLogDao = activityLogDao;
    }

    public void record(UserIdentity actor, String action, String description) {
        String username = actor == null ? "SYSTEM" : actor.getUsername();
        Long userId = actor == null ? null : actor.getId();
        activityLogDao.record(userId, username, action, description);
    }

    public void recordAuthentication(String username, SystemUser actor, String action, String description) {
        if (username == null || username.isBlank()) {
            return;
        }
        activityLogDao.record(actor == null ? null : actor.getId(),
                actor == null ? username.trim() : actor.getUsername(), action, description);
    }

    public List<ActivityLogRecord> search(ActivityLogSearchCriteria criteria, SystemUser actor) {
        if (!(actor instanceof AdminUser) || !actor.canAuthenticate()) {
            throw new SecurityException("An active administrator account is required to view activity logs.");
        }
        if (criteria == null) {
            throw new IllegalArgumentException("Activity search criteria are required.");
        }
        return activityLogDao.search(criteria);
    }
}
