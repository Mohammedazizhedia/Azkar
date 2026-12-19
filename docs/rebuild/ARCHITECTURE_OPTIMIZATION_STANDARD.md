# Architecture & Optimization Standard

**Status:** Mandatory design and review contract for the clean rebuild  
**Baseline:** `main@189c471dcf6932bc8c57a896dddc6657093b8651`  
**Scope:** Android/Kotlin implementation first; platform-neutral contracts where practical. HarmonyOS/ArkTS remains a separately verified deliverable.

## 1. Non-negotiable quality objective

Optimization must be designed into each layer and demonstrated with evidence. No optimization may silently remove, weaken, or change an existing user-visible behavior, data guarantee, offline capability, accessibility requirement, or security boundary.

The objective is balanced quality: responsiveness, low resource use, reliability, security, maintainability, compatibility, and functional parity. Do not optimize a single benchmark at the expense of the system.

## 2. Required review dimensions

| Dimension | Mandatory design checks | Evidence expected |
|---|---|---|
| Architecture | Clear domain/data/presentation/platform boundaries; dependency direction; no cyclic feature dependencies; explicit ownership | Module/dependency graph, architecture tests |
| Runtime performance | Avoid main-thread I/O, blocking work, redundant computation, unbounded work and avoidable allocations | Macrobenchmark/trace where feasible; cold/warm start and interaction measurements |
| Compose/UI | Stable state ownership, lifecycle-aware collection, bounded recomposition, lazy rendering for long lists, adaptive layouts | Compose tests, recomposition/trace inspection for hotspots |
| Memory | Bounded caches, lifecycle-safe references, streaming large content, no retained Activity/context leaks | Heap/profile checks on high-risk flows |
| CPU/battery | Coalesced work, bounded polling, cancellable jobs, scheduled rather than continuous background work | Background-work audit and battery-impact checks |
| Storage/database | Transactional writes, indexes justified by query plans, bounded migrations, corruption recovery, no main-thread disk access | Migration/DAO tests, query measurements, backup/restore tests |
| Network/sync | Offline-first source of truth, retry/backoff, idempotency, cancellation, bounded payloads, conflict policy | Deterministic fake-network tests and sync recovery tests |
| Security/privacy | Least privilege, encrypted sensitive data, Android Keystore-backed keys, no secrets in logs, safe import parsing | Threat model, security tests, dependency review |
| Reliability | Explicit error states, recoverability, atomic updates, idempotent migration, no silent data loss | Fault-injection and restart/recovery tests |
| Accessibility/localization | RTL/LTR, scalable typography, contrast, semantics, touch targets, Arabic shaping/diacritics | Automated accessibility checks plus manual screen review |
| Compatibility | Phone/tablet responsive behavior, API-level coverage, platform-specific adapters | API/device matrix and physical acceptance |
| Maintainability | Small cohesive components, documented contracts, testable pure logic, controlled dependencies | Architecture review, testability and complexity review |

## 3. Performance budgets and measurement policy

Do not invent pass thresholds before measuring the existing baseline and agreeing on representative devices. First establish repeatable baselines for:
- cold and warm launch;
- navigation and primary interaction latency;
- long-list scroll smoothness and dropped frames;
- memory at idle and during large-content operations;
- database read/write latency;
- startup and background battery/network activity;
- import/export duration and peak memory for realistic package sizes.

For each metric, record device/API level, build type, test scenario, sample count, median and tail latency where meaningful. Compare before/after under the same conditions. A change is not an optimization merely because the code looks shorter or a microbenchmark improves.

## 4. Mandatory architecture gates

A component cannot be migrated until its review records:
1. Single responsibility and owning layer/module.
2. Inputs/outputs and stable domain contract.
3. State owner, lifecycle, threading and cancellation behavior.
4. Persistence/network/security boundaries, if applicable.
5. Error, empty, loading and recovery behavior.
6. Call sites and downstream dependencies.
7. Existing behavior/parity checklist.
8. Unit/integration/UI regression tests appropriate to risk.
9. Performance/resource implications and measurement plan.
10. Accessibility, RTL/LTR and adaptive-layout implications.

Any unresolved data-loss, security, identity, or functional-parity risk blocks migration.

## 5. Optimization rules by layer

### Domain
- Keep business rules deterministic and independent of Android framework types.
- Prefer immutable value models and explicit result/error contracts.
- Avoid duplicate business rules across UI, repositories and workers.

### Data
- Repository interfaces own source-of-truth policy; data sources own transport/storage details.
- Use transactions and atomic replacement for multi-record changes.
- Keep user-owned progress/preferences separate from replaceable source content.
- Make migrations versioned, idempotent, observable and reversible where possible.
- Stream or page large content; never load unbounded data onto the main thread.

### Presentation
- Screen state is explicit and lifecycle-aware.
- UI events do not directly perform blocking I/O.
- Long collections use lazy containers with stable keys.
- Keep visual tokens centralized; no scattered hard-coded design values.
- Preserve RTL semantics and test tablet/phone breakpoints.

### Platform and background work
- Isolate Android-specific services behind interfaces.
- Every coroutine/job has an owner, cancellation policy and bounded lifetime.
- Use OS scheduling for deferrable work; avoid persistent polling.
- HarmonyOS equivalents require separate implementation and test evidence, not assumed parity.

## 6. Security and data-safety gates

- No plaintext secrets, credentials, private keys, or sensitive user data in logs or repository.
- Encryption design must distinguish data-at-rest, key management, backup, and sync transport.
- Key loss, app reinstall, restore, device migration, and corrupted storage need explicit behavior.
- Importers must enforce file-size, entry-count, decompression, nesting and field-length bounds.
- Unknown or malformed input fails safely with actionable diagnostics; never partially overwrite trusted content.
- User progress, custom groups, edits, notes, favorites, and settings must not be overwritten by content refresh.

## 7. Verification and change control

- Every migration batch includes tests and a feature-parity delta.
- Run checks on the exact commit being evaluated; record command/workflow, result and SHA.
- Keep CI evidence separate from physical-device evidence.
- No APK/build work until separately authorized; Debug only if later authorized. Release remains prohibited.
- A failed or unmeasured optimization is not marked complete.
- Preserve a rollback path for data migrations and high-risk architectural changes.

## 8. Acceptance checklist

A candidate passes only when all applicable checks are evidenced:
- [ ] Functional behavior preserved or approved change explicitly recorded.
- [ ] Architecture ownership and dependency direction accepted.
- [ ] Correctness tests pass, including regression and failure-path tests.
- [ ] No main-thread blocking I/O or unbounded work introduced.
- [ ] Performance/resource impact measured or documented as not applicable with rationale.
- [ ] Storage, migration, offline and recovery behavior verified where applicable.
- [ ] Security/privacy review completed where applicable.
- [ ] RTL/LTR, accessibility and adaptive layout verified where applicable.
- [ ] Exact-commit CI evidence recorded.
- [ ] Device acceptance recorded separately when required.

This standard is mandatory for all workstreams, including MainActivity decomposition, prayer, Quran, daily plan, adhkar/content, widgets, settings, import/export, sync and platform adapters.
