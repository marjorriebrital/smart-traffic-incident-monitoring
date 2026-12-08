# Use case diagram

```mermaid
flowchart LR
    Admin[Administrator]
    Officer[Traffic Officer]

    subgraph System[Smart Traffic Monitoring System]
        Login([Sign in / sign out])
        Dashboard([View dashboard])
        Browse([Search and filter incidents])
        Report([Report incident])
        Status([Update permitted incident status])
        IncidentAdmin([Edit or delete incidents])
        Users([Manage user accounts])
        Locations([Manage locations])
        Reports([View, filter, print, and export reports])
        Logs([Search and export activity logs])
    end

    Admin --> Login
    Admin --> Dashboard
    Admin --> Browse
    Admin --> Report
    Admin --> Status
    Admin --> IncidentAdmin
    Admin --> Users
    Admin --> Locations
    Admin --> Reports
    Admin --> Logs

    Officer --> Login
    Officer --> Dashboard
    Officer --> Browse
    Officer --> Report
    Officer --> Status
    Officer --> Reports
```

Traffic officers can update only incidents they reported. Viewing activity logs and administering users or locations are administrator-only use cases.
