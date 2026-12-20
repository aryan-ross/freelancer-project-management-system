# Freelancer Project Management System

A modern desktop application for managing a freelance business end to end —
clients, freelancers, projects, tasks, assignments and payments — built with
**Java Swing** and **MySQL**, with a clean indigo/violet themed interface.

Originally built as a college project by **Aryan Patil**, then modernised with
a redesigned UI, live search, validation, richer reports and a security fix
(no credentials in source code).

## Features

- **Dashboard statistics** — total clients, freelancers, active and completed
  projects, pending and overdue tasks, payments received and outstanding
  amount, all as live stat cards with a refresh button. Degrades gracefully
  with a clear warning if the database is unreachable.
- **Full CRUD management** for clients, freelancers, projects, tasks,
  project assignments and payments.
- **Live search** on every list screen — type to filter across all columns
  instantly.
- **Sortable tables** — click any column header to sort.
- **Overdue highlighting** — tasks and projects past their due date (and not
  completed) are highlighted in soft red.
- **Friendly validation** — required fields, email/phone format, numeric
  amounts, real dates in `yyyy-mm-dd`, deadline-after-start and
  paid-not-more-than-budget checks, all with clear messages instead of raw
  SQL errors.
- **Reports** — project summary (status counts, total budget), payment
  summary (collected vs outstanding, paid/partial/unpaid counts), payments
  grouped by month, and freelancer summary with average hourly rate.
- **CSV export** — every report can be exported to CSV for Excel/Sheets.
- **Automatic payment status** — Unpaid / Partially Paid / Fully Paid is
  calculated from budget vs amount paid.
- **Modern themed UI** — central `UITheme` with an indigo/violet palette,
  warm amber accents, rounded buttons with hover states, striped tables,
  card-based dashboard and a card-style login screen (Enter key signs in).
- **Secure configuration** — database credentials come from environment
  variables, never from committed source code.

## Screenshots

Real output from the modernised app running on Windows with live MySQL data:

![Dashboard](docs/screenshots/dashboard.png)

| Login | Tasks (overdue highlighted) |
|---|---|
| ![Login](docs/screenshots/login.png) | ![Tasks](docs/screenshots/tasks.png) |

![Reports](docs/screenshots/reports.png)

## Tech Stack

- Java 17+ (Swing GUI, JDBC)
- MySQL 8
- MySQL Connector/J (JDBC driver)

## Architecture

```text
src/
├── model/   Plain data classes: Client, Freelancer, Project, Task, Payment
├── dao/     Data Access Objects — all SQL lives here (PreparedStatements)
├── ui/      Swing screens: Login, Dashboard, CRUD forms, Reports
└── util/    DBConnection, UITheme, Validation, CsvExport
schema.sql   Database creation script (database + all tables + sample admin)
```

The DAO layer keeps SQL out of the UI; every query uses `PreparedStatement`
parameters, protecting against SQL injection.

## Setup

### 1. Database

Install MySQL, then import the schema:

```bash
mysql -u root -p < schema.sql
```

This creates the `freelancer_pms` database with tables `users`, `clients`,
`freelancers`, `projects`, `tasks`, `project_assignments` and `payments`,
plus a sample admin login (see below).

### 2. Configure credentials (environment variables)

The app reads its database settings from the environment — **never commit a
real password to source control**:

| Variable      | Default                                      |
|---------------|----------------------------------------------|
| `DB_URL`      | `jdbc:mysql://localhost:3306/freelancer_pms` |
| `DB_USER`     | `root`                                       |
| `DB_PASSWORD` | _(empty — set this)_                         |

Windows PowerShell:

```powershell
$env:DB_PASSWORD = "your-mysql-password"
```

macOS / Linux:

```bash
export DB_PASSWORD="your-mysql-password"
```

### 3. Add the MySQL JDBC driver

Download **MySQL Connector/J** from
https://dev.mysql.com/downloads/connector/j/ and keep the `.jar` handy for
the classpath below (or add it to your IDE project's libraries).

### 4. Compile and run

```bash
# compile (from the project root)
javac -d bin $(find src -name "*.java")

# run (Windows: use ; instead of : in the classpath)
java -cp "bin:mysql-connector-j.jar" ui.LoginForm
```

### Default login

```text
Username: admin
Password: admin123
```

> ⚠️ Change this immediately after first login
> (`UPDATE users SET password = '...' WHERE username = 'admin';`).
> Passwords are stored in plain text in this college project — a production
> system should hash them (e.g. BCrypt).

## Author

**Aryan Patil** — B.Tech EXTC student interested in cybersecurity and
computer networking.

- GitHub: https://github.com/aryan-ross
- LinkedIn: https://www.linkedin.com/in/aryan-patil-1b1b66444/

## License

MIT — see [LICENSE](LICENSE).
