package ph.butuan.smarttraffic.support;

import ph.butuan.smarttraffic.dao.ActivityLogDao;
import ph.butuan.smarttraffic.model.ActivityLogRecord;
import ph.butuan.smarttraffic.model.ActivityLogSearchCriteria;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class InMemoryActivityLogDao implements ActivityLogDao {
    private final List<ActivityLogRecord> records = new ArrayList<>();

    @Override
    public void record(Long userId, String username, String action, String description) {
        records.add(new ActivityLogRecord(records.size() + 1L, userId, username,
                action, description, LocalDateTime.now()));
    }

    @Override
    public List<ActivityLogRecord> search(ActivityLogSearchCriteria criteria) {
        return List.copyOf(records);
    }
}
