# Quran Replacement — Changelog

## 2026-12-28 — Project initialized
- Created isolated workstream on `standalone-quran-app`, based on Azkar `main` commit `773aa85`.
- Initial charter described a permanently separate application; corrected per user clarification.
- No application source code copied or changed yet.
- No APK or emulator run.

## 2026-12-28 — Audit pass 1
- Recorded source-backed inventory of current Mushaf features, stores, workers, data packages, tests and external providers.
- Identified Quranpedia study resources and MP3Quran word/letter/phoneme timing APIs for evaluation.
- Recorded stale documentation conflicts, audio-rights questions, Content Sync obligations, and Azkar-only coupling to resolve.
- Gate 0 remains open; no source code copied, no APK, no emulator, no changes to `main`.

## 2026-12-28 — Product direction corrected and confirmed
- New Mushaf replaces the current Azkar Mushaf after completion, quality gates and explicit user approval.
- Full parity with all existing Mushaf features is mandatory; approved new capabilities are added on top.
- Quran routines, targets, progress and completion integrate with the Azkar daily plan.
- Architecture is one reusable Quran implementation with Azkar-integrated and standalone APK hosts.
- Standalone APK is an on-demand build/test option, not a permanently disconnected product.
- Current Mushaf remains intact as rollback until replacement is accepted and stable.

## 2026-12-28 — Current Mushaf and ready-project research (Pass 2)
- Audited the current QVP renderer, page/letter store, installer, text source, study/audio/share stores, daily-plan contracts and related tests.
- Confirmed the canonical Penpot-ready Quran Reader board, component board, tokens, Mushaf preview and approved frame asset are already in the repository.
- Compared WARATTIL, Mushaf Imad, Quran for Android and Quran.ws. Decision: retain QVP as the primary renderer; use other apps as references, subject to their distinct code/data licenses.
- Recorded current reader completion gaps: viewport utilization, exact page/word data verification, study/audio package rights and acceptance, share, privacy, daily-plan end-to-end flow, accessibility and device validation.
- Identified architecture blocker: Quran implementation is not yet extracted from the monolithic `:androidApp` into reusable modules.
- No application source code copied, no APK, no emulator and no changes to `main`.

## 2026-12-28 — Closed plan, calendar reuse and sync-ready design
- Added canonical master implementation prompt, checkpoint/handoff ledger and future synchronization architecture.
- Expanded closed roadmap to include awrad center, khatma, memorization/revision/tasmee', Azkar calendar reuse and sync-readiness.
- Confirmed Azkar host must reuse the existing Azkar calendar/time/date system; no duplicate calendar.
- Confirmed standalone host has its own independent calendar/time adapter and data namespace.
- Future Quran + Azkar sync is planned as opt-in and local-first; no cloud provider, account requirement or network sync implementation is included.

## 2026-12-28 — Gate 0 audit pass 3
- Re-verified branch baseline and inspected Gradle module configuration, Android app dependencies and QVP pin.
- Confirmed current module graph contains only `:core-domain` and `:androidApp`; there is no standalone host or reusable Android Quran feature module yet.
- Traced the Azkar calendar/time chain: operational-day resolver, Hijri engine and saved offset, V2 calendar projection, Quran rule repository, session context and existing alarm scheduler.
- Added explicit adapter contract: Azkar-host Quran plans use the existing Azkar date/calendar/reminder system; standalone uses its own adapter without Azkar runtime dependencies.
- Documented the SharedPreferences reflections privacy/migration blocker.
- This pass is source/configuration inspection only. No app source changed, no Gradle build, no APK, no emulator, and no main changes.
