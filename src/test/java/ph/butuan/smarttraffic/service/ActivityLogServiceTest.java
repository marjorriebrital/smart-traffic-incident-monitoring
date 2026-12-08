package ph.butuan.smarttraffic.service;

import org.junit.jupiter.api.Test;
import ph.butuan.smarttraffic.model.AdminUser;
import ph.butuan.smarttraffic.model.ActivityLogSearchCriteria;
import ph.butuan.smarttraffic.model.TrafficOfficer;
import ph.butuan.smarttraffic.support.InMemoryActivityLogDao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ActivityLogServiceTest {
    @Test
    void recordsActorAndRestrictsLogSearchToActiveAdministrators() {
        InMemoryActivityLogDao dao = new InMemoryActivityLogDao();
        ActivityLogService service = new ActivityLogService(dao);
        AdminUser admin = new AdminUser(1, "admin", "not-used", "System Admin", true);
        TrafficOfficer officer = new TrafficOfficer(2, "officer", "not-used", "Officer", true);

        service.record(admin, "LOGIN", "User signed in.");

        var records = service.search(ActivityLogSearchCriteria.all(), admin);
        assertEquals(1, records.size());
        assertEquals("admin", records.get(0).getUsername());
        assertEquals(admin.getId(), records.get(0).getUserId());
        assertThrows(SecurityException.class,
                () -> service.search(ActivityLogSearchCriteria.all(), officer));
    }
}
