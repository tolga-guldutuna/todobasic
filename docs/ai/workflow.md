# Development workflow

Install Java 25. Use the Maven wrapper from the repository root. On Windows replace `./mvnw` with `./mvnw.cmd`.

1. Inspect `git status` and relevant layers.
2. Run `./mvnw clean verify` for the default isolated test database.
3. For real PostgreSQL coverage, provision a disposable test database and set `TEST_DB_URL`, `TEST_DB_USER`, and `TEST_DB_PASSWORD` before running `./mvnw test`. Tests create and drop tables, so these variables must point to a disposable DB.
4. Smoke-test the Compose app at `/login`, registration, login, task CRUD and logout. Use two accounts to verify separation.
5. Run `git diff --check` and inspect the diff. Never store runtime credentials or generated artifacts in Git.

Optional local Git hooks can be enabled with `git config core.hooksPath .githooks`. They check staged whitespace and local/generated files before committing, and run the default Maven verification before pushing.
