# Clinical Trial Management System (JDBC)

Java 17 application that manages trials, sites, investigators, participants, and visit schedules using **JDBC** against an embedded **H2** file database (relational DBMS). The SQL schema in `src/main/resources/schema.sql` uses standard DDL so you can adapt it to PostgreSQL or MySQL by changing the JDBC URL and driver.

## Run (no Maven)

Requires Java 17+ and network access on first run (downloads the H2 driver).

```bash
chmod +x run.sh
./run.sh
```

The database files are created under `./data/` (ignored by git).

## Run (Maven)

```bash
mvn compile exec:java
```

## Configuration

Edit `src/main/resources/application.properties` to point at another DBMS, for example:

- **PostgreSQL:** `jdbc:postgresql://localhost:5432/ctms` and add the PostgreSQL JDBC driver to `pom.xml`.
- **MySQL:** `jdbc:mysql://localhost:3306/ctms` and add the MySQL connector.

Then run the same `schema.sql` on that server (minor syntax tweaks may be needed per vendor).

## Project layout

- `com.ctms.db` — connection factory and schema bootstrap
- `com.ctms.repository` — JDBC repositories (CRUD-style operations)
- `com.ctms.model` — immutable records for domain entities
- `com.ctms.CtmsApplication` — interactive console menu
