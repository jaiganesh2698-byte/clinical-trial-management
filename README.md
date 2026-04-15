# Clinical Trial Management System (JDBC)

**College project — faculty submission.** Java 17 application that manages clinical trials, sites, investigators, participants, and visit schedules using **JDBC** against a relational **H2** database (embedded file by default; optional in-memory URL for demos). The SQL schema in `src/main/resources/schema.sql` uses portable DDL so you can adapt it to PostgreSQL or MySQL by changing the JDBC URL and driver.

## Output (screenshots)

Terminal captures from running **`./run.sh`** on this project. Plain-text transcript for reports is also in [`docs/sample_output.txt`](docs/sample_output.txt) (from the optional generator script).

**Visits: list for participant and mark completed**

![CTMS: list visits and mark visit completed](docs/images/image2.png)

**Register trial (menu and trial details)**

![CTMS: register trial example](docs/images/image3.png)

**List trials and register another trial**

![CTMS: list trials and trial registration](docs/images/image.png)

To regenerate **additional** terminal-style PNGs (optional; does not replace `image.png` / `image2.png` / `image3.png` unless you overwrite them), install [Pillow](https://pypi.org/project/Pillow/) and run from this folder:

```bash
pip install -r requirements-docs.txt
python3 scripts/generate_readme_images.py
```

The script runs `./run.sh` with `CTMS_JDBC_URL=jdbc:h2:mem:readme_capture;DB_CLOSE_DELAY=-1` so the demo does not modify your local `./data/` database.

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

For automated tests or one-off demos without touching the file database, you can override the URL with an environment variable (see `com.ctms.config.JdbcConfig`):

```bash
export CTMS_JDBC_URL='jdbc:h2:mem:demo;DB_CLOSE_DELAY=-1'
./run.sh
```

Then run the same `schema.sql` on that server (minor syntax tweaks may be needed per vendor).

## Project layout

- `com.ctms.db` — connection factory and schema bootstrap
- `com.ctms.repository` — JDBC repositories (CRUD-style operations)
- `com.ctms.model` — immutable records for domain entities
- `com.ctms.CtmsApplication` — interactive console menu

## Submission checklist (faculty)

- Source: `src/main/java/`, schema `src/main/resources/schema.sql`, build `pom.xml` or `run.sh`
- Evidence of execution: `docs/images/image.png`, `image2.png`, `image3.png`, plus transcript `docs/sample_output.txt` if included
- Optional: short report describing entities, JDBC layer, and how to run the program
