# UniSchedule Web — V5.0

Browser-based Java OOP university timetable demo. Reuses the desktop PRO model, Greedy, Backtracking and Genetic schedulers, academic rules, JDBC services and report exporters. Uses Java 21's built-in HTTP server rather than Spring Boot; no Maven installation required. PostgreSQL is the hosted database. The desktop MySQL installation is not touched.

## 1. Local preview (no database, read-only)
On Windows extract the zip, open CMD and run:

```bat
cd /d C:\Users\sm\Downloads\UniSchedule_Web_Upgrade\UniSchedule_Web
demo.bat
```

Open http://localhost:8080 . Sample data contains 46 scheduled sessions; browse the timetable and download PDF/Excel. Ctrl+C stops the process. The demo listens only on loopback. Login, writes and academic modules require PostgreSQL mode. If your extracted folder is different, change the `cd` path. You already have Java 21; no new installation is required for this preview.

## 2. GitHub repository
Create a private repository named `unischedule-web` at https://github.com/new . Do not add a README if using Git command line. Install Git for Windows if needed: https://git-scm.com/download/win . Open a new CMD in this project directory and run:

```bat
git init
git add .
git commit -m "Initial UniSchedule Web"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/unischedule-web.git
git push -u origin main
```

Replace YOUR_USERNAME with your GitHub username. If Git requests identity, set `git config --global user.name "Your Name"` and `git config --global user.email "Your GitHub email"` first. Authenticate in the browser if prompted. Never commit passwords, `.env`, MySQL dumps, private student data, or database URLs containing credentials. GitHub Pages does NOT run Java servers.

## 3. Neon PostgreSQL
Open https://console.neon.tech/ . Select the Free plan and create a separate project, e.g. `unischedule-web`. Open Connect, select the database and role, and disable connection pooling (use a **direct** endpoint, not one containing `-pooler`), because the reused academic service uses PostgreSQL session-level advisory locks. Copy the host, database, username and password privately. For example, if the connection is `postgresql://ROLE:PASSWORD@HOST/DB?sslmode=require`, prepare these Render environment variables:

| Key | Value |
|---|---|
| DB_URL | `jdbc:postgresql://HOST:5432/DB?sslmode=verify-full&sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory` |
| DB_USER | ROLE |
| DB_PASSWORD | Actual database password, not URL-encoded |
| ADMIN_PASSWORD | New unique application admin password (12–128 characters) |
| COOKIE_SECURE | true |
| TZ | Asia/Kolkata |

Use your real values, not the placeholders. The TLS URL uses Java's trusted certificate authorities and hostname verification. Keep the Neon database dedicated to this app; do not reuse a database with unrelated tables. On first boot the app creates its schema and sample timetable and bootstraps admin. No manual MySQL migration is required. The previous desktop MySQL data and users are not copied. Use demo accounts and fictional academic records until security/privacy and live database tests are complete.

## 4. Render deployment
Open https://dashboard.render.com/ and sign in. Select New > Web Service > connect GitHub, grant access only to this repository, choose `unischedule-web`. Choose Docker runtime, branch `main`, free instance (if available), leave root directory empty and Dockerfile path at `./Dockerfile`. Select a region near the database if offered. In Environment Variables add the six values above. Health Check Path: `/health` (if presented under Advanced). Create/Deploy Web Service. Render provides PORT; no manual start/build command is required in Docker mode. The Dockerfile compiles the Java sources and downloads the pinned PostgreSQL JDBC dependency. Check Logs; successful startup prints `UniSchedule Web listening on port ...`. Open the HTTPS `onrender.com` URL shown in dashboard. After initial admin login succeeds, remove `ADMIN_PASSWORD` from Render settings; it is only needed for initial setup, not for subsequent deployments. Do not reset/delete the cloud database when redeploying.

## 5. Online login and verification
On the website log in as `admin` with the NEW application admin password; students do not need DB credentials. In Accounts, create a test faculty account with F01 and a test student account with CSE5A. Use different passwords, minimum 10 characters. Dashboard > Generate & save; verify complete schedule. Sign out; sign in as faculty and student separately and verify only intended timetable rows are visible. Try direct admin URL `/?page=accounts` as student; should give HTTP 403. Test PDF and Excel, then restart/redeploy and confirm data is retained and accounts remain. Test Academic, Attendance, Notifications, Profile and History modules before wider sharing. For attendance create actual test student accounts before opening a roster. Use valid dates and scheduled session numbers. Keep a backup in Neon before making schema changes.

## 6. Future updates
Edit Java files in `src`, styles and HTML in `src/unischedule/web/WebApp.java`, and schema with additive migrations. Run `build.bat` then `demo.bat` locally. Commit changes and push:

```bat
git add .
git commit -m "Describe your changes"
git push origin main
```

If Render auto-deploy is enabled, it redeploys the linked branch automatically. Otherwise use Manual Deploy > Deploy latest commit. Never delete the database to deploy new code. Free Render services sleep after inactivity; restart clears in-memory login sessions (users must sign in again), not cloud database data. Free tiers have usage quotas and can change.

## Feature scope and limitations
Implemented: secure-cookie login sessions, role checks, CSRF on authenticated writes, escaped server-rendered HTML, prepared statements, PBKDF2 authentication, bounded login attempts, admin account management, faculty/batch/room/course CRUD with regeneration, 3 schedulers, manual move and lock, immediate save, filtered timetables, date-specific schedule, leave/substitution/expertise, room booking and availability, exam scheduling, attendance/manual/code check-in and statistics, announcements, profile, feedback, history, audit, PDF/XLSX, workload chart and system-theme dark mode. Academic service uses direct PostgreSQL JDBC and PostgreSQL advisory locks. The browser version does not yet implement QR camera scanning, SMTP email, graphical drag-and-drop, exam seating printout, multi-campus management, custom scheduling settings editor, desktop database migration, PWA, or self-service registration/recovery. Admin can reset passwords. Backup/restore is via the cloud database provider (timetable snapshot restoration is in-app). No public anonymous registration. Data writes are not enabled in demo mode.

Local checks: Java 21 compilation; 16 original scheduling checks, 9 authentication checks, 19 academic/rule/export checks passed. HTTP demo dashboard, timetable, PDF, XLSX, health endpoint, restricted admin path (403), and POST rejection (405) verified. Sample 46/46 sessions; XLSX 47 rows including header; PDF two pages. These are not live PostgreSQL or Render integration tests. The build environment has no Maven/network access, PostgreSQL driver, PostgreSQL service or Docker engine, so actual database and cloud deployment must be tested on your accounts. The code is a semester-level demo, not production-certified software; use only synthetic data and a limited audience until independent security and privacy review. Keep the repo private; use HTTPS; restrict who gets accounts. No cloud account or public URL has been created by this package.
