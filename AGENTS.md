# AGENTS.md

General coding standards and architecture for this project are documented in `AGENT.md` and `app.instructions.md`. Read those for code conventions.

## Cursor Cloud specific instructions

This is a single Spring Boot 3.4 (Java 17, Maven) web app: "Personal Accountant" — a server-rendered Thymeleaf invoicing/quotations tool with Spring Security form login. There is one service.

### Database (MySQL) — required, must be started manually
- The app persists to **MySQL** (the H2 dependency in `pom.xml` is unused; `application.properties` hardcodes the MySQL driver). MySQL 8 is installed in the VM image with user `root` / password `1234`, and the databases `personal-accountant` (default profile) and `personal_accountant_dev` (`dev` profile) already exist.
- MySQL is **not** auto-started on boot. Start it before running the app: `sudo service mysql start`. It connects over TCP on `localhost:3306`; the `mysql` CLI default socket login is permission-denied, so use `mysql -uroot -p1234 -h127.0.0.1`.
- Schema is auto-managed by Hibernate (`ddl-auto=update`), so no manual migrations are needed.

### Run / build / test / lint
- Run (dev): `mvn -DskipTests spring-boot:run` — serves on **port 8081** (not 8080, despite `README.md`), bound to `localhost`. Visit `/register` to create a user, then `/login`.
- Build: `mvn -B -DskipTests clean compile` (or `mvn -B -DskipTests package`).
- Test: `mvn -B test` — there are currently **no test classes**, so this reports "No tests to run" and passes.
- Lint: no dedicated linter (no Checkstyle/Spotless) is configured; `mvn compile` is the effective static check.

### Notes
- The active Spring profile defaults to the base `application.properties`. To use the `dev` profile (verbose logging, `personal_accountant_dev` DB): `mvn -DskipTests spring-boot:run -Dspring-boot.run.profiles=dev`.
