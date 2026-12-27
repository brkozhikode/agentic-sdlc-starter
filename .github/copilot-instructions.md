# Copilot instructions

Follow `AGENTS.md` at the root of this repository.

When reviewing a pull request, look for what the automated checks cannot see:

- Behaviour that does not match the acceptance criteria in the linked issue.
- Tests that run code but would still pass if the behaviour were wrong.
- A check that was weakened: skipped tests, lower thresholds, lint suppressions.
- Money held as a float or a JavaScript number.
- SQL that behaves differently on Postgres, Oracle and SQL Server.
- Secrets, or client data in tests and logs.

Cite the rule ID from `docs/standards.md` where one applies. Do not comment on formatting.
