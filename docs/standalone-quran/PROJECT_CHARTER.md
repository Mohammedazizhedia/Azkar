# Azkar Quran — Replacement Reader and Standalone Build Charter

## Product decision
Build the next-generation Quran/Mushaf experience as the future replacement for the current Quran reader inside Azkar. The same canonical Quran implementation must also be independently buildable as a separate Android application on demand. The standalone build is a testing/use option, not a divergent second codebase.

## Delivery architecture
- Develop on `standalone-quran-app`; preserve `main` until quality gates pass and the user explicitly approves replacement.
- One reusable Quran implementation with two hosts:
  1. Azkar host: existing app identity, navigation, settings, storage and **existing Azkar calendar/time/date system**.
  2. Standalone host: independent application identity, lifecycle, storage namespace, database/preferences and its own calendar/time adapter.
- The shared Quran domain must not depend on either host. Host-specific integrations are adapters.
- Do not create a second calendar/time engine inside Azkar. All Azkar-host Quran awrad, khatma, memorization/revision schedules and reminders delegate to the existing Azkar calendar/time source.
- The standalone host must operate without Azkar installed or running. It may reuse an extracted shared calendar component only through a clean dependency, not an Azkar runtime dependency.
- Keep the current Mushaf intact as rollback until acceptance. Do not delete or overwrite it early.
- Verify standalone application ID before implementation; `ai.bfb.azkar.quran` is only a candidate.
- Do not build APKs, run emulators, or start device sessions unless explicitly requested.

## Required Azkar integration
Preserve and improve all verified existing Mushaf capabilities: reader, data, navigation, study, audio, sharing, downloads, settings and offline behavior.
- Quran awrad and daily reading goals must appear in the existing Azkar daily plan without a duplicate Quran plan.
- Awrad, khatma, memorization and revision schedules use the existing Azkar calendar/time system.
- Preserve Azkar navigation, lifecycle, design conventions and user data. Migrate bookmarks, last position, reading sessions/progress, notes/reflections, awrad plans, khatma and preferences safely.
- Keep Azkar-specific daily plan and calendar adapters outside the reusable Quran core.
- New reader becomes the default only after explicit approval; old reader remains rollback until stability is demonstrated.

## Standalone host
- Separate application ID, name/icon, storage namespace, preferences/database, notifications/workers and version/build identity.
- Installs, launches and operates without Azkar.
- Uses the same Quran feature implementation and content contracts.
- Provides a Quran-only awrad/khatma/calendar experience through its own adapter.
- Dedicated build task/variant; APK is not produced unless explicitly requested.

## Product scope
- Verified Hafs text and 604-page Madinah Mushaf; page/text modes; normal/expanded/focus display; navigation/search/bookmarks/last position/progress.
- Reader typography, page ornaments/frame, responsive phone/tablet and landscape layouts, accessible RTL.
- Ayah/word selection, notes/reflections, multi-ayah share and preview.
- Quran encyclopedia: verified tafsir editions, translations, word meanings/roots, difficult words, tajweed, grammar/i'rab, asbab al-nuzul, similar ayat and approved study resources.
- Recitation catalog, riwaya metadata, player, queues, repeat, reliable timing, downloads and offline playback subject to rights.
- Memorization/revision/tasmee': page/word masking, reveal-on-tap, partial masking, randomized tests, user recording and cautious text comparison. Generic speech recognition must not be presented as precise tajweed assessment.
- Quran awrad center: multiple daily/weekly/custom plans by page/juz/hizb/surah/ayah; scheduling; actual progress; multi-session resume; khatma; completion history; controlled catch-up; reminders and reports.
- Content/download center with source, edition, license, coverage, checksum, integrity, retry/resume/cancel and storage controls.

## Future synchronization — planned, not currently implemented
- Future goal: continue reading Quran and Azkar on another device from the latest successfully synchronized state.
- Design stable IDs, schema versions, append-only reading/attempt/completion events, durable local queues, idempotent retries, conflict rules, tombstones, export/import and migration now.
- Future sync scope may include reading position/sessions, awrad, khatma, memorization/revision, bookmarks, notes and explicitly approved Azkar progress.
- Local-first and offline use remain complete. Sync is opt-in; no account or cloud provider is required by the current scope.
- Azkar and standalone data remain separate by default. Cross-host linking/import is explicit and user-controlled.
- Sync progress metadata, not large page/audio/tafsir binaries. Each device independently downloads and verifies authorized packages.
- Provider selection, threat model, encryption/key management, privacy terms, deletion and data residency require a separate decision and approval before network sync implementation.

## Content and trust rules
- Quran text, ayah boundaries, page mapping and canonical ordering are immutable and source-pinned.
- Optional datasets remain isolated by type, edition, language, source, version, license and checksum.
- No fabricated tafsir, attribution, recitation, timing, virtue or metadata.
- Clearly distinguish bundled, downloadable, synchronized metadata and external-link content.
- Do not redistribute datasets or audio unless applicable licenses permit it.

## Compatibility
Android phones and tablets, portrait/landscape, light/dark, RTL, offline-first, no Google services. Primary device acceptance: Huawei MatePad 2023 / HarmonyOS 4.2.

## Quality gates
- Full source/dependency audit and feature parity matrix.
- Quran data audit: 114 surahs, 6,236 ayahs, 604 pages, ordering/mapping and documented exceptions.
- Package audit: metadata, coverage, hashes, license, install/remove and offline/recovery behavior.
- Azkar integration audit: existing calendar/time reuse, daily plan, migration and rollback.
- UI/functional audit: responsive layout, gestures, accessibility, navigation, audio, study, share and downloads.
- Both hosts compile/test; unit tests, lint, dependency/license/security review and performance measurements.
- No APK/emulator unless requested. No main merge without explicit approval.

## Definition of done
One canonical Quran implementation that preserves current capabilities, adds approved Quran encyclopedia/awrad/memorization features, integrates with the existing Azkar calendar and daily plan, independently runs as a standalone app, safely migrates user data, and is ready for optional future sync without requiring it. Replacement and main merge happen only after all gates and explicit user approval.
