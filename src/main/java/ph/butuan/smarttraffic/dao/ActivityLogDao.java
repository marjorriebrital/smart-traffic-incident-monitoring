package ph.butuan.smarttraffic.dao;

import ph.butuan.smarttraffic.model.ActivityLogRecord;
import ph.butuan.smarttraffic.model.ActivityLogSearchCriteria;

import java.util.List;

public interface ActivityLogDao {
    void record(Long userId, String username, String action, String description);

    List<ActivityLogRecord> search(ActivityLogSearchCriteria criteria);
}
