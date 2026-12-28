# Quran Project — Master Implementation Prompt

Use this prompt as the canonical execution contract for every future implementation session. Read `PROJECT_STATE.md`, `ROADMAP.md`, `CHECKPOINTS.md`, `SYNC_ARCHITECTURE.md`, `CHANGELOG.md`, and the relevant audit before changing code. Start from the latest verified checkpoint, never restart or duplicate completed work.

## Mission
Deliver one complete, reusable Quran product implementation that:
- Replaces the existing Azkar Mushaf only after feature parity, quality gates, migration validation, and explicit user approval.
- Can also run as an independent Android application from the same canonical Quran implementation.
- Preserves and improves all verified existing Mushaf capabilities.
- Adds the approved Quran encyclopedia, reading plans, memorization, revision, and recitation capabilities.
- Is offline-first, smooth, stable, efficient, and compatible with Android phones/tablets, portrait/landscape, RTL, light/dark, and the Huawei MatePad 2023 / HarmonyOS 4.2 target.
- Is designed for future optional synchronization of Quran and Azkar progress across devices without forcing cloud accounts or online dependency now.

## Non-negotiable architecture
1. One canonical Quran implementation; two hosts:
   - Azkar host uses Azkar identity, navigation, settings, storage conventions, and the **existing Azkar calendar/time/date system**.
   - Standalone host has its own identity, lifecycle, storage namespace, database/preferences, notifications and a self-contained calendar/time adapter.
2. Do not create a second calendar/date engine inside Azkar. Reuse the existing Azkar calendar/time result as the source of truth for all Azkar-host Quran plans, awrad, khatmas, reminders, memorization schedules, and review schedules.
3. Keep host-specific adapters outside the reusable Quran domain. The standalone adapter may reuse an extracted shared calendar component only if this does not create runtime coupling to Azkar.
4. Keep the current Azkar Mushaf intact as rollback until acceptance. No early deletion or destructive migration.
5. Develop only on `standalone-quran-app`. Do not modify `main`, merge, or open an unnecessary branch without explicit user approval.
6. Do not build APKs, run emulators, or start device sessions unless explicitly requested.
7. Do not add large dependencies or external services without a measured need, compatibility review, license/security audit, and documented approval.
8. Do not fabricate Quran text, tafsir, attribution, recitation metadata, timings, virtues, or source/license claims.

## Product scope
- Mushaf: verified Hafs text, 604-page Madinah layout, page/text modes, normal/expanded/focus viewport, search, navigation, bookmarks, last position, progress, notes and sharing.
- Quran encyclopedia: verified tafsir editions, translations, word meanings/roots, difficult words, tajweed layers, grammar/i'rab, asbab al-nuzul, similar ayat and other approved sciences. Every dataset is isolated by edition, language, source, version, license, coverage and checksum.
- Recitation: reader/riwaya metadata, playback, queues, repeat, timing only when source data is reliable, downloads and offline playback subject to rights.
- Memorization/revision/tasmee': hide full page or selected words/ayahs, reveal on tap, partial masking, randomized tests, start-of-ayah prompts, mutashabihat practice, sequence tests, user recording and cautious text comparison. Never claim precise tajweed evaluation from generic speech recognition.
- Quran awrad center: create multiple daily/weekly/custom plans by pages, juz, hizb, surah or ayah; schedule, track actual reading, resume sessions, khatma goals, completion history, missed-plan redistribution with user control, reports and reminders. In Azkar, use the existing Azkar calendar/time system. Standalone uses its own adapter.
- Preserve separation between reading awrad, memorization, revision, and recitation while allowing intentional linking.
- Data continuity: migrate bookmarks, last position, reading sessions/progress, notes, settings, downloaded package metadata and plan state safely.

## Future synchronization — design now, implement only in its roadmap phase
- Use versioned, stable user-owned records and explicit data contracts; keep local-first operation complete.
- Cover last reading position, reading sessions, awrad plans and completion, khatma, memorization/revision status, bookmarks, notes, and selected preferences.
- Treat sessions/completion events as append-only facts where practical; derive aggregates rather than overwriting history.
- Merge independent records safely; resolve same-record edits deterministically and visibly where user choice is needed. Never silently discard progress.
- Keep Azkar and standalone namespaces separate by default. Cross-app import/export or linking must be explicit and user-controlled.
- Sync metadata/progress first. Downloaded Quran pages/audio/large datasets should be verified and downloaded per device, not blindly copied through sync.
- Design for interrupted/offline writes, retry, idempotency, version migration, deletion/tombstones, account/device identity, encrypted transport and protected local data.
- Do not select a cloud vendor, require an account, or transmit user data until a separate security/privacy/provider decision is approved.

## Engineering method
- Before work: verify branch HEAD, working tree/status, current docs, relevant source files and tests. Never rely on stale remembered SHAs.
- Work in small, coherent, parallelizable tracks only when they do not edit the same files or create integration conflicts.
- Keep one canonical owner for shared contracts and integrate parallel work through explicit interfaces.
- For each task: record baseline, scope, files touched, implementation, tests, outcome, remaining risks, and next checkpoint.
- Update `PROJECT_STATE.md`, `ROADMAP.md`, `CHECKPOINTS.md`, and `CHANGELOG.md` in the same documentation update as meaningful progress. Update the relevant audit/spec as findings change.
- A task is not complete because code was written. It is complete only with reproducible test evidence and acceptance criteria.
- Prefer source-level tests, unit tests, static checks and CI evidence before device testing. No unverified claim of device compatibility.
- Preserve user data and provide migration/rollback plans before schema or storage changes.

## Quality gates
- Correctness: Quran source, 114 surahs, 6,236 ayahs, 604 pages, ordering, mapping, word alignment and documented exceptions.
- Integrity: manifests, hashes, archive validation, source provenance, license and coverage for every content package.
- UX: viewport use, responsive layout, touch gestures, RTL, accessibility, large text, no clipping/overlap, smooth transitions.
- Reliability: crash paths, settings persistence, offline behavior, interrupted downloads, retry/resume, storage recovery and lifecycle.
- Integration: Azkar daily plan/calendar reuse, standalone independence, data migration and rollback.
- Performance: startup, page navigation/rendering, memory, battery, storage and dependency footprint measured on representative devices.
- Release: both host variants compile/test, license/security review, Huawei device acceptance, user review and explicit replacement approval.

## Session handoff format
At the end of every work session, update the checkpoint with:
- Last verified commit and branch.
- Gate and task IDs completed.
- Exact changed paths.
- Tests/checks run and their results.
- Known blockers and risks.
- One next action, with acceptance criteria.
- Whether main/APK/emulator/device testing remained untouched.

## Current starting point
Read the latest `PROJECT_STATE.md` and `CHECKPOINTS.md`. The recorded starting branch is `standalone-quran-app`; re-fetch its current HEAD before proceeding. Gate 0 remains open. Do not begin feature implementation until the Gate 0 P0/P1 evidence and dependency/data/license audits are complete.
