# Changelog

## 0.2.0-dev — 2026-12-04
- Added first Arabic Compose home experience with dark glass-inspired surfaces.
- Added demonstration dhikr cards, virtue/source areas, progress, and target editing.
- Preserved completed count when changing target in the current prototype.
- Added global and per-dhikr repetition settings in the prototype.
- Added four appearance palettes and font scaling controls.
- Added initial Android Glance widget receiver and content.
- GitHub Actions Android Debug build verified successfully on commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49` (workflow run #9).
- Artifact: `azkar-debug-apk`; SHA-256: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Release APK, stable signing, and update-over-install validation remain pending.

## 0.2.0-dev — 2026-12-04 (continued)
- Fixed counter increments so a target lowered below the completed count cannot reduce saved progress.
- Persisted the global repetition default between app sessions.
- Build number advanced to 3. No APK build/CI run was started; validation is pending.
- Implementation commit: `e47bfe05931a6f8d0e534e679313c58d6f5f3fbf`.

## Documentation reconciliation
- Restored the approved Android + HarmonyOS scope and full staged roadmap.
- Clarified that four prototype themes and the basic Glance widget are foundations, not completion of the final design system or Widget Studio.
- Corrected stale decision metadata that still stated version 0.1.0/build 1.
- No product version or build number increment: this commit is documentation-only.
