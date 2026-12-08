# Incident reporting activity diagram

```mermaid
flowchart TD
    Start([Start]) --> Login[Enter username and password]
    Login --> Auth{Credentials valid and account active?}
    Auth -- No --> Failed[Show sign-in error and record failed attempt]
    Failed --> Login
    Auth -- Yes --> Dashboard[Load dashboard data from MySQL]
    Dashboard --> Choose{Select action}
    Choose -- Report incident --> Form[Enter type, location, description, severity]
    Form --> Valid{Input valid?}
    Valid -- No --> ValidationError[Show validation message]
    ValidationError --> Form
    Valid -- Yes --> Save[Save incident with JDBC]
    Save --> Audit[Write activity log]
    Audit --> Refresh[Refresh incident list and dashboard]
    Choose -- Browse incidents --> Search[Search or filter records]
    Search --> Refresh
    Choose -- Update status --> Permission{Authorized for this incident?}
    Permission -- No --> Deny[Show permission error]
    Deny --> Choose
    Permission -- Yes --> Update[Save status update and activity log]
    Update --> Refresh
    Choose -- Sign out --> Logout[Write logout activity]
    Logout --> End([End])
```
