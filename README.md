# Agentic SDLC starter

Java 25, Spring Boot 4.2, Maven, React 19 and GitHub Actions. One set of standards for GitHub
Copilot, Claude Code and Devin. A small payments example shows the patterns that agents copy.

**The idea:** instruction files guide the agent, and required checks decide what merges.

## Try it

You need JDK 25, Maven 3.9+, Node 22.12+ and Docker.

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
| `backend/src/test/**/ArchitectureTest.java` | Java architecture rules |
| `frontend/eslint.config.js` | React architecture rules |
| `.github/workflows/` | The checks |
| `.github/CODEOWNERS` | Who may change the checks |

## Adopt it

1. Replace `com.example` and the example rules in `docs/standards.md` with your own.
2. Put your teams in `.github/CODEOWNERS`. Each needs write access to the repository.
3. Push, open a pull request and check that `ci-gate` passes.
4. Import `.github/rulesets/main.json` under Settings > Rules > Rulesets. It starts in *evaluate*
   mode, which reports without blocking and needs GitHub Enterprise. Otherwise, change `evaluate`
   to `disabled` before you import it. Set it to *active* when the results look right.
5. Turn on secret scanning and push protection. If you have GitHub Code Security, also add code
   scanning results and the `dependencies` check to the ruleset. They run now but do not block.

## Set up each tool

- **Copilot:** VS Code reads `AGENTS.md` through `.vscode/settings.json`. The cloud agent uses
  `copilot-setup-steps.yml` once that file is on the default branch. Leave Copilot approvals off.
- **Claude Code:** `.claude/settings.json` sets permissions and a hook that protects the guardrails.
  Put rules that developers must not change in managed settings instead.
- **Devin:** install JDK 25, Maven, Node 22 and Docker in its environment. Grant access one repository
  at a time, because its sessions do not inherit the user's own permissions.

## Not included

- Authentication. **The example API is open.** Add your identity provider before you deploy anything.
- Protection against duplicate submissions. A real payment API needs idempotency keys.
- Contract tests, browser end-to-end tests, SonarQube and deployment workflows.
