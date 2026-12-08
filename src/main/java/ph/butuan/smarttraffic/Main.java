package ph.butuan.smarttraffic;

import ph.butuan.smarttraffic.dao.JdbcIncidentDao;
import ph.butuan.smarttraffic.dao.JdbcActivityLogDao;
import ph.butuan.smarttraffic.dao.JdbcLocationDao;
import ph.butuan.smarttraffic.dao.JdbcUserDao;
import ph.butuan.smarttraffic.service.ActivityLogService;
import ph.butuan.smarttraffic.service.IncidentService;
import ph.butuan.smarttraffic.service.LocationService;
import ph.butuan.smarttraffic.service.UserService;
import ph.butuan.smarttraffic.ui.LoginFrame;

import javax.swing.SwingUtilities;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ActivityLogService activityLogService = new ActivityLogService(new JdbcActivityLogDao());
            UserService userService = new UserService(new JdbcUserDao(), activityLogService);
            IncidentService incidentService = new IncidentService(new JdbcIncidentDao(), activityLogService);
            LocationService locationService = new LocationService(new JdbcLocationDao(), activityLogService);
            new LoginFrame(userService, incidentService, locationService, activityLogService).setVisible(true);
        });
    }
}
