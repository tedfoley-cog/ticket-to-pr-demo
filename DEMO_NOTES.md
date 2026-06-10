# Demo Cheat Sheet — Ticket-to-PR

## Setup (do this before joining the call)
- [ ] Confirm the Jira → Devin integration is connected and ticket **GTM-64** is open (status reset to a not-started column if you re-run).
- [ ] Have two tabs ready: the repo (`tedfoley-cog/ticket-to-pr-demo`) and the Devin session.

## Demo Flow
1. Open **GTM-64** in Jira and read the acceptance criteria + Definition-of-Done reference — this is the "small requirement" the team starts from.
2. **Trigger:** in a fresh Devin session, prompt: *"Implement Jira ticket GTM-64 in tedfoley-cog/ticket-to-pr-demo. Follow docs/DEFINITION_OF_DONE.md and docs/TEAM_ENGINEERING_RULES.md, pass the coverage and security gates, and open a PR."*
3. Talking point: Devin reads the ticket **and the DoD/team rules as knowledge** — output is validated against the DoD before a PR, not just generated.
4. Watch the gates run live: `mvn verify` (coverage) passes, then `mvn -Psecurity spotbugs:check` flags the **SQL injection (CWE-89)** — Devin remediates it (parameterized query) and the gate goes green. This is the Veracode/security-remediation story.
5. Talking point: thresholds live in the integrations (coverage in `pom.xml`, Sonar gate on the server, security policy in the SAST gate) — change them there and it flows through; org rules come in as knowledge.
6. Open the resulting **PR**: CI is green, **Devin Review** has posted an automated review — emphasize the human still reviews and merges (governance stays with the team). Optional: show the Docker image build in CI for container validation.
