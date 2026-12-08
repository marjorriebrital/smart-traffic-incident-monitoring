package ph.butuan.smarttraffic.model;

import java.time.LocalDateTime;

public class ActivityLog {
    private final UserIdentity actor;
    private final String action;
    private final String description;
    private final LocalDateTime occurredAt;

    public ActivityLog(UserIdentity actor, String action, String description, LocalDateTime occurredAt) {
        this.actor = actor;
        this.action = requireText(action, "Action");
        this.description = requireText(description, "Description");
        if (occurredAt == null) {
            throw new IllegalArgumentException("Activity timestamp is required.");
        }
        this.occurredAt = occurredAt;
    }

    public ActivityLog(UserIdentity actor, String action, String description) {
        this(actor, action, description, LocalDateTime.now());
    }

    public UserIdentity getActor() {
        return actor;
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

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
