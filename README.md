# ToDo Basic

A Spring Boot MVC task manager with registration, session login, and personal task management.

Each signed-in user can list, add, edit and delete their own tasks. Tasks have a title, description, target date and status. Thymeleaf renders the forms and Spring Security manages the session and CSRF tokens. PostgreSQL stores accounts and tasks.

## Stack

- Java 25 LTS, Maven Wrapper 3.10.2
- Spring Boot 4.2.1, Spring Security 7.2.1, Hibernate ORM 7.4.18.Final, Thymeleaf 3.1.7.RELEASE
- PostgreSQL 19 (JDBC 42.7.15), Bootstrap 5.3.8

## Run with Docker Compose

Copy `.env.example` to `.env`, choose a database password, then run:

```sh
docker compose up --build -d
docker compose ps
```

Open http://localhost:18081/login and register an account. Change `APP_PORT` in `.env` to use another host port. PostgreSQL data is persisted in the Compose named volume. `docker compose down` stops the app without deleting the database; deleting volumes destroys their data.

## Run locally

Create a PostgreSQL database and user, then set `DB_URL`, `DB_USER`, `DB_PASSWORD` in your shell. `DB_URL` defaults to `jdbc:postgresql://localhost:5432/todo_basic_app_db`, `DB_USER` to `todobasic`, and `PORT` to `8080`.

```sh
./mvnw spring-boot:run
```

On Windows use `./mvnw.cmd`. Open http://localhost:8080/login.

| Setting | Purpose |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Connection used when running outside Compose |
| `APP_PORT` | Compose host port, default `18081` |
| `DB_DDL_AUTO` | `update` for local development or `validate` for an existing compatible schema |

The controllers render pages and bind form input, services enforce ownership, and repositories query persistent records. The supported task statuses use the original database ordinal mapping. For startup failures, use `docker compose ps` and `docker compose logs app postgres`. Use a new port if the local port is occupied.

## Existing databases

The application retains the `users` and `todos` tables, primary keys, `user_id`, original integer status values, target and creation timestamps, and bcrypt password hashes. The default `DB_DDL_AUTO=update` allows Hibernate to create or update the schema.

Before an existing database upgrade, create a tested `pg_dump` backup and restore it into an isolated staging database. For a PostgreSQL major upgrade use PostgreSQL's supported dump/restore or `pg_upgrade` process with a new data directory. Never attach an older major version's filesystem data directly to the PostgreSQL 19 container. Point the application at the restored staging database, verify existing account login and task list/edit/delete, and then switch over to that database. Set `DB_DDL_AUTO=validate` after verifying the schema if you want to prohibit automatic schema changes. Credentials belong in local environment configuration.

## Verification

```sh
./mvnw clean verify
```

The HTTP integration test covers registration, login, validation, task CRUD, CSRF and cross-user isolation. It uses a temporary H2 database by default. To verify PostgreSQL, configure `TEST_DB_URL`, `TEST_DB_USER`, and `TEST_DB_PASSWORD` for a disposable test database and rerun `./mvnw test`. It creates and drops tables in that database. See [development workflow](docs/ai/workflow.md) and [architecture](docs/ai/architecture.md).

Service unit tests check that task ownership comes from the signed-in user and that an unmatched owner-scoped lookup cannot update or delete a task. The [CI workflow](../../actions) runs the Maven checks. See [repository instructions](AGENTS.md) for local conventions.

The old repository tracked database credentials. If those credentials are still in use, rotate them before exposing the upgraded service. The current configuration obtains its password from the environment; previous Git history may retain the old value.
