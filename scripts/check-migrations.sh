#!/usr/bin/env bash
# DB-01: migrations on the base branch never change. DB-03: every engine has every migration.
# Usage: scripts/check-migrations.sh [base-ref]
set -euo pipefail
cd "$(dirname "$0")/.."

base="${1:-origin/main}"
root="backend/src/main/resources/db/migration"
engines=(postgresql oracle sqlserver)
failed=0

changed=""
if [[ "$base" =~ ^0+$ ]]; then
  echo "First push: there is no earlier history to compare with"
else
  merge_base="$(git merge-base "$base" HEAD)"
  changed="$(git diff --no-renames --name-only --diff-filter=MD "$merge_base" -- "$root")"
fi
if [[ -n "$changed" ]]; then
  echo "DB-01: these migrations are already on $base and must not change:"
  echo "$changed"
  failed=1
fi

names="$(find "$root" -name '*.sql' -exec basename {} \; | sort -u)"
for name in $names; do
  for engine in "${engines[@]}"; do
    if [[ ! -f "$root/$engine/$name" ]]; then
      echo "DB-03: $name is missing for $engine"
      failed=1
    fi
  done
done

[[ $failed -eq 0 ]] && echo "Migrations OK"
exit "$failed"
