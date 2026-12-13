

## 2026-12-13 — Quran page reader/install lock

- Page reads now use the same process-wide lock as QVP package installation and crash recovery, preventing readers from racing with the active-directory swap.
- Added a deterministic latch-based test proving the reader blocks while the package lock is held and resumes after release.
- Commits: `5b03deb`, `d4f6152`, `1b5d397`. Exact-head CI for `1b5d397` is pending/not yet visible; previous run #2802 passed only on parent `b817793` and did not build an APK.
- PR #124 remains Draft/open; no merge, Release build, APK or device acceptance is claimed.
