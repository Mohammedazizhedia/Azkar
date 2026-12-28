# Standalone Quran — Project State

- Status: discovery and audit in progress; pass 1 feature/source inventory recorded.
- Branch: `standalone-quran-app`.
- Base: `main` at `773aa85a8c074845f19fd890ad81551c268164e2`.
- Isolation: strict. No merge into `main`; no integration into the current Azkar application.
- Product: a separate Quran Android application compatible with the Azkar design family.
- Proposed application ID: `ai.bfb.azkar.quran` (must be checked before implementation).
- Build/APK: not requested; none produced.
- Emulator/device testing: not started.
- Current step: complete transitive dependency review, verify binary package hashes/licenses, reconcile stale documentation, and build the copy/adapt/rebuild matrix.
- Audit evidence: `docs/standalone-quran/FEATURE_AUDIT_PASS_1.md`.
- Findings: the current Mushaf already includes QVP Pages/Text, navigation/search/bookmarks, study tabs, offline tafsir/word packages, tajweed layers, sharing/reflections, and MP3Quran v4 playback/download/timing. See Pass 1 audit.
- Risks: word/letter-synchronized playback is not yet implemented; external audio rights require review; Content Sync requires backend credentials and seven-day sync; some old docs contradict current source.
- Blockers: binary hashes/licenses, page/word mapping audit, complete dependency extraction, and device acceptance remain open; no source code has been copied yet.
- Next action: finish inventory and source/license audit, then approve the isolated module architecture before porting.
