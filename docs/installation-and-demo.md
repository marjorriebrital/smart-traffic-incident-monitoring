# Installation and demonstration guide

## Setup checklist

1. Install Java 17, Maven, MySQL Server, and (optionally) MySQL Workbench.
2. In Workbench, connect to the local MySQL server and execute `database/schema.sql`.
3. In a PowerShell terminal opened at the project root, configure the database username and password as described in the [README](../README.md#configure-and-run).
4. Run `mvn clean test`.
5. Run `mvn '-Dsmarttraffic.integration=true' test` to verify JDBC CRUD, authentication, user management, locations, and audit logs against the configured database.
6. Launch with `mvn '-Dexec.mainClass=ph.butuan.smarttraffic.Main' exec:java`.
7. When no user exists, create the initial administrator from the login screen.

Keep the credential-configured terminal open while running Maven commands. Do not put database passwords in source control or share them in screenshots.

The application stores only window dimensions in `%USERPROFILE%\.smart-traffic\ui.properties`; account and incident records remain in MySQL.

## Demonstration walkthrough

1. Sign in as an administrator and review the dashboard totals and incident distribution.
2. Open **Locations** and review the demonstration locations or add a location.
3. Open **Incidents** and report an accident, road obstruction, or congestion record. Select its location, severity, description, and date-filtered view.
4. Update the record status and verify the dashboard and reports refresh from the database.
5. Export the filtered incident report to CSV and optionally print it.
6. Open **User management** to register a traffic officer. The officer can report incidents and update the status of incidents they reported, but cannot delete incidents or administer users.
7. Open **Activity logs** as an administrator to review login, incident, user, and location actions. Search and export the log if needed.
8. Log out and sign in as the officer to demonstrate role-specific navigation and permissions.
9. Remove any temporary demonstration records if they are no longer needed.

## Limitations

- Records are based on manual entry and are not connected to GPS, CCTV, or a government traffic feed.
- The application requires MySQL to be running and configured before sign-in.
- The initial-administrator setup is available only while the users table is empty.
- PDF export is not implemented; reports can be printed or exported as CSV.
