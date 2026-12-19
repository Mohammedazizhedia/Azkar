# Quran Reader Redesign & Sharing Contract — 2026-12-15

Status: approved scope captured; implementation and visual acceptance pending.
Branch: `rebuild/clean-application-2026-12-11`
Current verified source head at inspection: `c9d8575e41680259fa7e0897e4d5a8af3e745fd1`

## 1. Reference application

Primary user reference: [Mushaf al-Madinah by Madar Software](https://play.google.com/store/apps/details?id=com.madarsoft.quran).

The Play listing describes:
- King Fahd Complex Madinah Mushaf source and offline reading.
- Audio recitation and offline reciter downloads.
- Tafsir choices: al-Muyassar, al-Sa'di, Ibn Kathir, al-Qurtubi, and al-Tabari.
- Long-press ayah to open tafsir.
- Text/background customization, page bookmarks, favorite ayahs, portrait and landscape reading.
- Full Mushaf view and interactive list view, search, and reading/khatmah support.

Reference is for interaction quality and capability coverage, not copying proprietary artwork, code, or assets. Azkar retains its own Spiritual Futurism design system and uses only content/assets with verified provenance and redistribution rights.

## 2. Reader defects from user's installed APK screenshot

These are observed defects, not assumptions about current branch behavior:
1. App bottom navigation remains visible over the Mushaf and obscures Quran lines.
2. Reader header is excessively tall (estimated by user at 25–30% of screen) and contains too many controls/labels.
3. Page reading area is visually interrupted by fixed header, page row, notices and focus-mode prompt.
4. User cannot turn pages by horizontal swipe in either direction.
5. Tafsir, difficult-word meanings/highlighting, and reader appearance options are not discoverable/available in the shown screen.
6. The current screen does not visually read as a printed Mushaf.

## 3. Current source audit (not device acceptance)

At the inspected branch head:
- `QuranReaderScreen.kt` has a Madinah page image surface through `QuranWsPageSurface`, a selected page state and previous/next buttons.
- The inspected pointer input only toggles focus controls on tap; no horizontal page-turn drag handler was found on the Madinah page surface.
- The full reader header is rendered outside focus mode. Focus mode is manually entered and is not the default reading presentation.
- `MainActivity.kt` suppresses app bottom navigation only while `isQuranImmersiveMode` is true; therefore normal reader entry does not guarantee the screenshot's required immersive reading layout.
- The normal reader content includes a large bottom content padding (112dp) for the app navigation bar.
- Text-reader mode has ayah cards, word-meaning click/long-press handling, bookmarks and a selected-ayah flow. The Madinah page image surface itself does not yet demonstrate word hit-testing/ayah selection over printed page artwork.
- Tafsir choice UI exists in source, but availability is data/package dependent; do not claim tafsir content is installed merely because the selector exists.

## 4. Approved target experience

### 4.1 Reading canvas
- Entering the Quran reader opens a dedicated reading mode by default.
- Hide Azkar bottom navigation while the reader is active, not only after manually enabling focus mode.
- Keep the Android system status/navigation bars policy deliberate and consistent with safe-area handling; never let controls cover Quran text.
- Minimize the header to a compact overlay or a tap-to-reveal control strip. Default state prioritizes the Mushaf page.
- Remove persistent notices and the always-visible focus-mode prompt from the reading canvas.
- Provide a clean page frame and usable reading area on phone and tablet.

### 4.2 Page turning and navigation
- Horizontal swipe turns pages in both directions with RTL-aware page order.
- Previous/next controls remain available in the revealed toolbar and as accessible actions.
- Page number opens direct page jump.
- Surah/juz navigation and last-read restoration remain available.
- Prevent accidental page turns while interacting with zoom, selection, or overlays.
- Add tablet landscape/two-page behavior only after confirming page asset pairing and layout constraints.

### 4.3 Reader tools
- Search, index, bookmarks, downloads, appearance, recitation and tafsir are reachable through a compact reader tools panel.
- Tafsir panel supports available verified editions; planned editions remain clearly marked unavailable until their licensed data packages are installed.
- Difficult-word highlighting is distinct from Tajweed coloring. Each has independent toggles and color controls.
- Tap a highlighted difficult word to show its sourced meaning; long-press/ayah actions expose study and tafsir options where supported.
- Preserve exact Quran source text and provenance. Never fabricate meanings, tafsir, tajweed ranges, audio, or page artwork.

### 4.4 Ayah share and Story export
This is an explicit product requirement and must not be dropped:
- Share one ayah or a selected passage/multiple ayahs.
- Export a designed image card in Story portrait ratio 9:16 (1080x1920 baseline), plus square and feed/post formats.
- Provide multiple Azkar-native templates, editable background, typography, colors, spacing and frame options, with live preview before export.
- Include accurate surah/ayah attribution and source provenance; optionally include verified translation/tafsir only when selected and available.
- Provide Save image, Android share sheet, and copy text actions.
- Keep Quran text byte/character faithful: no paraphrasing, truncation, invented diacritics, or reordering. Detect overflow and adapt layout or request a shorter selection; never silently clip verses.
- Support multi-ayah selection and a preview/selection editor before rendering.
- Export/share must not depend on entering focus mode and must work from both text-list and Mushaf reading modes where reliable ayah mapping exists.
- Existing source already contains `QuranAyahShareCardRenderer` and a `STORY_VERTICAL` 1080x1920 template for a single ayah. Existing renderer currently accepts one `QuranAyahSharePayload`; multi-ayah export, full customization editor, and save-to-device flow remain to be verified/implemented. Do not describe these as complete.

## 5. Design deliverables
Create actual editable Figma screens, not an empty file or a prose-only mock:
1. Phone: immersive Mushaf reading default state.
2. Phone: compact controls revealed.
3. Phone: tafsir/difficult-word bottom sheet.
4. Phone: ayah selection and Story export editor/preview.
5. Tablet: reading canvas with study side panel.
6. Tablet: export preview and responsive controls.
Include RTL variants, light/dark themes, accessibility contrast, typography scale and tap targets. Figma MCP rate-limit blocked design authoring during the 2026-12-15 session; this is an outstanding deliverable, not a completed design.

## 6. Implementation sequence and acceptance gates
1. Finish editable Figma screens and review against the Madar reference and user's screenshot.
2. Implement default immersive reader, bottom-nav suppression, compact controls, and horizontal page-turn gesture.
3. Verify page image rendering, gesture conflict behavior, RTL/LTR and phone/tablet sizing.
4. Wire verified tafsir and difficult-word packages with honest unavailable states.
5. Complete multi-ayah Story export editor, save/share/copy actions and text-integrity tests.
6. Run exact-head CI and targeted Android instrumentation/unit tests.
7. Device acceptance on Huawei MatePad and Android phone in portrait/landscape.
8. Only then produce one combined Debug APK after the V2 integration gate and explicit user approval.

## 7. Non-goals and safety gates
- Do not change prayer times, qibla, Quran source text, daily-plan logic, or unrelated Azkar features as part of this reader visual pass.
- Do not introduce unlicensed Quran artwork/fonts/tafsir/translation/audio.
- Do not merge PR #124, activate V2, change version/build, or generate APK without the existing explicit gates.
- The current branch head's CI status and APK status must be checked separately; source presence is not proof of build inclusion or device behavior.


## 8. Approved Quran ornament visual direction — 2026-12-15

**Decision:** The user explicitly approved the generated emerald-and-gold Islamic ornamental frame as the primary visual direction and requested further coordinated designs. This approval is for the visual design direction and asset family; it does not mean the assets or controls are implemented in the Android app.

### Design family
Develop a coordinated Azkar-native collection, preserving the approved visual language:
- Emerald-and-gold signature frame with ivory reading field.
- Andalusian arch and arabesque floral frame.
- Ottoman-inspired floral medallion and restrained vine frame.
- Mamluk geometric star-rosette frame.
- Mashrabiya lattice frame with a lighter, lower-density border.
- Minimal reading frame for maximum page area and low visual distraction.

### Customization controls
The reader appearance studio must expose independent controls for:
- Frame visibility, preset selection, thickness, inset/margin and ornament density.
- Main frame color, secondary ornament color, metallic/accent color and inner-page/background color.
- Per-layer opacity/transparency.
- Ayah-number medallion shape, size, border thickness, fill, outline and ornament density, visually coordinated with the selected frame.
- Save named presets; preview changes before Apply; Cancel discards pending changes; Restore defaults resets the selected scope.

### Quran integrity and rendering constraints
- Frame and ayah-number ornaments are independent decorative layers; they must never be baked into or alter licensed Mushaf page artwork.
- Printed page images and Quran text remain sourced from verified packages with provenance and redistribution rights.
- Ayah-number decorations must be drawn from verified ayah/page metadata, not generated image text and not guessed OCR.
- Preserve exact Uthmani text, diacritics, ayah order and page geometry. No decorative layer may overlap or reduce the readable text area below tested safe bounds.
- Support light/dark reader themes and responsive phone/tablet insets. The minimal frame must remain available as a low-distraction option.
- Generated concept sheets are visual references only; production assets require clean vector/layered exports, scalable rendering, contrast review and asset licensing/provenance review.

### Closed acceptance gate
This design slice is complete only when:
1. The coordinated frame and ayah-number ornament family is authored as production-ready scalable assets.
2. The settings preview supports color, opacity, thickness, density and ayah-number controls with Apply/Cancel/Reset behavior.
3. Phone and tablet layouts pass text-clearance, RTL, contrast and performance checks.
4. Quran source text/page assets remain unchanged and verified.
5. Exact-head CI and visual/device acceptance pass.

Current status: **direction approved; concept designs generated; production asset preparation, Figma authoring, Android implementation and verification remain open.**


## Implementation checkpoint — 2026-12-15

The first ornamental-frame integration is now present in the rebuild branch: a scalable Compose-drawn overlay surrounds the installed Madinah page surface; four ornamental styles, five palettes, thickness/density controls, local persistence, and temporary preview/apply/cancel are wired in the reader. Quran page bytes and Quran text are not edited. CI and device visual acceptance remain pending.


## Follow-up implementation checkpoint — 2026-12-15

A matching ayah-number medallion is now used in the text-card reader and follows the selected ornamental style, palette, and opacity. Frame opacity is adjustable and persisted (20–100%). Number ornaments embedded in the official Madinah page images are intentionally preserved unchanged; replacing them requires a verified re-rendering pipeline and must not be done by guessing coordinates. Structural source checks passed; CI/device acceptance remain pending.


## Screenshot fixes — implementation checkpoint 2026-12-15

The default reader now enters immersive focus mode, hides the app navigation bar, uses a compact revealable toolbar, fills the remaining viewport, and wires both page-turn directions to QVP's native `onSwipe` callback with previous/next controls. Reader text mode now exposes persistent font-scale and line-spacing controls. The frame and ayah ornament palette/opacity remain linked. Word-meaning color controls are discoverable before the licensed word-meaning package is installed; tafsir and recitation remain explicitly marked unavailable until verified packages and rights are in place. CI for the latest source head and device visual acceptance are pending.
