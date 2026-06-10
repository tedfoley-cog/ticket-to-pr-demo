# Team Engineering Rules

Org-specific conventions for the Account Service. These are the kind of rules a team captures
once and provides to Devin as **knowledge**, so they are applied automatically on every task
without re-explaining them. They complement — but do not replace — the tool-enforced gates.

## Data access
- All SQL **must** use parameterized queries / bind variables. String-concatenated SQL is
  prohibited (this is exactly what the SAST gate enforces).
- Prefer Spring Data JPA repositories for new persistence. Use `JdbcTemplate` only when a
  query cannot be expressed in JPA, and always with bind parameters.

## API conventions
- REST resources live under `/api`. Use plural nouns (`/api/accounts`).
- Return DTOs (`*Response` records), never JPA entities, from controllers.
- Validation failures return HTTP 400; missing resources return HTTP 404. Error bodies use the
  shared shape produced by `ApiExceptionHandler` (`timestamp`, `status`, `error`, `message`).

## Money and dates
- Represent money as `BigDecimal`, never `double`/`float`.
- Use `java.time` (`LocalDate`/`Instant`); do not use legacy `java.util.Date`/`Calendar`.

## Testing
- New endpoints require a web-layer test (MockMvc) covering success and the documented error
  cases. Service logic with branches requires unit tests.

## Quality thresholds (where they live)
- Coverage threshold: `pom.xml` -> `jacoco.line.minimum` (currently 0.80).
- Quality gate threshold: SonarQube server / `sonar-project.properties` — changing it there
  flows through the integration automatically.
- Security policy (severity that fails the build): the SAST gate. SQL injection and other
  injection classes are treated as release-blocking.
