# UML class diagram

The diagram summarizes the implemented model, service, and data-access relationships.

```mermaid
classDiagram
    class Authenticatable {
        <<interface>>
        +canAuthenticate() bool
    }
    class UserIdentity {
        <<interface>>
        +getId() long
        +getUsername() String
        +getFullName() String
        +getRoleName() String
    }
    class Reportable {
        <<interface>>
        +toReportLine() String
    }
    class SystemUser {
        <<abstract>>
        -id long
        -username String
        -passwordHash String
        -fullName String
        -active bool
        +canManageUsers()* bool
        +canDeleteIncidents()* bool
        +canUpdateIncidentStatus()* bool
        +getRoleName()* String
    }
    class AdminUser
    class TrafficOfficer
    class UserProfile {
        -id long
        -username String
        -fullName String
        -roleName String
        -active bool
    }
    class Incident {
        <<abstract>>
        -id long
        -description String
        -reportedAt LocalDateTime
        -severity IncidentSeverity
        -status IncidentStatus
        +getType()* IncidentType
        +getCategoryDescription()* String
        +setStatus(status)
        +setStatus(status, actor)
        +toReportLine() String
    }
    class AccidentIncident
    class RoadObstructionIncident
    class TrafficCongestionIncident
    class Location {
        -id long
        -name String
        -barangay String
        -streetName String
        -description String
    }
    class ActivityLog {
        -actor UserIdentity
        -action String
        -description String
        -occurredAt LocalDateTime
    }
    class IncidentDao {
        <<interface>>
        +create(incident) Incident
        +findById(id) Optional
        +search(criteria) List
        +update(incident)
        +deleteById(id)
    }
    class JdbcIncidentDao
    class UserDao {
        <<interface>>
        +findByUsername(username) Optional
        +findAll() List
        +create(...) UserProfile
        +updateAccount(...)
    }
    class JdbcUserDao
    class LocationDao {
        <<interface>>
        +findAll() List
        +create(location) Location
        +update(location)
        +deleteById(id)
    }
    class JdbcLocationDao
    class ActivityLogDao {
        <<interface>>
        +record(...)
        +search(criteria) List
    }
    class JdbcActivityLogDao
    class IncidentService
    class UserService
    class LocationService
    class ActivityLogService
    class ReportService

    SystemUser ..|> Authenticatable
    SystemUser ..|> UserIdentity
    UserProfile ..|> UserIdentity
    Reportable <|.. Incident
    SystemUser <|-- AdminUser
    SystemUser <|-- TrafficOfficer
    Incident <|-- AccidentIncident
    Incident <|-- RoadObstructionIncident
    Incident <|-- TrafficCongestionIncident

    Incident "many" --> "one" Location : occurs at
    Incident "many" --> "one" UserIdentity : reported by
    Incident "one" *-- "zero or many" ActivityLog : in-memory history
    ActivityLog --> UserIdentity : actor

    IncidentDao <|.. JdbcIncidentDao
    UserDao <|.. JdbcUserDao
    LocationDao <|.. JdbcLocationDao
    ActivityLogDao <|.. JdbcActivityLogDao
    IncidentService --> IncidentDao
    UserService --> UserDao
    LocationService --> LocationDao
    IncidentService --> ActivityLogService
    UserService --> ActivityLogService
    LocationService --> ActivityLogService
    ActivityLogService --> ActivityLogDao
    ReportService --> IncidentService
    ReportService --> ActivityLogService
```

`Incident` owns its in-memory activity-history collection. Persisted audit entries are stored separately in `activity_logs`; those records are associated with a user when one is available.
