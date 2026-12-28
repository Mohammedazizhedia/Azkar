# Quran Replacement — Project State

- Status: discovery and audit in progress; pass 1 feature/source inventory recorded.
- Working branch: `standalone-quran-app`.
- Baseline: `main` at `773aa85a8c074845f19fd890ad81551c268164e2`.
- Product outcome: replace the current Mushaf inside Azkar after completion, testing and explicit user approval.
- Parallel deliverable: the same Quran implementation must have an independent standalone APK build path on demand.
- Architecture decision: one canonical reusable Quran implementation with two hosts (Azkar-integrated host and standalone host); avoid maintaining divergent copies.
- Daily plan: required integration in the Azkar host, including Quran routines/goals/progress/completion. Standalone host gets a self-contained Quran-only plan equivalent.
- Current Azkar app: unchanged; current Mushaf remains available as fallback until replacement acceptance.
- Merge: prohibited until all quality gates pass and user explicitly approves. No changes to `main` yet.
- Standalone application ID candidate: `ai.bfb.azkar.quran` (verify uniqueness before implementation).
- APK: not requested; none produced.
- Emulator/device testing: not started.
- Current step: finish transitive dependency review, verify binary package hashes/licenses, reconcile stale documentation, and create copy/adapt/rebuild plus integration matrices.
- Audit evidence: `docs/standalone-quran/FEATURE_AUDIT_PASS_1.md`.
- Findings: current Mushaf includes QVP Pages/Text, navigation/search/bookmarks, study tabs, offline tafsir/word packages, tajweed layers, sharing/reflections, MP3Quran v4 playback/download/timing. See Pass 1 audit.
- Risks: word/letter-synchronized playback is not yet implemented; external audio rights require review; Content Sync requires compliant backend and seven-day sync; old docs contradict current source.
- Blockers: binary hashes/licenses, page/word mapping audit, complete dependency extraction, daily-plan integration mapping, migration/rollback plan and device acceptance remain open; no source code copied yet.
- Next action: complete audit and design the shared Quran implementation/two-host architecture before selective porting.
