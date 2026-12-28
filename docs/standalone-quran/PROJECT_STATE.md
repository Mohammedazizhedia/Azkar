# Standalone Quran — Project State

- Status: initialized; discovery and audit phase.
- Branch: `standalone-quran-app`.
- Base: `main` at `773aa85a8c074845f19fd890ad81551c268164e2`.
- Isolation: strict. No merge into `main`; no integration into the current Azkar application.
- Product: a separate Quran Android application compatible with the Azkar design family.
- Proposed application ID: `ai.bfb.azkar.quran` (must be checked before implementation).
- Build/APK: not requested; none produced.
- Emulator/device testing: not started.
- Current step: audit the complete existing Quran implementation, dependencies, datasets, media libraries, licenses, and external sources; establish a feature-by-feature transfer matrix.
- Blockers: no code has been copied yet; the exact existing feature set and external-content readiness still require full inspection.
- Next action: finish inventory and source/license audit, then approve the isolated module architecture before porting.
