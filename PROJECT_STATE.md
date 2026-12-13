

## Quran page read/replacement serialization — 2026-12-13

- Added one shared process-wide package lock accessor in `QuranWsMadinahPagesInstaller`; `QuranWsPageStore.readPageBytes()` now holds that same lock for file lookup, read and QVP header validation, preventing a read from observing the directory swap during installation/recovery.
- Added a deterministic latch-based regression test proving a page reader waits while the shared package lock is held, then completes after release.
- Code commits: `5b03deb058f74dda6abb3555c5da596d52d082e9`, `d4f61527a742089554b9ea1436002cb2eff6b653`, `1b5d3978bc15d61f5f0c95bb9563b1ac96725708`. Current branch/PR head: `1b5d3978bc15d61f5f0c95bb9563b1ac96725708`.
- Prior exact-head workflow #2802 passed on parent `b817793`; it does not validate these three new commits. Exact-head CI for the new read-lock change is pending/not yet visible. No APK was produced by #2802; its APK job was skipped.
- PR #124 remains Draft/open and unmerged; `main` remains unchanged. No device test or APK is claimed.
