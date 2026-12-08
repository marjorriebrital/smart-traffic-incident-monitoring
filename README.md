# Smart Traffic and Road Incident Monitoring System

A Java Swing desktop application for recording and reviewing traffic incidents in Butuan City. Incident and account records are stored in MySQL. The application does not provide live GPS tracking, CCTV integration, or government traffic feeds.

## Requirements

- Java 17
- Maven 3.9 or later
- MySQL Server and MySQL Workbench
- Visual Studio Code (optional)

## Database setup

1. Start the local MySQL server and connect using MySQL Workbench.
2. Open `database/schema.sql` in Workbench and execute the whole script.
3. Confirm `smart_traffic_db` appears in the SCHEMAS list.

The script creates the database and tables and inserts two clearly marked demonstration locations. It does not create an administrator account.

## Configure and run

Open a PowerShell terminal in the project root. Provide the same username and password used for your local MySQL account through environment variables; the password prompt below does not display typed characters:

```powershell
$env:SMART_TRAFFIC_DB_USERNAME = 'root'
$secure = Read-Host 'MySQL password' -AsSecureString
$env:SMART_TRAFFIC_DB_PASSWORD = [Net.NetworkCredential]::new('', $secure).Password
```

Replace `root` with your MySQL username if needed. Keep this terminal open for the following commands. Credentials are not stored in the repository; `src/main/resources/db.properties` contains the connection URL and blank credential defaults.

Build and run unit tests:

```powershell
mvn clean test
```

Run the MySQL integration tests (they create temporary records and clean them up):

```powershell
mvn '-Dsmarttraffic.integration=true' test
```

Launch the desktop application:

```powershell
mvn '-Dexec.mainClass=ph.butuan.smarttraffic.Main' exec:java
```

On the first launch, select **Create first administrator** on the login screen. Use a password with at least 10 characters. After signing in, use the sidebar to access the dashboard, incidents, traffic monitoring, reports, users, locations, and activity logs. Administrative screens are visible only to administrators.

## Features

- PBKDF2 password hashing and active-account checks.
- Administrator and traffic-officer permissions.
- Incident creation, search, type/status/date filters, status updates, edits, and deletes.
- Database-backed dashboard statistics and incident distribution.
- Location and user administration.
- Filterable, printable reports and CSV exports.
- Persisted login, incident, location, and user activity records.
- First-administrator setup when the users table is empty.

Traffic monitoring displays records entered into this application; it is not a live traffic-data feed.

## OOP concepts demonstrated

- **Encapsulation:** model fields are private and validated by constructors or setters.
- **Inheritance:** `AdminUser` and `TrafficOfficer` extend `SystemUser`; incident types extend abstract `Incident`.
- **Polymorphism:** incident type/report behavior and user permissions are implemented by overriding methods.
- **Abstraction:** `SystemUser`, `Incident`, `Authenticatable`, `Reportable`, and DAO interfaces define common contracts.
- **Relationships:** incidents refer to locations and reporting users; incidents maintain in-memory activity history; persisted audit records are associated with users where available.
- **Collections:** DAO results use lists; dashboard/report summaries use maps and a set for unique-location counting.
- **Exceptions and persistence:** validation/database exceptions are surfaced; JDBC resources use try-with-resources; CSV reports are written as UTF-8; non-sensitive window preferences are read from and written to a local properties file.

## Documentation

- [Installation, usage, and demonstration guide](docs/installation-and-demo.md)
- [Test plan and commands](docs/testing.md)
- [Use case diagram](docs/use-case-diagram.md)
- [Class diagram](docs/class-diagram.md)
- [Activity diagram](docs/activity-diagram.md)
- [Entity relationship diagram](docs/erd.md)
