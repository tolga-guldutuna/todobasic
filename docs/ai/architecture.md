# Architecture

ToDo Basic is a server-rendered Spring Boot application. Thymeleaf forms submit to MVC controllers. Spring Security manages sessions, bcrypt verification and CSRF tokens. DTO validation runs before writes.

- `controllers` implements registration, authentication page and task routes.
- `services` owns transactions, authenticated ownership and business rules.
- `repository` accesses PostgreSQL via Spring Data JPA.
- `entity` maps the existing `users` and `todos` tables. Task status is stored using the original enum order (0 Completed, 1 to be Held, 2 Deferred, 3 Cancelled).
- `templates` renders the original list and forms with Bootstrap 5.3.8.

The app uses PostgreSQL in deployment and an isolated in-memory H2 database for the default integration test. PostgreSQL verifies actual dialect compatibility in CI. Updated Hibernate schema management preserves table names, identity keys, relationships and password hashes.
