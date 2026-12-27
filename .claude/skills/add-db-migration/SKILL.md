---
name: add-db-migration
description: Change the relational schema safely with Flyway on Postgres, Oracle and SQL Server. Use for any new table, column, index, constraint or data fix.
---

# Add a database migration

1. Find the highest version in `backend/src/main/resources/db/migration/`. Use the next number.
2. Create the same file name in all three folders: `V002__add_payment_reference.sql`.
3. Never edit a migration that is already on `main`.
4. Use the matching types:

   | Meaning | postgresql | oracle | sqlserver |
   |---|---|---|---|
   | Text | `varchar(n)` | `varchar2(n)` (`varchar2(n char)` for non-ASCII) | `varchar(n)` (`nvarchar(n)` for non-ASCII) |
   | Money | `numeric(19, 4)` | `number(19, 4)` | `decimal(19, 4)` |
   | Instant | `timestamp(6) with time zone` | `timestamp(6) with time zone` | `datetimeoffset(6)` |
   | Add a column | `add column x ...` | `add x ...` | `add x ...` |

   Oracle treats an empty string as null, so do not rely on the difference.
5. Name every constraint and index, so that later migrations can refer to them.
6. **Destructive changes take two releases.** First add the new structure and write to both. Remove
   the old structure in a later release, once nothing reads it.
7. For a large table, state the expected row count, lock and duration in the PR. Oracle and SQL
   Server need different options for online index builds. Ask the DBA rather than guessing.
8. Extend the repository contract test, then run `scripts/check-migrations.sh` and `mvn verify`.

The default build tests Postgres. To test the others locally:

```
mvn test-compile failsafe:integration-test failsafe:verify -Dit.groups=oracle -Dit.excludedGroups=
mvn test-compile failsafe:integration-test failsafe:verify -Dit.groups=sqlserver -Dit.excludedGroups=
```
