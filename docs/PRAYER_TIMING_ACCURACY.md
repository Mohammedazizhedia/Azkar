# Prayer timing accuracy reference

## Authoritative Egyptian reference

The Egyptian Survey Authority's official prayer-times page states that its General Administration for Geodesy and Calculation is responsible for calculating the five daily prayer times. It provides city/date-specific published tables:

- Official source: https://www.esa.gov.eg/praytimes.aspx
- Reference date: 2026-12-06
- Reference city: Cairo
- Published times (local): Fajr 05:05, sunrise 06:37, Dhuhr 11:46, Asr 14:36, Maghrib 16:55, Isha 18:17.

The same page also publishes city-specific times for many Egyptian cities. City-centre coordinates and an offline solar model are not identical to the Authority's full calculation inputs, so small minute differences are expected.

## Source-code calibration test

`PrayerTimeCalculatorTest.kt` now contains a Cairo reference test for 2026-12-06 that compares all six displayed times against the Authority's published table with a maximum two-minute tolerance. A prior Cairo sample test covers 2026-12-05. These are authored tests, not executed test results.

## Current calculation behavior

- Egyptian General Authority option uses Fajr 19.5° and Isha 17.5°.
- Standard Asr uses juristic factor 1; Hanafi uses factor 2.
- Timezone rules are taken from the selected IANA zone, including Egypt's daylight-saving transitions.
- The solar seasonal-angle denominator uses the actual Gregorian year length.
- Per-prayer minute corrections are bounded to ±30 minutes.
- High-latitude twilight adjustment is available; locations with no sunrise/sunset crossing still require a verified manual timetable.
- The result is an offline astronomical estimate, not a reproduction of every input or official timetable used by the Authority.

## Next calibration gates

1. Compare multiple dates across winter and summer against the official city-specific table, not only one Cairo date.
2. Add verified reference fixtures for Giza and additional cities where the Authority publishes city-specific data.
3. Compare both standard and Hanafi Asr with corresponding official references.
4. Record measured per-prayer deltas before adjusting constants; do not tune from one date or one city.
5. Test the same settings and alarm schedule on Samsung and Huawei devices.

No tests, build, CI, or device validation have been run as part of the source update.
