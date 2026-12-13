

## 2026-12-13 — QVP page read/install race closure

- [x] Make QVP page reads share the installer's process-wide package lock across path resolution, file read and header validation.
- [x] Add a deterministic latch-based regression test for reader blocking during the package-lock critical section.
- [ ] Obtain exact-head CI for `1b5d3978bc15d61f5f0c95bb9563b1ac96725708`; workflow #2802 passed on parent `b817793` only.
- [ ] After exact-head validation, manually dispatch the Debug-only APK workflow and verify the uploaded artifact.
- [ ] Install/update-test the Debug APK on the Huawei MatePad with existing app data preserved; verify Quran offline pages and prayer flows.
