# Entity relationship diagram

```mermaid
erDiagram
    USERS {
        BIGINT user_id PK
        VARCHAR username UK
        VARCHAR password_hash
        VARCHAR full_name
        ENUM role
        BOOLEAN is_active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    LOCATIONS {
        BIGINT location_id PK
        VARCHAR location_name
        VARCHAR barangay
        VARCHAR street_name
        VARCHAR description
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    INCIDENTS {
        BIGINT incident_id PK
        ENUM incident_type
        BIGINT location_id FK
        TEXT description
        BIGINT reported_by_user_id FK
        DATETIME reported_at
        ENUM severity
        ENUM status
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    ACTIVITY_LOGS {
        BIGINT activity_log_id PK
        BIGINT user_id FK
        VARCHAR username
        VARCHAR action
        VARCHAR description
        TIMESTAMP occurred_at
    }

    LOCATIONS ||--o{ INCIDENTS : "is associated with"
    USERS ||--o{ INCIDENTS : "reports"
    USERS o|--o{ ACTIVITY_LOGS : "performs (user may later be deleted)"
```

`activity_logs.user_id` is nullable and becomes `NULL` when an account is deleted; the username snapshot remains for audit history. Incident and location foreign keys restrict deletion while referenced.
