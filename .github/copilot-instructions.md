# Copilot instructions

Follow [AGENTS.md](../AGENTS.md), the [architecture](../docs/ai/architecture.md), and [workflow](../docs/ai/workflow.md).

- Keep Java 25 and the Spring Boot managed dependency versions.
- Enforce ownership on the server for all task access, and maintain CSRF protection.
- Preserve existing PostgreSQL IDs, timestamp values, enum ordinals, and bcrypt hashes.
- Keep configuration secrets external and verify workflow changes against a disposable database.
