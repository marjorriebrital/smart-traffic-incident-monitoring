# Test plan

## Automated unit tests

Run from the project root:

```powershell
mvn clean test
```

The unit tests cover:

- Incident subclasses, polymorphic report output, validation, and role permissions.
- Incident-service permissions, ownership checks, status updates, and invalid input.
- Password hashing and verification, failed authentication, inactive users, first-admin setup, and account permissions.
- Activity-log access control and report aggregation.
- CSV quoting, UTF-8 output, and validation before overwriting an existing file.

## MySQL integration tests

Configure `SMART_TRAFFIC_DB_USERNAME` and `SMART_TRAFFIC_DB_PASSWORD` in the same terminal, apply `database/schema.sql`, then run:

```powershell
mvn '-Dsmarttraffic.integration=true' test
```

These tests verify incident create/read/search/update/delete, authentication, user registration/deactivation, location create/update/delete, and audit logging against MySQL. They use unique temporary records and remove them during cleanup. Run them against a local development database, not production data.

## Manual desktop checks

- Initial administrator setup and sign-in.
- Dashboard totals and incident distribution come from database records.
- Add, search, filter, edit, status-update, and delete incident workflows.
- Confirm officers cannot access administrator-only screens or update another user's incident status.
- User registration, role changes, and deactivation.
- Location creation, editing, and deletion constraints for locations referenced by incidents.
- Date-range reports, CSV export, and print dialog.
- Activity-log search and CSV export.
- Logout and database error messages.

## Current validation record

The Phase 7 validation run completed with all 19 unit and MySQL integration tests passing. The desktop smoke test verified login, dashboard display, and incident create/status-update/delete. Repeat the commands above after changing code or database schema.
