# Future Quran + Azkar Synchronization — Architecture Plan

## Status
Planned future capability only. No cloud provider, account requirement, network sync implementation, or data transmission is approved by this document.

## Goal
Allow the user to continue Quran reading, awrad, khatma, memorization/revision, and Azkar progress on another device from the latest safely synchronized point, while preserving offline-first operation and user control.

## Product boundaries
- Azkar remains the authority for Azkar-host calendar/time/date calculations and schedules.
- The integrated Quran feature consumes Azkar calendar/time through a host adapter; it must not create a parallel calendar.
- The standalone Quran app owns an independent calendar/time adapter and local schedule.
- Shared Quran domain records must not import Azkar app classes or depend on the Azkar process.
- Azkar and standalone data remain separate by default. Linking, importing, or sharing progress between them requires an explicit user action and clear preview.

## Sync scope
1. Quran reading: last position, page/surah/ayah position, reading sessions, actual progress.
2. Awrad: plan definitions, schedule references, daily target, completion and partial progress.
3. Khatma: target, start/end, current progress and completion history.
4. Memorization/revision: assigned portions, mastery state, review due dates, attempts and user-marked errors.
5. Personal library: bookmarks, notes and reflections.
6. Azkar: user-approved Azkar progress and relevant plan state through its own data contract.
7. Preferences: only explicitly selected portable preferences; device-specific layout/audio/download settings may remain local.

## Data model principles
- Stable IDs for users, installations/devices, plans, sessions, ayah/page targets, bookmarks and notes.
- Schema-versioned records with created/updated timestamps and explicit origin device.
- Append-only session/attempt/completion events where practical; derive totals and dashboards from events.
- Idempotency keys for uploads/retries; server acknowledgements must not duplicate sessions.
- Explicit tombstones for deletions so removed bookmarks/notes/plans do not reappear on another device.
- Store both canonical Quran references (surah/ayah and verified page mapping version) and display position; never rely on page number alone across different Mushaf editions.
- Schedule records carry timezone and schedule semantics. Azkar host calculates using Azkar's existing time/date system; standalone calculates locally. Preserve completed event timestamps as instants and original local-zone context.

## Conflict policy
- Independent records merge automatically.
- Reading sessions and attempts are retained as separate events; aggregates are recalculated.
- Last-position conflicts use latest valid event with deterministic tie-breaking, while keeping per-device recent positions available if needed.
- Bookmark/note edits use record version and conflict copies when concurrent edits would overwrite user text.
- Plan-definition conflicts should preserve both versions or request user choice; never silently replace a plan.
- Completion is based on verified session/event facts, not merely opening a page or receiving a remote state.
- Never reduce a user's achieved progress due to a stale device snapshot.

## Offline and recovery
- Local database is the immediate source of truth for active use.
- Queue changes locally with durable outbox records.
- Retry with exponential backoff and idempotency; pause when offline or battery/network policy requires.
- Sync must resume after process death, app restart, partial transfer and temporary server failure.
- Validate incoming schema, ownership, signatures/integrity and supported versions before applying.
- Keep last successful sync time, pending item count and recoverable error state visible.
- Provide export/backup independent of cloud sync.

## Privacy and security requirements
- No sync until a separate approval and provider/security review.
- Explicit sign-in and device linking; no hidden device fingerprinting.
- TLS in transit; encryption at rest locally and server-side, with key management reviewed before implementation.
- Least-privilege tokens, revocation, device list, sign-out and account/data deletion flows.
- Minimize collected data; no Quran/Azkar reading history in analytics or advertising.
- Explain exactly what syncs, when it syncs, and how to pause, export, or delete it.
- Do not put secrets in APK/source control or embed privileged backend credentials in clients.

## Large content packages
- Do not sync page images, audio files, tafsir archives or large dictionaries as user progress.
- Sync package IDs, editions, versions and integrity metadata; each device downloads from an authorized source and verifies hashes independently.
- Respect each content/audio license and offline terms.

## Phased delivery
- S0: Define stable IDs, schemas, event model, migration and export/import format while keeping everything local.
- S1: Implement local event/session history and crash-safe outbox-ready repository interfaces; no network calls.
- S2: Add user-controlled export/import and conflict preview between Azkar and standalone test profiles.
- S3: Evaluate providers, threat model, privacy policy, cost, data residency, deletion and account lifecycle; obtain approval.
- S4: Implement opt-in sync for reading position and sessions first.
- S5: Extend to awrad, khatma, memorization/revision, bookmarks, notes and approved Azkar records.
- S6: Validate multi-device offline conflicts, migration, restore, revocation, deletion and security.

## Acceptance criteria
- Offline use never depends on sync availability.
- A user can resume from another device after successful sync without losing newer local progress.
- Duplicate retries do not duplicate sessions or completion.
- Concurrent notes/plans do not silently overwrite user-authored content.
- Timezone changes do not rewrite historical completion instants.
- Azkar host schedules use Azkar's existing calendar/time system; standalone remains independent.
- Data can be exported and restored with schema validation.
- Sync can be paused, revoked and deleted by the user.
