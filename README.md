# Ticket-to-PR Demo

From a single Jira requirement to a validated, CI/CD-ready pull request — with the human still reviewing and merging.

```mermaid
flowchart TD
  JIRA[Jira Ticket GTM-64]
  PROMPT[Prompt Devin]
  READ[Read Ticket and DoD Knowledge]
  IMPL[Generate Code and Tests]
  GATES{Validate Before PR}
  COV[Coverage Gate - JaCoCo]
  SAST[Security Gate - FindSecBugs]
  FIX[Remediate SQL Injection]
  PR[Open Pull Request]
  CI[CI - Build, Sonar, Veracode, Docker]
  REVIEW[Devin Review and Human Review]
  MERGE[Human Merges]

  JIRA --> PROMPT --> READ --> IMPL --> GATES
  GATES --> COV
  GATES --> SAST
  SAST -->|critical finding| FIX
  COV --> PR
  FIX --> PR
  PR --> CI --> REVIEW --> MERGE
```

Interactive version: [`docs/flowchart.html`](docs/flowchart.html)

<details>
<summary>Flowchart (PNG)</summary>

![Ticket-to-PR demo flow](docs/flowchart.png)

</details>

## What this demo shows

An enterprise team takes a requirement from their tracker and hands it to Devin. Devin reads
the ticket **and the team's Definition of Done**, generates the feature with tests, and then
**validates the output before opening a PR** — it runs the coverage quality gate and a security
(SAST) gate, finds and remediates a critical SQL-injection flaw, and only then opens a
pull request. Governance stays with the humans: Devin Review adds an automated review pass and
a person reviews and merges.

## What Devin does live

In a live Devin session, Devin reads Jira ticket **GTM-64** ("Add account statement export
endpoint"), implements `GET /api/accounts/{id}/statement` with web-layer and unit tests, and
runs the local gates: the JaCoCo **coverage gate** (`mvn verify`, fails under 80%) and the
SpotBugs + FindSecBugs **security gate** (`mvn -Psecurity spotbugs:check`). The security gate
surfaces a pre-existing **SQL injection (CWE-89)** in the legacy transaction search; per the
Definition of Done ("zero critical/high findings"), Devin remediates it with a parameterized
query. Devin then opens a PR whose CI is green. The audience sees the generated diff, the gate
output (coverage %, the SAST finding going red→green), and the resulting PR with Devin Review
comments.

## How the demo runs

The trigger is an **in-session prompt** to Devin (see `DEMO_NOTES.md`), pointed at Jira
**GTM-64** and this repo. End to end, Devin:

1. Reads GTM-64 from Jira and the Definition of Done + team rules in `docs/`.
2. Generates the statement endpoint, service, DTO, and tests.
3. Runs `mvn -B verify` — build, tests, and the coverage gate.
4. Runs `mvn -B -Psecurity spotbugs:check` — the security gate flags the SQL injection.
5. Remediates the injection (parameterized query) and re-runs the gate until green.
6. Opens a pull request; CI runs and Devin Review posts an automated review.
7. A human reviews and merges.

**Quality / security thresholds:** the coverage threshold lives in `pom.xml`
(`jacoco.line.minimum`), the Sonar quality gate lives on the Sonar server
(`sonar-project.properties`, `sonar.qualitygate.wait`), and the SAST policy is the security
gate — so changing a threshold *flows through the integration*, while org-specific rules are
supplied to Devin as **knowledge** (`docs/TEAM_ENGINEERING_RULES.md`).

### Local development (optional)

```bash
mvn -B verify                      # build, test, coverage gate
mvn -B -Psecurity spotbugs:check   # security gate (fails on the seeded SQL injection)
mvn spring-boot:run                # run the API on :8080
curl 'http://localhost:8080/api/accounts'
curl 'http://localhost:8080/api/transactions/search?merchant=Blue%20Bottle'
```

> The runnable gates are JaCoCo (coverage) and SpotBugs + FindSecBugs (SAST). SonarQube and
> Veracode require a server/credentials, so they are represented as the integration/CI layer
> (`sonar-project.properties`, `Jenkinsfile`) rather than run locally.

## Repo layout

```
pom.xml                          Build + coverage gate + security profile (SpotBugs/FindSecBugs)
sonar-project.properties         Sonar quality-gate integration config
Jenkinsfile                      Enterprise pipeline (Sonar gate + Veracode + Docker + Trivy)
Dockerfile                       Container image (optional container-validation thread)
.github/workflows/ci.yml         CI: build+coverage, SAST report, docker build
docs/
  IMPLEMENTATION_PLAN.md         Research + plan
  DEFINITION_OF_DONE.md          Team DoD — given to Devin as knowledge
  TEAM_ENGINEERING_RULES.md      Org rules — given to Devin as knowledge
  flowchart.html / .png          This flow
src/main/java/com/example/accountservice/
  domain/ repository/ service/ web/   Account + transaction REST API (the "before" state)
src/test/java/...                Tests for the existing code
```

The account-statement feature from GTM-64 is intentionally **not** implemented — that is the
live work Devin performs during the demo.

## Key concepts

| Term | Meaning in this demo |
|---|---|
| Definition of Done | Checklist Devin validates against before opening a PR (`docs/DEFINITION_OF_DONE.md`) |
| Coverage gate | JaCoCo `check` — fails `mvn verify` below 80% line coverage |
| Security gate | SpotBugs + FindSecBugs — fails on SQL injection and similar (stands in for Veracode) |
| Quality gate | SonarQube server-side gate; threshold flows through the integration |
| Devin Review | Automated PR review pass; the human still reviews and merges |
| Knowledge | DoD + org rules provided to Devin as context, applied automatically |
