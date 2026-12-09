# Quran.ws Madinah pages download worker

**Implementation branch:** `feature/quran-ws-madinah-download-worker-2026-12-09`  
**Pull request:** #72  
**Pinned source release:** `quran-ws/quran-engine` / `data-v0.7.0`

## Package contract

The worker accepts only the immutable Madinah page asset:

- Category: `madinah_pages`
- Package ID: `quran.ws.madinah.hafs.kfgqpc`
- Version: `data-v0.7.0`
- Asset: `quran-engine-pages-hafs-kfgqpc.tar.gz`
- Size: 51,834,293 bytes
- SHA-256: `ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04`

The catalog is verified with the app-pinned Ed25519 public key. The worker re-fetches and verifies the exact signed catalog before it downloads, then checks the package ID, category, version, source, riwaya, URL, size and digest against the pinned contract.

## Download and installation boundary

- This is a separate WorkManager worker. It never invokes the existing Tanzil `quran_text` ZIP worker or `QuranOfflinePackageRepository`.
- The release URL must be the exact pinned GitHub asset URL. Redirects are followed manually, over HTTPS only, with a five-hop limit and a fixed GitHub release asset host allowlist.
- Range requests may resume a partial archive. A full HTTP 200 response replaces an old partial file; a 206 response must have the exact requested start and pinned total/end.
- Download size is bounded, progress is reported, and the complete archive SHA-256 is verified before the installer is called.
- The worker reserves space for the compressed archive plus a conservative extraction margin. The installer validates the complete archive and stages/activates the verified page directory with rollback protection.
- The installed package is stored separately at `files/quran-ws/madinah-pages-data-v0.7.0`.

## UI behavior

The Download Center routes `madinah_pages` entries to this worker and displays progress, cancel/retry and installed status. Other optional categories remain disabled. The primary Tanzil text package continues to use its original ZIP worker and storage slot.

## Not yet complete

- No signed catalog entry has been published. The separate Ed25519 catalog private key must be available in the protected GitHub Actions secret store before publishing; it must never be pasted into chat or committed.
- Legal metadata for the exact upstream QVP package must be reviewed and included in the signed catalog before publication.
- The installed page directory is not yet connected to `QuranWsPageSurface` or the existing reader navigation/bookmark/Daily Plan state.
- No APK or physical-device acceptance is claimed by this PR.

## License metadata pin

The catalog contract requires the release's own license notice:
- License label: `Quran.ws CC BY 4.0 data; KFGQPC artwork terms`
- Notice URL: `https://github.com/quran-ws/quran-engine/blob/data-v0.7.0/LICENSE`

The upstream release notice states that Quran.ws data/content are CC BY 4.0 with an attribution waiver for use inside a product, while third-party KFGQPC material remains under the Complex's published usage terms. The exact archive's `NOTICE.txt` is retained by the installer. Catalog publication remains gated on confirming the final signed entry and displayed attribution against those notices.
