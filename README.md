# Personal Expense Tracker

A full-stack **Personal Expense Tracker** web application built with **Core Java 17**, **Java Servlets (Jakarta Servlet 6.0)**, **JSP**, **JDBC**, **MySQL 8.0 / TiDB Cloud**, **Bootstrap 5**, and **Chart.js 4.4.4** on **Apache Tomcat 10.1**.

Designed with clean **MVC architecture** for college-level Core Java demonstration, viva explanation, and production deployment.

---

## Features

- **User Authentication & Security**
  - Registration & Login with BCrypt password hashing (`jBCrypt`)
  - Session-based authentication via `AuthenticationFilter`
  - CSRF token protection on all state-changing `POST` forms
  - `HttpOnly`, `SameSite=Lax`, and proxy-aware `Secure` session cookies
  - Friendly `404` and `500` error pages (no stack traces or SQL errors exposed)
- **Financial Dashboard (`/dashboard`)**
  - Real-time MySQL summary cards: Total Income, Total Expenses, Available Balance, Current Month Expenses
  - Interactive Chart.js visualizations: Monthly Income vs Expense bar chart, Category-wise Expense doughnut chart, Monthly Spending Trend line chart
  - Latest 5 transactions & friendly empty state for new users
- **Transaction Management (`/add-transaction`, `/transactions`)**
  - Add Income & Expense with dynamic category filtering (`INCOME` vs `EXPENSE`)
  - Server-side validation (positive amounts, valid dates, category ownership & type match)
  - Transaction History with search, multi-filter (type, category, date range), sorting, 10-per-page pagination, Edit, and CSRF-protected Delete confirmation modal
- **Reports & Analytics (`/reports`, `/reports/export`)**
  - Total Income, Total Expenses, Net Savings, zero-safe Savings Rate %
  - Presets: Current Month, Previous Month, Last 3 / 6 / 12 Months, Custom Date Range
  - Top 5 Expense Categories breakdown & 3-series Trend Line Chart
  - CSV Export with RFC-4180 escaping & spreadsheet formula-injection protection
- **Profile & Account Settings (`/profile`, `/profile/password`)**
  - View/update Full Name & Email (with uniqueness enforcement)
  - Change Password with current BCrypt verification and automatic session invalidation

---

## Technology Stack

- **Backend:** Java 17, Jakarta Servlet 6.0, JSP, JSTL 3.0, JDBC, jBCrypt 0.4
- **Frontend:** HTML5, CSS3, JavaScript, Bootstrap 5.3.3, Bootstrap Icons, Chart.js 4.4.4
- **Database:** MySQL 8.0 (local) / TiDB Cloud Starter (MySQL-compatible hosted DB)
- **Server & Build:** Apache Tomcat 10.1, Maven Wrapper (`./mvnw` / `.\mvnw.cmd`), JUnit 5

---

## Project Architecture (MVC)

```text
src/main/java/com/expensetracker/
├── controller/   # Servlets (Login, Register, Logout, Dashboard, Add, History, Edit, Delete, Reports, ExportCsv, Profile, UpdateProfile, ChangePassword, HealthCheck)
├── dao/          # JDBC PreparedStatement DAOs (UserDAO, CategoryDAO, TransactionDAO, DashboardDAO, ReportDAO)
├── filter/       # AuthenticationFilter (route protection & no-cache headers)
├── model/        # Domain & summary models (User, Category, Transaction, FinancialSummary, FinancialReport)
├── service/      # Business logic & validation (AuthService, TransactionService, DashboardService, ReportService, UserService)
└── util/         # DBConnection, PasswordUtil, ValidationUtil, CsrfUtil, CsvUtil
```

---

## Database Schema & Initialization

Tables in `expense_tracker_db` (defined in [database/schema.sql](database/schema.sql)):
- `users`: `id` (PK), `full_name`, `email` (UNIQUE), `password_hash`, `created_at`
- `categories`: `id` (PK), `user_id` (nullable FK → `users.id`), `category_name`, `transaction_type` (`INCOME` / `EXPENSE`), `created_at`
- `transactions`: `id` (PK), `user_id` (FK → `users.id`), `category_id` (FK → `categories.id`), `transaction_type`, `amount` (`DECIMAL(12,2)`), `transaction_date`, `description`, `created_at`, `updated_at`

Predefined categories (5 Income + 9 Expense) are seeded idempotently by [database/seed_categories.sql](database/seed_categories.sql).

### Initialize Local or Hosted (TiDB Cloud) Database
1. Connect to your MySQL 8.0 server or TiDB Cloud Starter cluster using **MySQL Workbench** or `mysql` CLI (using TLS for TiDB Cloud).
2. Execute `database/schema.sql` to create `expense_tracker_db`, tables, foreign keys, and indexes.
3. Execute `database/seed_categories.sql` to insert the 14 predefined categories safely (no fake users or transactions are inserted; safe to re-run without resetting production data).

---

## Environment Variables

See [.env.example](.env.example). Never commit real credentials or `.env` files.

| Variable | Required | Default | Description |
| :--- | :--- | :--- | :--- |
| `DB_HOST` | No | `localhost` | Database hostname (e.g. TiDB Cloud host) |
| `DB_PORT` | No | `3306` | Database port (`3306` for MySQL, `4000` for TiDB Cloud) |
| `DB_NAME` | No | `expense_tracker_db` | Database schema name |
| `DB_USER` | **Yes** | — | Database username |
| `DB_PASSWORD` | **Yes** | — | Database password |
| `DB_SSL` | No | `false` | Set to `true` for TLS (`sslMode=REQUIRED`) on hosted DBs |
| `DB_URL` | No | — | Optional full JDBC URL overriding host/port/name/ssl |
| `PORT` | No | `8080` | HTTP port bound by Tomcat inside Docker/Render |

---

## Running Locally (Maven Wrapper + Tomcat 10.1)

In **Windows PowerShell**:

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "your_local_mysql_password"
.\mvnw.cmd clean package
.\mvnw.cmd cargo:run
```

Open: `http://localhost:8080/expense-tracker/login`  
Health check: `http://localhost:8080/expense-tracker/health`

---

## Docker Build & Local Container Verification

```powershell
# Build the production Docker image (runs Maven build & unit tests inside stage 1)
docker build -t personal-expense-tracker:1.0.0 .

# Run locally against your hosted test database (use host.docker.internal if testing local MySQL)
docker run --rm -p 8080:8080 `
  -e PORT=8080 `
  -e DB_HOST=your-tidb-or-mysql-host `
  -e DB_PORT=4000 `
  -e DB_NAME=expense_tracker_db `
  -e DB_USER=your_db_user `
  -e DB_PASSWORD=your_db_password `
  -e DB_SSL=true `
  personal-expense-tracker:1.0.0
```

Inside Docker, the app is deployed as `ROOT.war` at `http://localhost:8080/` and health check at `http://localhost:8080/health`.

---

## Production Deployment (Render + TiDB Cloud Starter)

### Architecture
- **Web Hosting:** Render Web Service (**Docker** runtime, [Dockerfile](Dockerfile), [render.yaml](render.yaml))
- **Database:** TiDB Cloud Starter (MySQL 8.0-compatible, TLS enabled on port `4000`)
- **HTTPS & Cookies:** Render terminates HTTPS and forwards `X-Forwarded-Proto: https`, handled by Tomcat's `RemoteIpValve` in [context.xml](src/main/webapp/META-INF/context.xml) so `JSESSIONID` receives `HttpOnly`, `SameSite=Lax`, and `Secure`.

### Deployment Steps
1. **Create TiDB Cloud Starter Cluster:**
   - Sign in to TiDB Cloud, create a Starter cluster, set a root/app password, and allow network access (e.g., `0.0.0.0/0` or Render outbound IPs).
   - Run [database/schema.sql](database/schema.sql) and [database/seed_categories.sql](database/seed_categories.sql) via TiDB Cloud SQL Editor or MySQL Workbench.
2. **Push Code to GitHub:**
   - Push this repository to GitHub (`Personal-Expense-Tracker`). Ensure no `.env` or passwords are committed.
3. **Create Render Web Service:**
   - In Render Dashboard → **New +** → **Web Service** (or **Blueprint** using `render.yaml`).
   - Connect your GitHub repository, select **Docker** runtime.
   - Set **Health Check Path** to `/health`.
   - Configure Environment Variables in Render:
     - `DB_HOST` = `<your-tidb-host>`
     - `DB_PORT` = `4000`
     - `DB_NAME` = `expense_tracker_db`
     - `DB_USER` = `<your-tidb-user>`
     - `DB_PASSWORD` = `<your-tidb-password>`
     - `DB_SSL` = `true`
4. **Deploy & Verify:**
   - Public URL: `https://<your-service>.onrender.com` *(replace after Render deploys)*
   - Health Check URL: `https://<your-service>.onrender.com/health`

---

## Known Free-Tier Limitations & Troubleshooting

- **Render Free Tier Cold Starts:** Free Render Web Services spin down after ~15 minutes of inactivity; the first request after sleep can take 30–60 seconds.
- **No Permanent Free Guarantee:** Free/Starter tiers on Render and TiDB Cloud are subject to provider quota and policy changes.
- **Database Connection Errors:** Verify `DB_HOST`, `DB_PORT` (`4000` for TiDB), `DB_USER`, `DB_PASSWORD`, and `DB_SSL=true`, and ensure the hosted DB firewall allows connections from Render.
- **Session Not Persisting Behind Proxy:** Confirm `META-INF/context.xml` is included in the WAR so `RemoteIpValve` recognizes `X-Forwarded-Proto: https`.
