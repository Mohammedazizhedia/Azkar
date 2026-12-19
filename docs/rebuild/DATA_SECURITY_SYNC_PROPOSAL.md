# Azkar Data Security, Backup and Sync — Architecture Proposal

**Status:** requirements and source gap audit; not implemented  
**Scope:** local data protection first, then encrypted backup/sync  
**Source ledger:** `docs/rebuild/FILE_LEDGER.md`

## 1. Current source gap

The current Android source tree does not contain identifiable implementations for:
- SQLCipher or another encrypted database;
- AES-GCM application-level data encryption;
- Android Keystore/HarmonyOS HUKS key wrapping;
- Argon2id/scrypt password derivation;
- an application lock/PIN/biometric gate;
- WebDAV/Nextcloud sync;
- a Cloudflare Worker encrypted relay;
- a dedicated full backup/restore service with versioned encrypted archives.

The current app persists many user-owned values in ordinary SharedPreferences and JSON files. These are app-private but not application-level encrypted.

The current AndroidManifest sets `android:allowBackup="true"` and no explicit backup/data-extraction rules were found in the inspected tree. Android Auto Backup may therefore include eligible SharedPreferences/private files according to platform rules. This must be treated as a privacy review item, not assumed safe.

The build currently targets Android SDK 35, keeps application ID `ai.bfb.azkar`, and does not show a Google Services/Firebase plugin in the inspected Gradle files. Do not change package ID or signing configuration as part of this work.

## 2. Security goals

1. Offline-first operation; no account or network required for normal use.
2. User-owned data encrypted at rest where the product promises encryption.
3. A key hierarchy that supports Android Keystore and a future HarmonyOS HUKS adapter without leaking platform APIs into domain code.
4. Optional app lock, off by default, with biometric/PIN fallback and clear recovery behavior.
5. Encrypted, versioned backup/restore with integrity checks and migration support.
6. WebDAV/Nextcloud synchronization as an optional user-configured transport.
7. Cloudflare Worker, if used, relays only authenticated encrypted blobs/metadata and never receives plaintext content or encryption keys.
8. Sync conflicts are explicit and recoverable; no silent last-write-wins for counters, notes, groups, or plans.
9. A lost/invalid key must not silently reset the user's data.
10. No Google Drive dependency or mandatory Google Play Services.

## 3. Data classification

Classify each store before migration:

- Religious source content and public package metadata.
- Personal counter progress and completion history.
- Personal notes/reflections and custom Dhikr text.
- Favorites, groups, group order, visibility history and plan selections.
- Prayer accountability, missed-prayer reasons, location and calculation preferences.
- Quran position, bookmarks, reflections and downloaded package metadata.
- Widget instances, selected content and display preferences.
- Device-specific permission/URI references and scheduling state.
- Signing keys, encryption keys and authentication tokens (never export as plaintext).

Location, personal notes and prayer accountability should be treated as sensitive user data. Keep source content separate from private user state so source-package updates cannot overwrite personal records.

## 4. Key hierarchy proposal

### Android

- Generate a random data-encryption key (DEK) using a cryptographically secure random source.
- Use AES-256-GCM with a unique nonce per encryption under a given key and authenticated associated data containing record ID, schema version and purpose.
- Wrap the DEK with a non-exportable Android Keystore key. Use hardware-backed protection when available, but support a documented software-backed fallback without claiming hardware security.
- Optional app lock gates access to the wrapped DEK; it is not itself the encryption key.
- If a user-selected recovery passphrase is supported, derive a wrapping key with Argon2id (or a separately reviewed compatible KDF), store salt/parameters, and rate-limit unlock attempts. Never store the passphrase.
- Define key rotation, invalidation and recovery before enabling encryption for existing users.

### HarmonyOS

- Implement a separate HUKS key provider behind the same domain-level key-management interface.
- Do not claim HUKS parity until the ArkTS/ArkUI module and migration/restore behavior are implemented and tested on HarmonyOS 4.2.

## 5. Storage migration

Do not encrypt all existing stores in one destructive rewrite.

1. Inventory every preference file, JSON file, content package, URI reference and user-data owner.
2. Define a versioned encrypted envelope format and integrity metadata.
3. Create a read-old/write-new migration with checksums and a retained rollback copy.
4. Migrate one bounded store at a time; verify decode equality before switching the active reader.
5. Make migration idempotent and resumable after process death.
6. Do not delete plaintext source until encrypted copy, restore and rollback tests pass and the user-facing backup policy is clear.
7. Keep content package revisions and user-owned state in separate logical namespaces.
8. Never include keys or recovery secrets in exported backups.

## 6. Backup and restore

- Export an encrypted archive containing schema manifest, data files, package revisions, checksums, key-wrapping metadata (never raw keys) and a compatibility manifest.
- Offer user-selected local destination (SAF) and optional WebDAV/Nextcloud.
- Restore into a staging area, validate every file, migrate into a temporary database/store, and only then atomically activate.
- Show a preview of what will be restored and what will be replaced.
- Preserve current data as a rollback snapshot until restore is accepted.
- Define merge vs replace behavior explicitly. Counters/events should merge by stable event IDs; notes and personal edits require conflict handling; group/order conflicts should be user-resolvable.
- Exclude transient caches, temp downloads and service schedules; rebuild those after restore.

## 7. WebDAV / Nextcloud sync

- User configures server URL, account/app password and remote folder.
- Use HTTPS, least-privilege credentials and secure token storage.
- Encrypt locally before upload; server sees ciphertext, minimal version metadata and opaque object IDs only.
- Use immutable snapshots or append-only event records with checksums and parent revisions.
- Resolve concurrent edits with domain-specific policies, not timestamp-only overwrite.
- Support pause/resume, retry/backoff, offline queue, cancellation and storage quotas.
- Do not upload downloaded Quran page assets unless the user explicitly selects them; respect licensing.
- Sync status must never block offline reading, counting, prayer calculation or plan completion.

## 8. Cloudflare Worker relay (optional)

- Treat Worker as a transport/auth/rate-limit relay only.
- It must not receive plaintext notes, Dhikr customizations, prayer history or encryption keys.
- Authenticate devices with short-lived scoped tokens; store no long-lived user password in Worker logs.
- Enforce object size/type quotas, replay protection, version checks and abuse limits.
- Avoid logging payloads or sensitive metadata.
- Document retention, deletion and account recovery before launch.

## 9. Android Auto Backup policy

The current manifest enables Android backup and no explicit rules were found. Before the app stores encrypted user data:
- determine which plaintext SharedPreferences/files are currently eligible for OS backup;
- define explicit include/exclude rules;
- ensure raw keys, temporary files, downloaded licensed content and transient URI grants are not copied incorrectly;
- test device-to-device restore and cloud backup restore;
- do not disable backup globally until the replacement encrypted backup flow is ready and its effect on existing users is understood.

## 10. Required tests

- AES-GCM round-trip, wrong key, corrupted ciphertext, altered AAD, nonce uniqueness and truncation.
- Keystore key creation, invalidation, hardware/software fallback and rotation.
- Optional lock off by default; PIN/biometric success/failure/lockout/recovery.
- Migration of every existing SharedPreferences/JSON store, idempotence, interruption and rollback.
- Backup archive tampering, missing file, unsupported schema, wrong password and partial restore.
- Concurrent sync edits to counters, notes, favorites, groups, plans, prayer records and Quran bookmarks.
- WebDAV/Nextcloud offline/retry/permission/quota/credential rotation.
- Worker auth/rate-limit/replay/logging tests.
- Android backup rules and restore on a clean install.
- HarmonyOS HUKS adapter tests when native module exists.

## 11. Implementation order

1. Complete data inventory and threat model.
2. Define key-management interfaces and encrypted envelope format.
3. Add tests and a single-store migration prototype using a non-critical preference store.
4. Add encrypted backup/restore before cloud sync.
5. Migrate high-sensitivity personal notes and prayer/accountability state.
6. Migrate counters, groups, favorites, settings and Quran user state.
7. Add optional app lock.
8. Add WebDAV/Nextcloud encrypted sync.
9. Consider Worker relay only after direct encrypted sync is stable.
10. Implement HUKS adapter as part of native HarmonyOS module.

**No application code, key material, manifest backup policy or data store is changed by this proposal.**
