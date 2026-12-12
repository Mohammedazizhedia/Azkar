# Clean Rebuild Protocol

## Purpose
Create one maintainable Azkar codebase from validated source work without carrying forward accidental complexity, stale implementations, or unverified assumptions.

## Source control boundaries
- Source baseline: `main@189c471dcf6932bc8c57a896dddc6657093b8651`.
- Rebuild branch: `rebuild/clean-application-2026-12-11`.
- Treat `main`, legacy branches, and old PR heads as read-only evidence during review.
- All rebuild edits land only on the rebuild branch until a reviewed integration decision says otherwise.

## Mandatory double revision
For each candidate file or cohesive feature:
1. Identify its origin commit/branch/PR and compare it with the source baseline.
2. Inspect implementation, callers, data contracts, dependencies, tests, and CI evidence.
3. Review competing versions and identify the actual behavioral differences.
4. Pass A records technical correctness and provenance.
5. Pass B checks architecture compatibility, regression exposure, user requirements, and verification coverage.
6. Record `ACCEPT`, `REWORK`, `REJECT`, or `DEFER` plus evidence in the migration ledger.
7. Only then may an item be migrated or reconstructed.

## Migration rules
- Never copy an entire PR merely because it is newer or larger.
- Never replace a working source file without preserving its behavior and testing its callers.
- Keep data/schema migrations separate from UI-only changes.
- Keep content provenance and user data immutable unless a reviewed migration explicitly requires transformation.
- Split large entry-point files only after mapping responsibilities and navigation/service dependencies.
- Migrate in small, reversible, dependency-ordered batches.

## Quality gates
- Exact-commit compilation and tests.
- Regression tests for every migrated behavior.
- Static analysis/lint and architecture boundary checks.
- Feature parity matrix against the source baseline.
- RTL, accessibility, offline behavior, persistence, and phone/tablet review.
- Device acceptance is recorded separately from CI.
- Debug-only build policy; Release remains prohibited unless separately approved.

## Retirement gate
No legacy deletion until the clean rebuild passes technical and functional acceptance, required device checks are recorded, and an intact archive is verified. The old source remains available for forensic comparison until then.


## Architecture and optimization review (mandatory)
Before an item enters migration, apply `docs/rebuild/ARCHITECTURE_OPTIMIZATION_STANDARD.md`. Review architecture ownership, dependency direction, state/lifecycle/threading, memory, CPU/battery, storage/database, network/offline behavior, security, reliability, accessibility, RTL/LTR and adaptive layouts. Include a behavior-parity checklist, tests and a measurement plan. Numeric performance budgets must come from reproducible baseline measurements, not guesses. Any unresolved data-loss, security or functional-parity risk blocks migration.
