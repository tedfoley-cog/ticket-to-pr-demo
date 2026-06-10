# Definition of Done

Every change merged to `main` must satisfy **all** of the following before a pull request is
opened for human review. Devin is given this document as context/knowledge and validates
against it **before** raising the PR — code generation alone is not "done".

## Functional
- [ ] Implements every acceptance criterion in the originating ticket (e.g. Jira GTM-64).
- [ ] Input validation and error handling for the documented edge cases (400 for bad input,
      404 for missing resources).
- [ ] No regressions: all existing tests still pass.

## Tests
- [ ] Unit and/or web-layer tests cover the happy path **and** the documented failure cases.
- [ ] Line coverage is at least **80%** (enforced by the JaCoCo coverage gate, `mvn verify`).

## Quality gate
- [ ] `mvn -B verify` is green (build + tests + coverage gate).
- [ ] SonarQube quality gate passes. The threshold lives in the Sonar project configuration,
      so changing it flows through the integration without code changes (see
      `sonar-project.properties` and the `Jenkinsfile`).

## Security gate
- [ ] **Zero critical or high SAST findings.** SQL injection (CWE-89), command injection, path
      traversal, XXE, and similar must be remediated before the PR is opened.
- [ ] Locally enforced by `mvn -Psecurity spotbugs:check` (SpotBugs + FindSecBugs); in the
      enterprise pipeline this maps to the Veracode Pipeline Scan stage.

## CI/CD
- [ ] The CI pipeline is green and the container image builds.
- [ ] PR description references the ticket and summarizes the validation evidence.

## Governance
- [ ] A human reviews and merges. Devin opens the PR and (via Devin Review) adds an automated
      review pass, but the merge decision stays with the engineering team.
