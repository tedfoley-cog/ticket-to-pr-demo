# Implementation Plan — Ticket-to-PR Demo

> This is the scaffold ("before") state for a live Devin demo. Devin is the runtime: at
> demo time a live Devin session reads a Jira ticket and drives the work end-to-end. This
> repo is only the starting point.

## 1. What the demo proves

An enterprise engineering team can take a single requirement from their tracker (Jira/ADO),
hand it to Devin, and get back a **validated, CI/CD-ready pull request** — not just raw code.
Devin reads the ticket and the team's Definition of Done, generates the feature plus tests,
runs the same quality and security gates the team already uses, remediates a critical
vulnerability it finds along the way, and opens a PR for a human to review and merge.
Governance stays with the humans; Devin accelerates the engineering.

## 2. What Devin does live (one sentence)

Devin reads Jira ticket **GTM-64**, implements the account-statement endpoint with tests,
passes the coverage gate, finds and fixes a seeded SQL-injection flaw to clear the security
gate, and opens a CI/CD-ready PR for human review.

## 3. Stack and rationale

| Choice | Why | Source |
|---|---|---|
| Java 17 + Spring Boot 3.2 | Mainstream enterprise stack; matches a Veracode/Jenkins/Sonar shop | Spring Boot 3 requires Java 17 — https://docs.spring.io/spring-boot/system-requirements.html |
| Maven | Standard enterprise build; first-class Sonar/JaCoCo/SpotBugs integration | — |
| H2 in-memory DB | Runs with zero setup so the demo is genuinely runnable | https://www.h2database.com/ |
| JaCoCo (`jacoco:check`) | Real, runnable **coverage quality gate** that fails the build below threshold | https://www.jacoco.org/jacoco/trunk/doc/check-mojo.html |
| SpotBugs + FindSecBugs (`spotbugs:check`) | Real, runnable **SAST security gate**; detects the seeded SQL injection (stands in for Veracode locally) | https://find-sec-bugs.github.io/ ; https://spotbugs.readthedocs.io/ |
| SonarQube Maven scanner | Represents the enterprise quality gate where thresholds flow through the integration (`sonar.qualitygate.wait`) | https://docs.sonarsource.com/sonarqube-server/latest/analyzing-source-code/scanners/sonarscanner-for-maven/ |
| Veracode Pipeline Scan (Jenkinsfile stage) | Ties to the customer's current world (Veracode + Jenkins); the runnable local stand-in is FindSecBugs | https://docs.veracode.com/r/c_about_pipeline_scan |
| GitHub Actions | Produces the actual green check on the PR | — |
| Dockerfile + Trivy (optional) | Optional container build + image scan (container scanning came up) | https://aquasecurity.github.io/trivy/ |

## 4. Repo layout

```
ticket-to-pr-demo/
  pom.xml                       Maven build: Spring Boot, JaCoCo gate, SpotBugs+FindSecBugs (security profile)
  Dockerfile                    Container image build (optional container-validation thread)
  Jenkinsfile                   Customer-world pipeline (Build -> Sonar gate -> Veracode -> Docker -> Trivy)
  sonar-project.properties      Sonar scanner config (quality gate integration)
  spotbugs-security-include.xml FindSecBugs include filter (security detectors)
  .github/workflows/ci.yml      CI: build+test+coverage, SAST report, docker build
  docs/
    IMPLEMENTATION_PLAN.md      This file
    DEFINITION_OF_DONE.md       Team DoD — provided to Devin as knowledge/context
    TEAM_ENGINEERING_RULES.md   Org-specific rules — provided to Devin as knowledge/context
    flowchart.html / .png       Demo flow diagram
  src/main/java/com/example/accountservice/
    AccountServiceApplication.java
    domain/Account.java, Transaction.java          JPA entities
    repository/AccountRepository.java              Spring Data JPA (clean)
    repository/TransactionJdbcRepository.java      Legacy JdbcTemplate search -- SEEDED SQL INJECTION
    service/AccountService.java, TransactionService.java
    web/AccountController.java                      GET /api/accounts, /api/accounts/{id}
    web/TransactionController.java                  GET /api/transactions/search?merchant= (vulnerable)
    web/dto/AccountResponse.java, TransactionResponse.java
    web/error/ApiExceptionHandler.java, NotFoundException.java
  src/main/resources/
    application.yml, data.sql
  src/test/java/...             Tests for the existing code (baseline coverage >= gate)
```

The account-statement feature from GTM-64 is **intentionally not implemented** — that is the
live work. The `statement` controller/service/DTO do not exist in the scaffold.

## 5. Flowchart outline

Nodes: Jira Ticket (GTM-64) -> Prompt Devin -> Read Ticket + DoD Knowledge -> Generate Code +
Tests -> Run Local Gates -> {Coverage Gate (JaCoCo), Security Gate (SpotBugs/FindSecBugs)} ->
Remediate SQL Injection -> Open Pull Request -> CI/CD (Build, Sonar, Veracode, Docker) ->
Devin Review + Human Review -> Human Merges. Edges show the validate-before-PR loop.

## 6. Runtime plan

- `mvn -B verify` — compiles, runs tests, enforces the JaCoCo coverage gate. Green on the scaffold.
- `mvn -B -Psecurity spotbugs:check` — the security gate. **Fails on the scaffold** because of the
  seeded SQL injection; this is the live red→green moment Devin drives.
- `mvn -B spring-boot:run` then `curl http://localhost:8080/api/accounts` — the app runs.
- CI runs build+coverage and a (non-blocking) SAST report so the scaffold's checks are green.

## 7. Visual artifact plan

Primary visual = **the flowchart** (Step 5a tier 1) plus the **PR itself** (tier 2, the use
case's native output) and the **gate output in the terminal/CI** (coverage %, SAST finding).
No live dashboard: this is a one-shot ticket→PR transformation whose result is a PR, so it
fails the Dashboard Decision Gate. Building one would be wasted effort.

## 8. CI plan

`.github/workflows/ci.yml`: (1) `build` job — JDK 17, `mvn -B verify`, upload JaCoCo report;
(2) `security` job — `mvn -B -Psecurity spotbugs:spotbugs`, upload the SpotBugs/SARIF report
(informational so the scaffold stays green; the enforcing `spotbugs:check` is what Devin runs
on its PR branch); (3) `docker` job — `docker build` to validate the image. Kept lean.

## 9. Risks and unknowns

- SonarQube and Veracode need a server/credentials, so they are represented as the
  integration/CI layer (config + Jenkinsfile), not run live. The **runnable** stand-ins are
  JaCoCo (coverage) and SpotBugs/FindSecBugs (SAST). Called out in the README.
- The seeded SQL injection makes `spotbugs:check` fail by design; the scaffold's required CI
  checks stay green because the CI SAST step is report-only. The enforcement is what Devin's
  PR turns green.
