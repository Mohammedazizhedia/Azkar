# Quran structural metadata provenance audit — 2026-12-09

## Scope

Read-only source audit of the current `main` implementation. This report distinguishes:
1. Quran text provenance;
2. structural metadata provenance (surah/page/juz/hizb-quarter boundaries);
3. proof that the metadata matches a specific printed Madinah Mushaf edition.

These are separate claims and must not be conflated.

## Current implementation evidence

- `scripts/build-quran-offline-package.py` downloads the Uthmani/Hafs text from Tanzil's export endpoint and structural metadata from `https://tanzil.net/res/text/metadata/quran-data.xml`.
- The builder reads `./pages/page`, `./juzs/juz`, and `./hizbs/quarter` from that XML, expects 604, 30, and 240 boundary records respectively, sorts the records by (surah, ayah), then assigns each ayah the most recent boundary index.
- The generated ZIP identifies Tanzil as the Quran-text source and includes a notice that separately identifies Tanzil.info Quran metadata v1.0 as the source for surah names and standard page/juz/hizb-quarter boundaries.
- `QuranOfflinePackage` checks all 6,236 expected ayahs, 114 surahs, contiguous ayah numbering, page coverage 1..604, non-decreasing page numbers, and (on the validated branch PR #42) complete ordered/non-decreasing Juz and Hizb-quarter metadata.
- These checks establish structural completeness and monotonicity of the supplied mapping. They do not independently establish that every boundary is identical to a particular official printed/digital King Fahd Complex Madinah Mushaf edition.

## Findings

### Verified
- Text-source attribution and the package's Tanzil license notice are explicit.
- The builder obtains page/juz/hizb-quarter boundaries from Tanzil's separately versioned metadata XML, not from the Quran text XML itself.
- The package and app enforce strong structural invariants after generation.
- The King Fahd Complex source page and official vector archive are recorded in `docs/quran/CONTENT_SOURCES_AND_LICENSES.md`; software-use permission is recorded there.

### Not yet verified
- No independent, edition-specific 604-page reference table from the King Fahd Complex has been imported and compared against all generated ayah-to-page boundaries.
- No page-image corpus has been validated for exact page order, dimensions, missing pages, or visual fidelity.
- The presence of all 604 page numbers is not proof that every ayah starts/ends on the exact expected page for the selected printed edition.
- The King Fahd Complex archive checksum recorded in the source/license document is a source archive checksum; it is not a checksum for a derived raster page package or for the Tanzil metadata XML.

## Required next verification batch

1. Obtain an independently downloadable, official edition-specific page/ayah index from the King Fahd Complex (or a documented official machine-readable equivalent) and record its release/version and license.
2. Pin the exact source artifact checksum out-of-band; retain the original source notice and retrieval date.
3. Normalize only the *comparison representation* (surah, ayah, page identifiers); never alter Quran text.
4. Compare all 6,236 ayah mappings against the reference and emit a deterministic mismatch report, including first/last ayah per page and all boundary transitions.
5. Add checked-in, source-attributed test fixtures with expected hashes and tests that fail on any mismatch.
6. Separately validate the 30 Juz and 240 Hizb-quarter boundaries against the same edition or an authoritative source explicitly specifying those boundaries.
7. Keep the roadmap gates open until source artifact, checksum, full comparison report, CI, and physical-device page acceptance are all recorded.

## Decision

Do not describe the current package as independently proven page-for-page identical to the official Madinah Mushaf. The accurate description is: **Tanzil Hafs/Uthmani text with Tanzil metadata v1.0 structural page/juz/hizb-quarter mapping, subject to independent edition-specific comparison**.

No application code, Quran text, user data, version/build number, package identity, signing configuration, or APK was changed by this audit.


## Stronger comparator identified — quran-ws/quran-text (2026-12-09)

A more directly relevant reference has now been identified: `quran-ws/quran-text`, which documents its Hafs page layer as derived from KFGQPC's own Hafs v3.0 Word document, with explicit page-break elements, and cross-checks the layout against KFGQPC's 2022 Hafs CSV release.

Evidence recorded by that project:
- The Hafs text source is `UthmanicHafs-v-3.0.zip :: UthmanicHafs-v-3.0.docx`, SHA-256 `cdec7341b7c684e7b8dd469c4b68988914d2784e924c7e6cbb9cb4b57c24f013`, attributed to the publisher portal `qurancomplex.gov.sa`.
- Its source notes say the Word document contains 603 explicit page-break elements, yielding 604 pages; its page mapping is read from those page breaks, not inferred.
- Its known-issues record reports the Hafs document reconstruction matches all 6,236 ayahs for page mapping after correction of line-layout logic. This is a valuable cross-check lead, not yet our own independently reproduced result.
- Its 2022 layout CSV has SHA-256 `a7b0e5591945712ec5e4d6142938ae4d1e9b49bdc89dff06222789bfebdfd72c`. The same project explicitly records two disagreements between the CSV's juz column and the printed Hafs divisions: Juz 4 (CSV 3:92 vs print 3:93) and Juz 11 (CSV 9:94 vs print 9:93). Therefore its page layer is a strong comparison candidate, but its CSV juz column must not be treated as unquestionable printed truth.
- The quran-ws derived data is licensed CC BY 4.0, with its notice stating attribution is waived for use inside a product. The embedded KFGQPC text, typesetting and fonts remain governed by KFGQPC's own terms; quran-ws reproduces those terms. Any Azkar redistribution of source data still requires a separate review of the exact source terms and whether the output is redistributed as data.

Primary references:
- https://github.com/quran-ws/quran-text/blob/main/docs/sources.md
- https://github.com/quran-ws/quran-text/blob/main/docs/known-issues.md
- https://github.com/quran-ws/quran-text/blob/main/data/manifest.json
- https://github.com/quran-ws/quran-text/blob/main/NOTICE.md

## Revised verification sequence

1. Retrieve the exact quran-ws Hafs JSON (or its published format endpoint) and record its repository commit, file SHA-256, and provenance header.
2. Obtain the current Azkar Tanzil metadata artifact used by the package builder, pin its exact SHA-256, and parse both into canonical (surah, ayah) → page maps.
3. Compare all 6,236 positions; report every mismatch, not just totals or first/last boundaries. Also compare page start/end ayahs and all 603 transitions.
4. Resolve mismatches against the KFGQPC v3.0 source page breaks where possible; do not assume quran-ws derived output is infallible.
5. Treat Juz and Hizb-quarter boundaries as separate comparisons. In particular, investigate the documented Hafs CSV-vs-print disagreements before choosing a Juz source.
6. Do not replace the current metadata until the comparison, source/license review, deterministic fixtures, and CI checks are complete.


## First full ayah/page comparison — 2026-12-09

A deterministic comparison was run against two pinned repository snapshots:

- Hafs comparator: `quran-ws/quran-text`, commit `c3b19838f0c46adc09be0b6a2c7db337052993a5`, normative file `data/mushaf/hafs.json`, Git blob SHA `4c8acbd240a863a9c57b1a940eac8c803556a99e`. The file declares 6,236 ayahs, 604 page starts, 30 Juz starts, and 240 rubuʿ al-hizb starts. Its provenance identifies the Hafs v3.0 KFGQPC DOCX (SHA-256 `cdec7341b7c684e7b8dd469c4b68988914d2784e924c7e6cbb9cb4b57c24f013`) and says page starts are read from explicit page breaks.
- Tanzil metadata comparator: `GregoryMorse/IslamSource`, commit `58df0ab6a667f35d312c365f808d5d7fee9f4ae9`, `metadata/quran-data.xml`, Git blob SHA `2b71048eb70fe5b120145638520cd73579896edc`. Its header declares Tanzil metadata version 1.0. This is a pinned mirror of the same version named by the Azkar builder, not a direct retrieval of the live Tanzil endpoint during this run.

The comparison normalized both sources to the same 6,236 ordered Hafs ayah keys. For the quran-ws word-position layers, each ayah was assigned the latest page/division start at or before its first word position. For Tanzil, the builder's documented boundary rule was applied: latest (surah, ayah) boundary at or before the ayah key.

### Results

| Layer | Result | Interpretation |
|---|---:|---|
| Ayah-to-page assignment | **56 / 6,236 ayahs differ** | The two 604-page layouts are not interchangeable. |
| Page boundary keys | **25 / 604 differ** | The discrepancy is concentrated at specific page transitions, not a simple global offset. |
| Juz vs quran-ws v2 layout CSV | **2 / 30 differ** | Juz 4: quran-ws CSV 3:92 vs Tanzil 3:93; Juz 11: quran-ws CSV 9:94 vs Tanzil 9:93. These are the two already documented CSV-vs-print disagreements. |
| Juz vs quran-ws printed quarter grid | **0 / 30 differ** | Every eighth quran-ws printed rubuʿ start agrees with the Tanzil Juz boundary list in this comparison. |
| Rubuʿ al-hizb starts | **1 / 240 differs** | Boundary 106: quran-ws 15:49 vs Tanzil 15:50. |

Examples of differing page starts include page 121 (quran-ws 5:78; Tanzil 5:77), page 145 (quran-ws 6:131; Tanzil 6:132), page 586 (quran-ws 80:41; Tanzil 81:1), and page 600 (quran-ws 100:6; Tanzil 100:10). The complete deterministic counts and first/last mismatch samples were computed from the full arrays; no Quran text was changed.

### What this proves — and what it does not

- It proves that the pinned quran-ws Hafs page layer and the pinned Tanzil v1.0 metadata mirror produce materially different ayah-to-page mappings.
- It supports treating the quran-ws page layer as a stronger KFGQPC-derived comparison candidate, because its provenance traces page starts to explicit breaks in the KFGQPC Hafs v3.0 DOCX.
- It does **not** independently prove that quran-ws's derived JSON is error-free, nor does it prove that the pinned Tanzil mirror is byte-identical to the live Tanzil endpoint currently fetched by CI.
- The original v3.0 DOCX is verifiable by its published SHA-256 but quran-ws records that its download URL/date were not retained. This remains a provenance limitation.
- The printed-quarter comparison is a separate evidence path from the old CSV Juz column; do not silently replace one with the other.

### Required next actions

1. Re-fetch the live Tanzil metadata XML in a reproducible environment and record its SHA-256; compare it byte-for-byte with the pinned v1.0 mirror.
2. Reproduce the comparison against the exact Tanzil XML artifact consumed by the Azkar package build, not only the repository mirror.
3. Produce a checked-in machine-readable mismatch report with all 56 ayah differences and all 25 differing page boundary keys, preserving source provenance and checksums.
4. Inspect each differing page against the corresponding KFGQPC printed Hafs page and resolve whether the selected product target is the standard 604-page Madinah Hafs edition represented by the KFGQPC source.
5. Review redistribution terms before importing any quran-ws-derived data or KFGQPC source material.
6. Keep the app's current Tanzil mapping unchanged until the source checksums, print-level resolution, license review, regression fixtures, CI, and device page acceptance are complete.


The complete deterministic output is now checked in at `docs/quran/fixtures/HAFS_TANZIL_VS_KFGQPC_COMPARISON_2026-12-09.json`. It contains all 56 ayah-to-page assignment differences, all 25 page-boundary key differences, both CSV Juz differences, the zero-difference printed-quarter Juz comparison, and the single rubuʿ boundary difference. This fixture records the exact repository commits and Git blob identifiers used; it is a comparison artifact, not approved replacement data.


## Live-source checksum cross-check — 2026-12-09

The Azkar package builder was inspected directly at `scripts/build-quran-offline-package.py` on the repository default branch. It fetches the live metadata URL `https://tanzil.net/res/text/metadata/quran-data.xml` on every build and applies the XML page/Juz/quarter boundaries to the ayah records. It does not pin a metadata checksum today. Its notice explicitly identifies the structural metadata as Tanzil metadata version 1.0.

A separate 2026-11-03 acquisition record in `mohamed-soubhi/quran-graph` records a SHA-256 for a downloaded copy of that same official URL: `8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a` and size 77,234 bytes. This is an independent third-party acquisition record, not a source file we downloaded in this run.

For comparison, the pinned IslamSource mirror content used above (Git blob `2b71048eb70fe5b120145638520cd73579896edc`) decodes to 77,211 UTF-8 bytes and computes to SHA-256 `423afa57b81ccee79a4f15a2df1b8aa6a6c06498cfe8ce12e627adc41512c4a9`. It therefore does **not** byte-match the independent 2026-11-03 acquisition record. The XML metadata version is still 1.0, but that alone is insufficient to establish byte identity or identical boundary content.

The official Tanzil documentation describes metadata v1.0 as the latest release and lists pages, Juz, Hizb quarters, and Medina Mushaf page numbers; the metadata change log dates v1.0 to 2008-02-28. At the time of this first pass, the official endpoint could not be retrieved through the available web reader. A later follow-up recovered a 77,234-byte snapshot from a public repository whose provenance names the official endpoint, independently recomputed its SHA-256 as 8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a, and reran the full mapping comparison against those exact bytes; see “Verified Tanzil metadata snapshot and rerun” below. This validates the recovered snapshot but is not a direct GET of the current live endpoint.

The current Azkar CI run #1971 completed successfully for older head `37a7ea96949fe1a4ff5956e70f51eb1a3d5953e3`; it is not an exact-head run for the current PR tip and does not close this new source-pinning gate.


## Verified Tanzil metadata snapshot and rerun — 2026-12-09

A byte-for-byte Tanzil metadata v1.0 snapshot was recovered from a public GitHub source repository:
- Repository: mahmoud-khaled23/quran_reel_maker
- Commit: 62ebef7b51b4d4124cdaeda62d5ea1d13f7d6fa0
- Path: assets/quran/quran-data.xml
- The repository's provenance file identifies the official Tanzil metadata URL as its source.
- Retrieved snapshot size: **77,234 UTF-8 bytes**.
- Independently recomputed SHA-256: 8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a.
- This exactly matches the dated 2026-11-03 acquisition record in quran-graph and the same fingerprint published by additional provenance registries.

The comparison was rerun using these exact recovered XML bytes (not the differing IslamSource mirror) against the pinned quran-ws Hafs JSON:
- Ayah-to-page assignments: **56 / 6,236 differ**.
- Page boundary keys: **25 / 604 differ**.
- Juz starts: **2 / 30 differ** against quran-ws juz_starts (3:93 vs 3:92; 9:93 vs 9:94).
- Rubuʿ al-hizb starts: **1 / 240 differs** (15:50 vs 15:49).
- The separate comparison against the quran-ws printed quarter grid remains 0 / 30, as documented above.

This resolves the earlier mirror discrepancy for the dated, checksum-identified Tanzil snapshot: the IslamSource mirror is not byte-identical, but the recovered snapshot matches the independent official-URL acquisition fingerprint exactly. It also confirms that the previously reported mapping differences are unchanged when calculated from the checksum-verified snapshot.

**Remaining distinction:** the file was retrieved from a third-party repository snapshot whose provenance names the official Tanzil URL; this run did not make a direct HTTP GET to Tanzil's live endpoint. The Azkar builder still fetches the live URL without verifying a pinned SHA-256. Therefore this verifies and compares the exact recovered 77,234-byte snapshot, but does not prove that every future/current live response is byte-identical. The next engineering gate is to decide and implement a fail-closed checksum pin in the builder (with an intentional update procedure), or capture the builder's exact response and verify it before package generation. No runtime metadata is replaced until that gate, print-level discrepancy review, and license/device acceptance are complete.


## Current implementation follow-up — 2026-12-09

- PR #42 structural Juz/Hizb validation is now merged into main; its exact-head CI passed.
- PR #49 is now merged into main. The offline package builder verifies the Tanzil metadata bytes against SHA-256 `8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a` and fails closed on mismatch; the matching Python regression tests are included in the CI workflow.
- The provenance comparison remains comparison-only. No page mapping was replaced by the comparison fixture, and official-edition page-for-page acceptance remains an independent open gate.


## 2026-12-09 — Explicit text-source adoption and artifact size

Azkar adopts Tanzil Uthmani v1.1 as its verbatim Hafs text source. The official download form is configured by the package builder with `quranType=uthmani`, `outType=xml`, `marks=true`, `sajdah=true`, `tatweel=true`, and `agree=true`. The text must not be normalized or edited; attribution, the full Tanzil notice, CC BY 3.0 terms, and a link to https://tanzil.net are required.

The verified GitHub Actions run #1911 artifact `azkar-quran-offline-package-tanzil-v1.1` (ID 16217764820) reports 308,457 bytes (about 301 KiB / 0.29 MiB) for the Actions artifact archive. It is available from https://github.com/Mohammedazizhedia/Azkar/actions/runs/48167204272 until 2026-12-22 21:37 UTC. This is not an APK size or proof of permanent catalog publication.

The source text and structural metadata remain separate. Tanzil metadata v1.0 is pinned at 77,234 bytes with SHA-256 `8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a`. The known 56/6,236 ayah-to-page and 25/604 page-start differences against the KFGQPC-derived comparator mean the Tanzil text is adopted, but exact KFGQPC pagination is not yet approved. Keep the page-equivalence gate open.

See `TANZIL_HAFS_TEXT_ADOPTION_2026-12-09.md` for download steps, caveats, artifact details, and remaining gates.

## Public KFGQPC Hafs v3.0 structured page/line candidate — 2026-12-09

A new, publicly inspectable implementation source is now available for a reproducible comparison and possible text-page renderer. This is a candidate data pipeline, not yet an approved replacement for the current app metadata:

- Official publisher reference: [KFGQPC Hafs computer font v3.0](https://qurancomplex.gov.sa/fonts/hafs). The publisher page describes the downloadable ZIP as containing the Unicode font and a digitally certified Word document containing the complete Madinah-Mushaf Hafs text. The page publishes SHA-256 DB6329E457B912E012160EC1EAA5CF15BD2116F47EA0F466A6C8951EA5F95C29 for that font ZIP. This digest must not be confused with the separate source-package digest below.
- Structured derivative: [quran-ws/quran-text](https://github.com/quran-ws/quran-text), with its [Quran.ws data/API description](https://text.quran.ws/). Its Hafs provenance identifies UthmanicHafs-v-3.0.zip :: UthmanicHafs-v-3.0.docx, source SHA-256 cdec7341b7c684e7b8dd469c4b68988914d2784e924c7e6cbb9cb4b57c24f013.
- The published Hafs data model exposes word offsets for ayahs, pages, and printed lines (ayah_starts, page_starts, line_starts), and describes 6,236 ayahs, 77,432 words, and 604 pages. This is materially more useful for a true text-based page reader than page numbers alone.
- The project describes its own data/work as CC BY 4.0 while explicitly retaining KFGQPC terms for the Quran text. Therefore the project licence does not grant permission to redistribute the underlying Quran text/font/artwork beyond the publisher's terms.
- The public API's hafs.json listing reports a 3.1 MB file and a shortened file digest only; this audit has not downloaded the complete JSON, recomputed its digest, inspected all 604 page/line boundaries, or reproduced the source build. No binary/data asset has been imported into Azkar.

### What this establishes — and what it does not

1. It establishes a traceable candidate source package and a publicly documented structured derivative with page and line offsets.
2. It does not establish byte identity between the quran-ws source archive and the exact ZIP currently served by the official KFGQPC page; the two recorded digests refer to different named artifacts and must remain separate until inspected.
3. It does not establish that quran-ws's page/line mapping is error-free or that its rendering is visually identical to the intended 604-page print edition.
4. It does not by itself grant Azkar permission to redistribute the Word document, font, page artwork, or a derived package. The exact publisher terms for each asset must be reviewed and preserved.
5. It is not evidence that Azkar currently contains a 604-page viewer, page package, or completed offline download path.

### Required next verification batch

- Obtain the exact official KFGQPC v3.0 source ZIP through the publisher's download route, record retrieval URL/date/size, and verify its published SHA-256 before extraction. Do not substitute the quran-ws derivative archive for this check.
- Inspect the Word document from the verified ZIP and independently extract the 603 page breaks and printed line boundaries. Compare the resulting complete 6,236-ayah → 604-page mapping and per-page line counts against the quran-ws dataset; emit all mismatches, not only totals.
- Verify the actual 604-page layout (including page 1, page 2, page 3, page 602, page 603, and page 604) by rendering with the matching KFGQPC font and visually comparing against official reference pages. Confirm the expected 15-line page layout before implementation.
- Resolve publisher permission for bundling the font and redistributing derived page/line data in an offline application. Keep source text, font, page images/vector artwork, and derived offsets as separately attributed assets with separate hashes and license records.
- Only after these gates pass, create a madinah_pages package/store/installer and a real page-mode reader. Preserve the existing Tanzil text package and do not silently replace its ayah text.

Current decision: quran-ws is now a useful, public, source-attributed comparator and a potential page/line data input. It is not yet the authoritative Azkar runtime source. The current Tanzil metadata remains unchanged, and the page-equivalence gate stays open.

## 2026-12-09 — quran-ws runtime integration evidence

The earlier entry above described quran-ws as a candidate only. The implementation branch now integrates the published Kotlin library as an offline Hafs reader source:

- Maven coordinate: `ws.quran:quran-text:0.1.0`; upstream repository inspected at `c3b19838f0c46adc09be0b6a2c7db337052993a5`.
- Added `QuranWsMushafDataSource`, which loads the bundled Hafs edition and exposes page rendering, source hashes, and the upstream KFGQPC font. The adapter rejects unexpected word/ayah/page totals and validates the font SHA-256 before using it.
- The reader now uses the bundled source when no user-installed Azkar Quran package exists. A user-installed package continues to take precedence; the existing Tanzil package/catalog flow is not replaced.
- Added tests for 77,432 words, 6,236 ayahs, 604 pages, first/last-page rendering, and invalid page rejection.
- Raw `hafs.json` inspection returned 2,163,812 UTF-8 bytes, 77,432 words, 6,236 ayah starts, 604 page starts, and 8,820 line starts. The file's source metadata records KFGQPC v3.0 for text/page boundaries and the 2022 KFGQPC layout CSV for reconstructed line/juz layers.
- The line layer is not native printed-line data in the v3.0 release: quran-ws says it reconstructs lines from document breaks/paragraphs/headings and reports 6,236/6,236 ayahs agreeing with the 2022 layout CSV. The observed line starts vary from 6 to 15 per page; do not impose a blanket 15-line assumption.
- The dataset notes two differences between its layout-derived juz starts and the printed division layer (juz 4 and 11). Do not conflate those layers.
- The dependency includes the quran-ws bundled Quran data and KFGQPC font. The upstream project distinguishes CC BY 4.0 project work from KFGQPC text/font terms. The exact scope of permission for redistributing the font/text in Azkar remains a release gate; this integration branch must not be treated as legal clearance.
- No official page artwork is included; no visual page-equivalence test has been completed. This is a text page renderer using the source page offsets and reconstructed line breaks.
- The Android Kotlin plugin was aligned to 2.1.20 to match the upstream Kotlin library's build baseline. CI must validate compatibility before merge.
