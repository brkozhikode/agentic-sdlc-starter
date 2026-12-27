# Agent instructions

Read by GitHub Copilot, Claude Code and Devin. Keep it short: detail belongs in
`docs/standards.md`, and step-by-step procedures belong in `.claude/skills/`.

## Commands

| Task | Backend (`backend/`) | Frontend (`frontend/`) |
|---|---|---|
| Format | `mvn spotless:apply` | `npm run format` |
| Fast tests | `mvn test` | `npm test` |
| Everything CI checks | `mvn verify` (needs Docker) | `npm run verify` |
| Mutation tests | `mvn test-compile org.pitest:pitest-maven:mutationCoverage` | `npm run test:mutation` |

Run the "everything" command for each side you changed before saying the work is done.
If you cannot run it, say so in the PR. Never claim a check passed that you did not run.

## Structure

- Backend: `api` -> `application` -> `domain`. `infrastructure` implements interfaces from `domain`.
- Frontend: `src/app` -> `src/features/<name>` -> `src/shared`. Features never import each other.
- Migrations: `backend/src/main/resources/db/migration/{postgresql,oracle,sqlserver}`.

## Rules

1. Write or change a test for every change in behaviour. Start from the acceptance criteria.
2. For a bug, first write a test that fails because of the bug.
3. Never edit or delete a migration that is already on `main`. Add a new one.
4. Money is `BigDecimal` in Java and a string in JSON and TypeScript. Never a float or a number.
5. Never weaken a check to make a build pass: no skipped tests, lowered thresholds, lint
   suppressions, or edits to `ArchitectureTest.java` and `eslint.config.js`. Stop and ask.
6. No secrets, client data or production data in code, tests, prompts or logs.
7. A new dependency, a new pattern or a broken rule in `docs/standards.md` needs a human decision.
   Propose an ADR in `docs/adr/` and stop.
8. Keep each PR to one purpose. State which AI tool was used in the PR template.

## Skills

| When you need to | Use |
|---|---|
| Add or change a REST endpoint | `.claude/skills/add-rest-endpoint/SKILL.md` |
| Change the database schema | `.claude/skills/add-db-migration/SKILL.md` |
| Add a user interface feature | `.claude/skills/add-react-feature/SKILL.md` |
