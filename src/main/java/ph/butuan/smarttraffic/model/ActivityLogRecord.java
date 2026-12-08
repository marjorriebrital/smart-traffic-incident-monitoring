package ph.butuan.smarttraffic.model;

import java.time.LocalDateTime;

public final class ActivityLogRecord {
    private final long id;
    private final Long userId;
    private final String username;
    private final String action;
    private final String description;
    private final LocalDateTime occurredAt;

    public ActivityLogRecord(long id, Long userId, String username, String action,
                             String description, LocalDateTime occurredAt) {
        if (id < 0 || (userId != null && userId < 0)) {
            throw new IllegalArgumentException("Activity and user IDs cannot be negative.");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Activity username is required.");
        }
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Activity action is required.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Activity description is required.");
        }
        if (occurredAt == null) {
            throw new IllegalArgumentException("Activity timestamp is required.");
        }
        this.id = id;
        this.userId = userId;
        this.username = username.trim();
        this.action = action.trim();
        this.description = description.trim();
        this.occurredAt = occurredAt;
    }

    public long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getAction() {
        return action;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}
