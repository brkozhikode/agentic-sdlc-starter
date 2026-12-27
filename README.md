# Agentic SDLC starter

Java 25, Spring Boot 4.2, Maven, React 19 and GitHub Actions. A small payments example shows the
patterns that agents copy, and how a service uses the shared
[engineering standards](https://github.com/brkozhikode/engineering-standards) with GitHub Copilot,
Claude Code and Devin.

**The idea:** instruction files guide the agent, and required checks decide what merges.

## Try it

You need JDK 25, Maven 3.9+, Node 22.12+ and Docker, and a GitHub token that can read packages. See
step 1 of the
[onboarding guide](https://github.com/brkozhikode/engineering-standards/blob/main/docs/onboarding.md).

```
cd backend  && mvn verify
cd frontend && npm ci && npm run verify
```

## Where things are

| Path | Purpose |
|---|---|
| `AGENTS.md` | Instructions for every agent. `CLAUDE.md` imports it |
| `.claude/skills/` | Procedures that all three tools read |
| `docs/standards.md` | Each rule, its reason and what enforces it |
| `backend/pom.xml` | Inherits the build checks and architecture rules from `standards-parent` |
| `frontend/eslint.config.js` | Uses the UI rules from `@brkozhikode/eslint-config` |
| `.github/workflows/ci.yml` | Calls the shared checks |
| `.github/CODEOWNERS` | Who may change the checks |

Most of the agent files, `docs/standards.md` and part of `AGENTS.md` and `CODEOWNERS` are maintained in
`engineering-standards`. CI fails if they are edited here.

## Set up each tool

- **Copilot:** VS Code reads `AGENTS.md` through `.vscode/settings.json`. The cloud agent uses
  `copilot-setup-steps.yml` once that file is on the default branch. Leave Copilot approvals off.
- **Claude Code:** `.claude/settings.json` sets permissions and a hook that protects the guardrails.
  Put rules that developers must not change in managed settings instead.
- **Devin:** install JDK 25, Maven, Node 22 and Docker in its environment, and give it a token that can
  read packages. Grant access one repository at a time, because its sessions do not inherit the
  user's own permissions.

## Not included

- Authentication. **The example API is open.** Add your identity provider before you deploy anything.
- Protection against duplicate submissions. A real payment API needs idempotency keys.
- Contract tests, browser end-to-end tests, SonarQube and deployment workflows.
