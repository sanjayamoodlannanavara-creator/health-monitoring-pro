# Real Time Health Monitoring System

## Database

This Java website stores records in MySQL Server in the `health_monitoring` database. The MySQL JDBC driver is in `lib/`. At startup, the app creates the database if needed and runs `database/schema.sql` to create any missing tables.

## Run on Windows (JDK 17 or newer)

1. Make sure the MySQL Server service is running.
2. Double-click `run.bat` from this project folder.
3. Enter the MySQL password for `root` when prompted. To use another MySQL account, set the `MYSQL_USER` environment variable before running.
4. Open http://localhost:8080

The app also accepts a `MYSQL_PASSWORD` environment variable if you prefer to set credentials before launching. Do not put your password in source code or commit it to Git.

## Structure

- `src/` - Java application and database connection
- `web/` - website interface
- `database/schema.sql` - MySQL schema for the 15 project tables
- `lib/mysql-connector-j-9.7.0.jar` - official JDBC driver
- `health.db` - previous SQLite data file; the MySQL version no longer reads it