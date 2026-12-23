# ToDo Basic development instructions

- Read `docs/ai/architecture.md` and `docs/ai/workflow.md` before cross-layer changes.
- Use Java 25 and the Spring Boot managed dependencies in `pom.xml`. Use stable releases and verify dependency updates.
- Preserve registration, session login, task list, creation, editing, deletion and logout routes and UI workflows.
- Derive task ownership from the authenticated session. Apply it to every task query and write. Keep CSRF enabled for all mutations.
- Validate request DTOs on the server. Preserve bcrypt password hashes, never log credentials or store secrets in Git.
- Preserve existing PostgreSQL data, IDs, timestamps, and status ordinal mapping. Test schema and storage changes on disposable databases.
- Keep changes focused and use the controller, service and repository boundaries. Do not commit generated files, IDE state, logs or databases.
- Run `./mvnw clean verify` and the PostgreSQL integration test described in the workflow. Review `git diff --check` and report test results and known limits.
