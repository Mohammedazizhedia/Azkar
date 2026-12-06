# Offline Adhan Audio — Implementation and Acceptance

**Scope:** Android Native implementation, reusing the existing prayer calculation and rolling alarm scheduler. No Google services, network streaming, or bundled third-party audio.

## Implemented in this source batch
- User-selected audio file per Fard prayer through Android's document picker.
- Persisted read permission for each selected local audio URI.
- Independent enable/disable of audio Adhan and prayer selection.
- User-controlled playback gain (0–100%) without changing the device's system volume.
- Media playback foreground service with a persistent stop action.
- Audio focus handling: pause on transient focus loss, resume on focus gain, stop on permanent focus loss.
- Playback starts from the existing scheduled prayer alarm; no duplicate prayer scheduler.
- Audio remains local/offline; no audio file is copied to app storage or uploaded.
- Existing prayer notification, iqama, smart quiet mode, and accountability follow-up remain independent.

## Platform/runtime behavior
- The audio file must remain readable through the persisted document URI. If the provider revokes access or the file is deleted, playback fails safely and the user must select another file.
- Android notification permission, foreground-service rules, Doze, exact-alarm permission, battery restrictions, DND policy, Bluetooth routing, and OEM background restrictions can affect delivery.
- The app does not force system volume, bypass DND, or silently change ringer mode.
- Audio-focus policy may pause/stop Adhan when another app takes exclusive audio focus.
- No default Adhan recording is bundled; users choose a recording they have rights to use.

## Required verification before acceptance
- Select a local audio file for each of the five prayers; close/reopen the app and verify URI access persists.
- Toggle only selected prayers and confirm the correct audio plays at the correct calculated/manual timetable.
- Verify test-play, stop action, completion cleanup, corrupt/missing URI, and focus-loss pause/resume/stop.
- Verify notification denial, exact-alarm denial/fallback, reboot, date/time/timezone changes, and app update.
- Verify Android 8–15 behavior plus Huawei MatePad/HarmonyOS compatibility separately; this service is Android-only.
- Verify no audio playback occurs when Adhan is disabled or the prayer is unchecked.
- Confirm no overlap if two scheduled prayer events occur unusually close together.
