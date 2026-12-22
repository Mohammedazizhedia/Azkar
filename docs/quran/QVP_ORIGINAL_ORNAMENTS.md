# Quran.ws original Mushaf ornaments

## Decision

Use the official Quran.ws QVP ornament set from the same data release as the app's installed Hafs page package: `data-v0.7.0`.

- Asset: `ornaments.qvo`
- Upstream: https://github.com/quran-ws/quran-engine/releases/tag/data-v0.7.0
- Size: 1,242,834 bytes
- SHA-256: `ce509302fb1d2da595e7fcb4ff3174c589b28d303c83a6a2a5d3ad173d9635c9`
- The QVO is stored in a separate app-private cache, not inside the strict 604-page package inventory.
- It is fetched only when the Mushaf page package is installed and original ornaments are enabled. After the first successful fetch, the verified bytes are reused offline.
- The checksum and exact byte count are checked before the file is activated or passed to QVP.

## Rendering

The existing QVP Android 0.11.0 AAR already exposes `QvpOrnaments`, `QvpDressSpec`, and `QvpPage.dress`. The page is dressed before it is attached to `QvpPageView`; QVP paints its ornament geometry behind the printed Quran ink. The ornament set is closed after dressing because QVP retains the data required by the page.

The app exposes the three Hafs styles in the QVO release:
- `mushaf-hafs-madinah-kabir` — Madinah, large.
- `mushaf-hafs-madinah-mumtaza` — Madinah, mumtaza.
- `mushaf-hafs-adi` — ordinary Hafs.

Ayah medallions, surah bands, and page borders have independent switches. The QVP surah band is off by default to preserve the already-approved raised 3D Surah-title cards; it can be enabled explicitly. When the QVP surah band is active, the source-native surah frame is disabled for that view to avoid double frames. The old Compose frame is not layered over native QVP pages; its settings remain only for the text-rendered fallback.

## Rights and attribution

The Mushaf ornaments are traced from prints of the King Fahd Glorious Qur'an Printing Complex. The upstream asset catalogue records confirmed, redistributable assets. The upstream notice states digital reuse and republication are permitted, but this implementation is for on-screen use and does not authorize printing Qur'an copies. Font-derived marker assets carry their own font licences; the selected Hafs Mushaf styles use the scanned Mushaf ornament set.

Source references:
- https://github.com/quran-ws/quran-engine/blob/v0.11.0/packages/android/qvp/README.md
- https://github.com/quran-ws/quran-engine/blob/data-v0.7.0/docs/DATA.md
- https://github.com/quran-ws/quran-assets/blob/e7e1528/sources/licenses/mushaf-hafs-madinah-kabir.txt
