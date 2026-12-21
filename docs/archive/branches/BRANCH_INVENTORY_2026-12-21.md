# Branch inventory and retention register — 2026-12-21

## Source of truth
- Application integration source: `main` only.
- Build 16 branch base: `0e16489fb94493cb52774bdd66a0fc4b8760b951`.
- Separate content-publishing source: `quran-content`; it is not an application integration branch and must be retained.
- Branches are preserved as Git references. This register records their exact commit IDs and disposition; it does not delete history or certify every branch as production-ready.

## Audit policy
1. A newer branch timestamp does not make its code more complete.
2. Merged PR branches are historical snapshots; their changes must not be merged again.
3. Closed, unmerged PR branches are archived candidates. Reuse only individually reviewed files/commits that still improve current `main`.
4. Branches without a PR are unreviewed historical work; never merge wholesale.
5. Preserve V1 data and migration/rollback compatibility until the documented parity gate is accepted.
6. Only the latest reviewed V2 path may enter `main`; do not restore stale base branches.

## Snapshot
- Branch references inventoried: 201.
- Pull requests examined across all pages: 179.
- PR #208: closed without merge; superseded by Build 15.
- PR #209: merged to main as Build 15.
- PR #210: merged; removed duplicate Adhkar shelf system-Back handler.
- Build 15 APK-only run #50813271412 succeeded; artifact #17442938905; SHA-256 `d4697d41fe7ba32dea37f57e82268da792ab4ad26e11493f5b6c15f8eb1a5aa6`. It predates the V2 legacy-date repair and is not the final requested APK.
- Build 16 candidate PR #211 is open on `fix/v2-plan-legacy-date-authoring-build16-2026-12-21`; it preserves unmigrated V1 data while allowing separate V2 authoring.

## Branch-by-branch retention register

| Branch | Exact head commit | Classification |
|---|---|---|
| `audit/full-app-review-2026-12-18` | `4106a454be982e344a6ead5e179a52dbc808ab15` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `audit/v11-hadith-authenticity-2026-12-09` | `b3e4938b82e48393e34c9c3144e5efb9a5adbc61` | مدمج سابقًا (#62) — تاريخ محفوظ؛ لا يعاد دمجه |
| `audit/v11-quran-text-and-virtues-2026-12-09` | `24ae066156b3cb6f622a473d475d6a2ca0d5cb9c` | مدمج سابقًا (#63) — تاريخ محفوظ؛ لا يعاد دمجه |
| `build/build13-apk-only-2026-12-21` | `327180b27e7efafe77a753da170c0b6b9fa2b2cb` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `build/enable-debug-apk-from-main-push-2026-12-09` | `cff8ac98f527f17e55a08dc0489cbd5d2b590225` | مدمج سابقًا (#79) — تاريخ محفوظ؛ لا يعاد دمجه |
| `chore/design-source-audit-archive-2026-12-21` | `9ef305f5d26a1beb458d0924a3e5604e1519cc00` | مدمج سابقًا (#178) — تاريخ محفوظ؛ لا يعاد دمجه |
| `chore/project-consolidation-2026-12-11` | `271fa09d4f439a2df4c3c7646c1818ed7dde5fa2` | PR مغلق غير مدمج (#121) — أرشيف؛ لا يدمج كاملًا |
| `ci/capture-instrumentation-crash-2026-12-19` | `9f9feb9533d039f1ad9356b43fc7f0b6ef128457` | مدمج سابقًا (#170) — تاريخ محفوظ؛ لا يعاد دمجه |
| `ci/maven-retry-mainline-2026-12-19` | `90585d2b9bcc1d8de7d147eff9225b428f692a10` | PR مغلق غير مدمج (#161) — أرشيف؛ لا يدمج كاملًا |
| `ci/retry-transient-maven-errors-2026-12-19` | `3cf86fedd3ce47e90301d35c2583f88b7c02b0c7` | PR مغلق غير مدمج (#157) — أرشيف؛ لا يدمج كاملًا |
| `design/azkar-v2-figma-source-2026-12-19` | `6da4074ff2bc009c9cc0730db05a599787c1115c` | PR مغلق غير مدمج (#152) — أرشيف؛ لا يدمج كاملًا |
| `design/azkar-v2-penpot-handoff-2026-12-19` | `9210a715a2a9b8db394756b914bb05d7fe67549a` | PR مغلق غير مدمج (#159) — أرشيف؛ لا يدمج كاملًا |
| `design/emerald-sanctuary-compose-integration-2026-12-19` | `a4b9e7b042dab401183801e424cd0529cae04065` | مدمج سابقًا (#166) — تاريخ محفوظ؛ لا يعاد دمجه |
| `design/emerald-sanctuary-compose-palette-2026-12-19` | `7b7d5018db6e9b5a8f541f4fb8b89e52e1595669` | مدمج سابقًا (#164) — تاريخ محفوظ؛ لا يعاد دمجه |
| `design/emerald-sanctuary-integration-2026-12-21` | `c0fc0dbecd94fdb52ea6b7f2ca799d1c9dece2ad` | PR مغلق غير مدمج (#177) — أرشيف؛ لا يدمج كاملًا |
| `design/emerald-screen-surface-pass-2026-12-19` | `7a87640e42dbdc2a3ebfc072e4eab2315a31de23` | مدمج سابقًا (#168) — تاريخ محفوظ؛ لا يعاد دمجه |
| `design/mushaf-visual-system-2026-12-18` | `10a8f912def4f34c4b4cf547cdf9f727d88d72c6` | مدمج سابقًا (#134) — تاريخ محفوظ؛ لا يعاد دمجه |
| `design/penpot-assets-current-main-2026-12-19` | `74e6300eec5bd22788ebc709e0e5fda59fbeb74f` | مدمج سابقًا (#165) — تاريخ محفوظ؛ لا يعاد دمجه |
| `design/penpot-assets-mainline-2026-12-19` | `844e65e57d02d45ad34334e73a5a49799a17c4f0` | PR مغلق غير مدمج (#162) — أرشيف؛ لا يدمج كاملًا |
| `design/penpot-followup-mainline-2026-12-21` | `4bb74597590301c9b0101e1f3949f9ad8320a709` | مدمج سابقًا (#182) — تاريخ محفوظ؛ لا يعاد دمجه |
| `design/penpot-handoff-mainline-2026-12-19` | `cf2306e3d4598269432ea331ed9bbe58e25425b9` | PR مغلق غير مدمج (#163) — أرشيف؛ لا يدمج كاملًا |
| `design/penpot-screen-fidelity-2026-12-21` | `45f6676726dd9f555a09d5cad1a39e21a8afebe0` | مدمج سابقًا (#179) — تاريخ محفوظ؛ لا يعاد دمجه |
| `docs/azkar-v2-open-workstreams-2026-12-19` | `15d16ef1a4b81d32aeb57749f50e64953533b2ea` | مدمج سابقًا (#154) — تاريخ محفوظ؛ لا يعاد دمجه |
| `docs/figma-visual-audit-2026-12-13` | `134ea7a38ad49ea3d7a49edfccc1955effc980cb` | PR مغلق غير مدمج (#127) — أرشيف؛ لا يدمج كاملًا |
| `docs/mushaf-master-prompt-roadmap-2026-12-08` | `a895d879e70994227bf458d17047ac63ee420d66` | PR مغلق غير مدمج (#29) — أرشيف؛ لا يدمج كاملًا |
| `docs/optimization-audit-2026-12-10` | `dc972964008f872c89c3cc39b50c266428e5aee3` | PR مغلق غير مدمج (#96) — أرشيف؛ لا يدمج كاملًا |
| `docs/penpot-acceptance-after-pr168-2026-12-19` | `b33819eee3d20f73fb902430c9657f99b371dcc9` | مدمج سابقًا (#169) — تاريخ محفوظ؛ لا يعاد دمجه |
| `docs/penpot-compose-merge-status-2026-12-19` | `c84f1b234db5cb9a318c7a142e4271789473ef8d` | مدمج سابقًا (#167) — تاريخ محفوظ؛ لا يعاد دمجه |
| `docs/penpot-merge-checkpoint-2026-12-21` | `c5c7c11f607a2b3aa17c1af81ce7a0bb17b9617b` | مدمج سابقًا (#180) — تاريخ محفوظ؛ لا يعاد دمجه |
| `docs/post-merge-state-2026-12-10` | `466f828934584c91652d5111718e23887d509744` | PR مغلق غير مدمج (#91) — أرشيف؛ لا يدمج كاملًا |
| `docs/prayer-card-calendar-redesign-2026-12-11` | `8279ff0665fced44a57a62fb4ce955ade56c54ab` | PR مغلق غير مدمج (#102) — أرشيف؛ لا يدمج كاملًا |
| `docs/project-memory-current-main-2026-12-10` | `42b35372d8221f561fc826d5d1c15d12accb47e0` | مدمج سابقًا (#90) — تاريخ محفوظ؛ لا يعاد دمجه |
| `docs/project-memory-keeper-2026-12-09` | `b58d1894d63b9cc321a5e57dff8d6d147aa0ac1b` | PR مغلق غير مدمج (#74) — أرشيف؛ لا يدمج كاملًا |
| `docs/quran-kfgqpc-page-reference-audit-2026-12-09` | `a84151d1bb43a5c8502801a3bc45509ab2d1c90b` | PR مغلق غير مدمج (#65) — أرشيف؛ لا يدمج كاملًا |
| `docs/quran-page-metadata-audit-2026-12-09` | `b12e803cf218fbb4e81140e654334c5de6eac4b4` | PR مغلق غير مدمج (#46) — أرشيف؛ لا يدمج كاملًا |
| `docs/v11-adhkar-verification-ledger-2026-12-09` | `de02acfc82d7a0ac2dd860028640f16b27b8d003` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `docs/v11-adhkar-verification-ledger-main-2026-12-09` | `5fc32c06a2d0c49853388240944eda10af3f951c` | مدمج سابقًا (#60) — تاريخ محفوظ؛ لا يعاد دمجه |
| `docs/workstream-status-and-roadmap-2026-12-09` | `602894bd3711080a9b4a847e6bfd18e26279bd1f` | مدمج سابقًا (#53) — تاريخ محفوظ؛ لا يعاد دمجه |
| `docs/workstream-status-optimization-2026-12-11` | `487e6d7ec12bfd5c350e516a03c5484240ab97c8` | PR مغلق غير مدمج (#113) — أرشيف؛ لا يدمج كاملًا |
| `feat/mushaf-madinah-reader-wiring-2026-12-10` | `afb8d075a6bb8530c44cbc471200c8a55850ceea` | PR مغلق غير مدمج (#82) — أرشيف؛ لا يدمج كاملًا |
| `feat/publish-madinah-pages-catalog-2026-12-10` | `760597e7f32b8e311b08697f95bd3ad0a9b13837` | مدمج سابقًا (#83) — تاريخ محفوظ؛ لا يعاد دمجه |
| `feat/quran-vector-assets-2026-12-19` | `ca96e82eddada2dcd225aa1d78533eae7f50f75a` | PR مغلق غير مدمج (#141) — أرشيف؛ لا يدمج كاملًا |
| `feature/3d-dhikr-bubble-studio-2026-12-09` | `966367f802087d92de76042a62585fd7d7686685` | PR مغلق غير مدمج (#71) — أرشيف؛ لا يدمج كاملًا |
| `feature/adhkar-experience-redesign-2026-12-08` | `df931c9491fcd10ac1b3308ef06cdf5519eeef2b` | PR مغلق غير مدمج (#31) — أرشيف؛ لا يدمج كاملًا |
| `feature/adhkar-experience-redesign-2026-12-08-clean` | `e1674eae0c5d6b723b435a09faf05ff3a73ad366` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `feature/azkar-v11-mushaf-integration-2026-12-07` | `d28685693e065ed212dee955b7aa4f5d015237a1` | مدمج سابقًا (#22) — تاريخ محفوظ؛ لا يعاد دمجه |
| `feature/bubble-experience-main-integration-2026-12-09` | `ad54f3ba75eb050219c6e1b5c28ab9a5a7b8bf96` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `feature/daily-plan-accountability-2026-12-09` | `2ed659e3bee2880f7de2cd94bd912b3ed51bc74e` | PR مغلق غير مدمج (#43) — أرشيف؛ لا يدمج كاملًا |
| `feature/daily-plan-dhikr-experience-2026-12-07` | `771a6602200dd6f83ca02b438960371fef4b8b30` | مدمج سابقًا (#26) — تاريخ محفوظ؛ لا يعاد دمجه |
| `feature/daily-plan-dhikr-session-2026-12-07` | `fc70b230847afd62d2e90aa270368ec393567f43` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `feature/daily-plan-dhikr-session-mainline-2026-12-09` | `458b9299a1872b2cc4ebd3056f9b85e266b2d4e4` | مدمج سابقًا (#78) — تاريخ محفوظ؛ لا يعاد دمجه |
| `feature/daily-plan-session-visibility-2026-12-09` | `a96e4a1df7fa7cb6a288692050f941501eb9d8d7` | PR مغلق غير مدمج (#80) — أرشيف؛ لا يدمج كاملًا |
| `feature/dhikr-encyclopedia-management-2026-12-10` | `cd119efd9bc224a2a2a3030e2e206ddc8897974a` | PR مغلق غير مدمج (#98) — أرشيف؛ لا يدمج كاملًا |
| `feature/mushaf-json-merge-2026-12-07` | `6079eb17d65cf0dc733407d0d5a7a95384e59f29` | PR مغلق غير مدمج (#21) — أرشيف؛ لا يدمج كاملًا |
| `feature/mushaf-reader-redesign-2026-12-07` | `fcdd075e6bf7031d31bbbec304d98fcfaaafc757` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `feature/outside-app-dhikr-bubble-2026-12-09` | `b70bdfba7186152552a30b8f67bb2768df38ec5a` | PR مغلق غير مدمج (#50) — أرشيف؛ لا يدمج كاملًا |
| `feature/prayer-dashboard-redesign-phase1-2026-12-11` | `189c471dcf6932bc8c57a896dddc6657093b8651` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `feature/prayer-experience-implementation` | `8687d19dd95ecdfdd2295312ce8e07685a550653` | مدمج سابقًا (#28) — تاريخ محفوظ؛ لا يعاد دمجه |
| `feature/quran-share-studio-v2-2026-12-19` | `25d2a8be7836234cdc09bcd80c50331643b54201` | مدمج سابقًا (#151) — تاريخ محفوظ؛ لا يعاد دمجه |
| `feature/quran-wird-widget-2026-12-08` | `184f1804aea8c4735fe3b759289a71728ca08293` | PR مغلق غير مدمج (#35) — أرشيف؛ لا يدمج كاملًا |
| `feature/quran-wird-widget-clean-after-catalog-2026-12-08` | `fbf0f418ea0de8be57f639fd7bf2f3f0d3b955d8` | مدمج سابقًا (#38) — تاريخ محفوظ؛ لا يعاد دمجه |
| `feature/quran-wird-widget-clean-current-main-2026-12-08` | `0fbf9dcf23d69002ead135317c6e6b42b38e2479` | PR مغلق غير مدمج (#37) — أرشيف؛ لا يدمج كاملًا |
| `feature/quran-ws-madinah-download-worker-2026-12-09` | `1055ea60956e1e3b0c85dd5d4c693fe166c70a87` | مدمج سابقًا (#72) — تاريخ محفوظ؛ لا يعاد دمجه |
| `feature/quran-ws-madinah-pages-installer-2026-12-09` | `9098bd487a4c2585c4a8bfe3520a134b02b588aa` | PR مغلق غير مدمج (#68) — أرشيف؛ لا يدمج كاملًا |
| `feature/quran-ws-mushaf-engine-final-2026-12-09` | `d588e56a22ffb6e2dfa502faafb25c7c2e2a164c` | مدمج سابقًا (#67) — تاريخ محفوظ؛ لا يعاد دمجه |
| `feature/quran-ws-mushaf-engine-integration-2026-12-09` | `7b6f150890cc09822d39895c01f3108be7db850d` | PR مغلق غير مدمج (#66) — أرشيف؛ لا يدمج كاملًا |
| `feature/v2-adhkar-management-center-2026-12-18` | `b8bc23e51742afca063d0eb4bb655e396de4fc86` | PR مغلق غير مدمج (#138) — أرشيف؛ لا يدمج كاملًا |
| `fix/155-ibn-kathir-coverage-fallback` | `1b1c94bd79a958541b6691c78c1db50536d01b74` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `fix/adhkar-file-import` | `e5455d5c87a3351de021df9dd99073b7d92dedef` | PR مغلق غير مدمج (#3) — أرشيف؛ لا يدمج كاملًا |
| `fix/adhkar-group-count-callback-signature-2026-12-21` | `85d4d17c1e48b78848bbdbe58a8a038eb4e75ed6` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `fix/adhkar-management-opaque-screen-2026-12-19` | `9edec3e86c29be288362e65e77d761058cd61c5d` | مدمج سابقًا (#147) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/adhkar-missing-count-default-review-2026-12-21` | `8f2e0e10535b9a1de6ca2f592c8e3af7b75dd675` | مدمج سابقًا (#198) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/adhkar-shelf-system-back-2026-12-21` | `2ebd3b89466e2421a673aeaef9e769402ed90c8f` | مدمج سابقًا (#181) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/apk-importer-tests-2026-12-07` | `8dd733db50f63f9e8e09062499d50c1e91168acd` | مدمج سابقًا (#16) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/azkar-build14-consolidated-2026-12-21` | `d2b755f7dfaa702f62fdf1ecfbd08d0dc0833a5f` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `fix/azkar-build14-final-mainline-2026-12-21` | `6330500a992157ab1c1742229154db01b19107b0` | PR مغلق غير مدمج (#208) — أرشيف؛ لا يدمج كاملًا |
| `fix/azkar-build15-final-mainline-2026-12-21` | `9d72b55b3621ed93ec12f04663f555f2b9fc6aa8` | مدمج سابقًا (#209) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/bubble-palette-and-external-visibility-2026-12-10` | `598457ba3b9535c0c69a5b20038bd3a8658811a2` | PR مغلق غير مدمج (#86) — أرشيف؛ لا يدمج كاملًا |
| `fix/bubble-reading-speed-hold-2026-12-10` | `689745b0894a78f31d5a2f212332b14de7b406b0` | PR مغلق غير مدمج (#84) — أرشيف؛ لا يدمج كاملًا |
| `fix/build13-compile-errors-2026-12-21` | `942f13a80d33c11df2a9a66d9f37bbb93dcc2106` | مدمج سابقًا (#190) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/build13-instrumentation-regressions-2026-12-20` | `62f9e3ad7aa79fdc69d61da72146c2ea2ecd0581` | مدمج سابقًا (#176) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/build13-kotlin-compile-2026-12-21` | `a7cda977a2eaf09083b3b695049341dfdb604c82` | مدمج سابقًا (#196) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/build13-mushaf-daily-plan-ux-2026-12-20` | `b9d8c27be69e29031f8700c776e91f308e898754` | مدمج سابقًا (#174) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/build13-paddingvalues-import-2026-12-21` | `3812cb197f4ac4c6e1cf70f5ecbf5e7760135f43` | مدمج سابقًا (#194) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/build13-user-acceptance-2026-12-20` | `03562abc5de3adc048c74490036c2cc2a179d984` | PR مغلق غير مدمج (#173) — أرشيف؛ لا يدمج كاملًا |
| `fix/build14-daily-plan-compile-2026-12-21` | `87193bb6741661e50db1f68606f0fa12402ebe2e` | مدمج سابقًا (#207) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/ci-anr-stacktrace-capture-2026-12-20` | `49a04024977e1585c866e8971602ae0d4c1e0200` | مدمج سابقًا (#171) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/ci-isolate-legacy-azkar-packages` | `ac2d9ab9a5826db8c24db2415b1e2f8bc8600278` | مدمج سابقًا (#172) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/ci-run-verification-on-every-push-2026-12-19` | `a086eeff86780c95a044816b5675f929646994b7` | مدمج سابقًا (#140) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/clean-duplicate-adhkar-backhandler-2026-12-21` | `5fdd888b2abf7917b0394fdb6f0db09e393eb4f1` | مدمج سابقًا (#210) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/curtain-cards-icons-reorder-2026-12-09` | `e8761c04064a77d16ca59e54dc093db90071023a` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `fix/curtain-cards-icons-reorder-current-main-2026-12-09` | `39a1a2f2f081bd75d020f9b7f3188a6a73911b3d` | PR مغلق غير مدمج (#81) — أرشيف؛ لا يدمج كاملًا |
| `fix/curtain-cards-icons-reorder-current-mainline-2026-12-10` | `e34f7d401769d95bfd730c133d6d4f54c2ff32d3` | مدمج سابقًا (#88) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/curtain-disabled-entrypoints-2026-12-09` | `a4418ca581c5fff35a8f05f75d067126c02f349b` | PR مغلق غير مدمج (#47) — أرشيف؛ لا يدمج كاملًا |
| `fix/daily-plan-adhkar-counter-card-2026-12-21` | `538d16908f6bee07ae270a5fbdbf9e0351877a2e` | PR مغلق غير مدمج (#204) — أرشيف؛ لا يدمج كاملًا |
| `fix/daily-plan-adhkar-immersive-2026-12-21` | `b930562672b803cf8c9c4d98309f2e47ecf559e5` | مدمج سابقًا (#203) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-date-time-and-quran-download-ux-2026-12-19` | `a4128acaf9d4db7aa88e1a5b15b1f0de9f13baff` | مدمج سابقًا (#144) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-final-audit-2026-12-21` | `54c7cb2f879fb35eb0944700bb26b198660d184e` | مدمج سابقًا (#199) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-fullscreen-adhkar-and-mushaf-menu-2026-12-21` | `2d3315bb8ef1b6ad554521f471662fe93d0a48ba` | مدمج سابقًا (#193) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-mushaf-adhkar-reader-2026-12-21` | `483b86cc97fdc3f48b26ff1e04ae56b405224154` | مدمج سابقًا (#195) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-mushaf-final-2026-12-21` | `ca6f78ddea673af766aac4bb062280628085b655` | مدمج سابقًا (#206) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-mushaf-settings-recovery-2026-12-21` | `cacb3179c02df6849d8a76131661ed06f33d302d` | مدمج سابقًا (#185) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-reader-target-callback-signature-2026-12-21` | `35bd4c21b9b017381abcda8e00372b8dcca12f28` | مدمج سابقًا (#200) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-reading-quran-count-time-2026-12-21` | `4843e4b613d5af20373f452fcf19e499317a7c41` | مدمج سابقًا (#197) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-time-picker-context-2026-12-21` | `be74fb0f6e848d6ed619fea40040a358bf5ef1c1` | مدمج سابقًا (#201) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-v2-achievement-read-model-2026-12-19` | `e2e4929a4aa64a2a61d9c5d39a0029c239a6e0e0` | مدمج سابقًا (#156) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-v2-adhkar-reader-consistency-2026-12-21` | `348cd57e0c316d922452eac01875d65831fd030a` | مدمج سابقًا (#187) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-v2-card-import-2026-12-21` | `ad6540406994a4c970a0aed53650146548f632e6` | مدمج سابقًا (#192) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-v2-flicker-2026-12-18` | `4b540b9ca48d90ef6eb01700146ccc4a9dc70b02` | مدمج سابقًا (#136) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-v2-four-point-closure-2026-12-21` | `db3bbe6dbce72cbb1da052300ea415126706798b` | مدمج سابقًا (#183) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-v2-render-full-adhkar-cards` | `37e54778bff60b2a71ef24c62bf40595120a70ff` | مدمج سابقًا (#186) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/daily-plan-v2-structure-and-selection-2026-12-21` | `9192d0cf044fcac9c63157c7fd3d238a5f1dd53b` | مدمج سابقًا (#191) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/emulator-dexopt-startup-anr-2026-12-20` | `541e41ce6b514a14bc556f30def9716758c27eaf` | PR مغلق غير مدمج (#175) — أرشيف؛ لا يدمج كاملًا |
| `fix/import-contracts-and-arabic-counts-20261207` | `aa45d7b693b87e570a7ab9a25d0a3f5015b27736` | مدمج سابقًا (#19) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/importer-matrix-regression-20261207` | `0f468e5f8591bd36246d63d324ae34edfbd4d9c4` | PR مغلق غير مدمج (#17) — أرشيف؛ لا يدمج كاملًا |
| `fix/importer-matrix-regression-v2-20261207` | `d0865ad60e0744796c7b64865d76c1b736bc781a` | مدمج سابقًا (#18) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/matrix-import-projection-audit-2026-12-09` | `549473305c2ac267bafb207e07656e6081308e15` | PR مغلق غير مدمج (#54) — أرشيف؛ لا يدمج كاملًا |
| `fix/mushaf-open-refresh-2026-12-21` | `5326300425e9447dde6f80049f3ff3e73ce6b3b2` | مدمج سابقًا (#202) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/mushaf-paper-and-bubble-settings-2026-12-19` | `44e8dd3ae7c2730e589dd195c7cd0ca7a0771ccd` | مدمج سابقًا (#160) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/mushaf-portrait-and-daily-wird-groups-2026-12-21` | `8588a4d9d33c77be7857e710076316b11c66b742` | مدمج سابقًا (#188) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/mushaf-settings-plan-group-selection-2026-12-21` | `5c295504d4d8adc6aa2f57391882387e1c729c72` | مدمج سابقًا (#189) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/pin-tanzil-metadata-sha-2026-12-09` | `515473da4b8256005dcf7b5b74d4cad621f57e98` | مدمج سابقًا (#49) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/prayer-scheduler-window-doc-2026-12-09` | `ecff1892024a9b26d9377a83bc85e16aa31c07c7` | مدمج سابقًا (#44) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/quran-ayah-card-format-no-wrapper-braces-2026-12-09` | `048aa9a57b3a228193666ccee17d7b24b08712a5` | مدمج سابقًا (#61) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/quran-entry-and-plan-reader-2026-12-21` | `83a71a18c4208104f1d2fd13ae627c29aa1be870` | مدمج سابقًا (#205) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/quran-metadata-integrity-2026-12-09` | `d849faea4cb0db39cfc6bebd9d65bfcb5d2365c0` | مدمج سابقًا (#42) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/quran-package-load-bounded-read-2026-12-08` | `d443aad60cc642a743a763af62c1981e5494122d` | مدمج سابقًا (#40) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/quran-word-tap-meaning-2026-12-08` | `19013109450d3ca4c79e43487a64baff03ec27e4` | مدمج سابقًا (#39) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/quran-ws-installer-pr68-clean-base-2026-12-09` | `bc3fa571de145bbbfb5f2bf51eb02fe0d01fd742` | مدمج سابقًا (#69) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/recitation-offline-library-2026-12-19` | `68a732ed229bf243c5020a35ba99ac5190f5e435` | PR مغلق غير مدمج (#148) — أرشيف؛ لا يدمج كاملًا |
| `fix/recitation-offline-library-v2-2026-12-19` | `52ad6617d783cbccaf47adb493b685a1b814d849` | PR مغلق غير مدمج (#149) — أرشيف؛ لا يدمج كاملًا |
| `fix/recitation-offline-library-v3-2026-12-19` | `0bdd5b7d254f5c585fed1ea2971a4e8c85bbf496` | PR مغلق غير مدمج (#150) — أرشيف؛ لا يدمج كاملًا |
| `fix/recitation-offline-library-v4-2026-12-19` | `1d747e9e472797ff35330c65f50ef484e861c8af` | مدمج سابقًا (#153) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/rotate-quran-catalog-signing-key-2026-12-10` | `0901c571cc444394723b70b8956a83b5b1b0ef5e` | مدمج سابقًا (#85) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/settings-quran-downloads-and-wird-ux-2026-12-19` | `88a1eedef905943a3c8ad493c61431e0e394b676` | PR مغلق غير مدمج (#145) — أرشيف؛ لا يدمج كاملًا |
| `fix/settings-quran-downloads-and-wird-ux-2026-12-19-mainline` | `f083e9f41d076ddafb63f247ab9521456e1b4adf` | مدمج سابقًا (#146) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/settings-quran-visible-render-2026-12-21` | `c39dba7e11ab61eaa6738648e01d80b06bd72451` | مدمج سابقًا (#184) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/stable-debug-signing-continuity-2026-12-09` | `cc1556ba3713134b078a505ab5ca8ec1a82ce7b8` | مدمج سابقًا (#59) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/tafsir-download-entrypoint-2026-12-19` | `8734d3bcbd9e8a95d101a6e1b721a2fe6fbc8541` | مدمج سابقًا (#155) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/tafsir-pins-and-license-2026-12-19` | `6acf6623f7711714fc395170b566e555892c5252` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `fix/unified-quran-ayah-brackets-v11-2026-12-09` | `87f08c6471033b1d5e3e8bcd271e43000c2f2855` | PR مغلق غير مدمج (#64) — أرشيف؛ لا يدمج كاملًا |
| `fix/unify-hijri-calendar-preferences-2026-12-19` | `2f114112b18098d8be7c0ea1f091ccf8f4b741b8` | مدمج سابقًا (#158) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/v11-quran-surah-al-mulk-routing-2026-12-09` | `98385b58255fadfa5308eb4275b7df2d2f7dc7a0` | مدمج سابقًا (#55) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/v2-plan-legacy-date-authoring-2026-12-21` | `d8a386650d8298560969a75d27701c2f169912aa` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `fix/v2-plan-legacy-date-authoring-build16-2026-12-21` | `caf0275b39a9e64fd4aaec5899e4f2191f25cf47` | PR مفتوح (#211) — مسار نشط |
| `fix/v2-primary-ux-stability-2026-12-19` | `4988a41c47aff0d45ba89845d5fdbdbb74da7cbe` | مدمج سابقًا (#139) — تاريخ محفوظ؛ لا يعاد دمجه |
| `fix/xlsx-import-fail-closed-2026-12-08` | `9894035197b52f25e97b53acde57f58410c59ca2` | مدمج سابقًا (#34) — تاريخ محفوظ؛ لا يعاد دمجه |
| `integration/adhkar-experience-main-sync-2026-12-08` | `c6ea87e3da1b0d3cee6fb6de6e9914223babef36` | مدمج سابقًا (#41) — تاريخ محفوظ؛ لا يعاد دمجه |
| `integration/azkar-management-center-v2-2026-12-18` | `4cbc14bf703ab0fb18dfa4f832593342fc7174c3` | PR مغلق غير مدمج (#137) — أرشيف؛ لا يدمج كاملًا |
| `integration/bubble-3d-build-candidate-2026-12-09` | `9c84084bfa6a7101dafa1df36a313ac460ddd238` | مدمج سابقًا (#77) — تاريخ محفوظ؛ لا يعاد دمجه |
| `integration/bubble-3d-mainline-2026-12-09` | `a958debf36d9b2f0897234160a8511e6a10fffa2` | PR مغلق غير مدمج (#75) — أرشيف؛ لا يدمج كاملًا |
| `integration/bubble-3d-verified-mainline-2026-12-09` | `9c84084bfa6a7101dafa1df36a313ac460ddd238` | PR مغلق غير مدمج (#76) — أرشيف؛ لا يدمج كاملًا |
| `integration/bubble-consolidation-2026-12-10` | `b58e2208f42c8a65872947ab2ec1681ad2939aff` | مدمج سابقًا (#87) — تاريخ محفوظ؛ لا يعاد دمجه |
| `integration/bubble-curtain-coordination-2026-12-09` | `7e7cfebb8bdcf90d6cf55727b2b2af8a6259f275` | PR مغلق غير مدمج (#51) — أرشيف؛ لا يدمج كاملًا |
| `integration/bubble-curtain-coordination-main-2026-12-09` | `d11b24c5bec65f66be24a6331496e67446a645f1` | مدمج سابقًا (#52) — تاريخ محفوظ؛ لا يعاد دمجه |
| `integration/curtain-and-outside-bubble-2026-12-09` | `ae663adf89e914e2a68d00a2ce0b1d089398be60` | PR مغلق غير مدمج (#56) — أرشيف؛ لا يدمج كاملًا |
| `integration/curtain-and-outside-bubble-mainline-2026-12-09` | `c54a99809d6eb8c2c5813155589dd300bcb9534f` | PR مغلق غير مدمج (#57) — أرشيف؛ لا يدمج كاملًا |
| `integration/daily-plan-mainline-2026-12-09` | `d56e2a80f148010cb47ac420505bd6a32aaa5a68` | مدمج سابقًا (#73) — تاريخ محفوظ؛ لا يعاد دمجه |
| `integration/daily-plan-mainline-2026-12-10` | `71ff76c95813d5a4dd5052ecbbddc28b204599a7` | مدمج سابقًا (#89) — تاريخ محفوظ؛ لا يعاد دمجه |
| `integration/quran-provenance-mainline-2026-12-09` | `47cae15f35557971fe13300370fbce7101ec8f92` | مدمج سابقًا (#58) — تاريخ محفوظ؛ لا يعاد دمجه |
| `integration/source-consolidation-2026-12-11` | `482ccab0eae376978a325f9b3904907f127f6571` | PR مغلق غير مدمج (#122) — أرشيف؛ لا يدمج كاملًا |
| `integration/v2-quran-assets-sources-2026-12-19` | `7b24edcb8c1dbe2c0d3e0c2e477c8e67db6ab70b` | مدمج سابقًا (#143) — تاريخ محفوظ؛ لا يعاد دمجه |
| `ops/external-sources-fetch-2026-12-19` | `75e8c590172d4f42515b5f73f33fa6607ff49b5f` | PR مغلق غير مدمج (#142) — أرشيف؛ لا يدمج كاملًا |
| `optimization/daily-plan-group-index-2026-12-11` | `cd97b23fa7b7fa8b381dadfc59a48b085275af99` | PR مغلق غير مدمج (#101) — أرشيف؛ لا يدمج كاملًا |
| `optimization/prayer-countdown-recomposition-2026-12-11` | `8889a17612f971e68f586f9f16c500c9020922e7` | PR مغلق غير مدمج (#100) — أرشيف؛ لا يدمج كاملًا |
| `optimization/prayer-dashboard-tick-isolation-2026-12-10` | `09552f221b89870db34c52e85c6858e18e88124e` | PR مغلق غير مدمج (#99) — أرشيف؛ لا يدمج كاملًا |
| `optimization/prayer-refresh-policy-tests-2026-12-11` | `ccf4e40a3cf6be3b6a8670199ecba0b4af036ed5` | PR مغلق غير مدمج (#110) — أرشيف؛ لا يدمج كاملًا |
| `optimization/quran-package-io-background-2026-12-10` | `8598d531260c8820f7ea9fde02e84c2a2dac800f` | PR مغلق غير مدمج (#95) — أرشيف؛ لا يدمج كاملًا |
| `optimization/remove-dead-xlsx-helpers-2026-12-10` | `a753eb1d6e3d91fb440d59589e53ec9d2468193e` | PR مغلق غير مدمج (#92) — أرشيف؛ لا يدمج كاملًا |
| `optimization/remove-unused-imports-2026-12-10` | `f8ea26cff54dc24661bb2ca36c19272d65fc4861` | PR مغلق غير مدمج (#94) — أرشيف؛ لا يدمج كاملًا |
| `optimization/remove-unused-mainactivity-composables-2026-12-10` | `5a1cd8235b2eb26926da4d1dc72c6fa13ea1682a` | PR مغلق غير مدمج (#93) — أرشيف؛ لا يدمج كاملًا |
| `quran-content` | `1c182bb1d560413b3f743f5ffb3a937ea4e3aa9d` | محتوى قرآن منفصل — احتفظ به كمسار نشر محتوى |
| `rebuild/clean-application-2026-12-11` | `ce36275eaed8eddc326f5fb24ab24e27ee1f9ffe` | مدمج سابقًا (#124) — تاريخ محفوظ؛ لا يعاد دمجه |
| `rebuild/dhikr-group-domain-foundation-2026-12-11` | `9513de92bca89857a8bca784d8a04820f4906e3d` | PR مغلق غير مدمج (#123) — أرشيف؛ لا يدمج كاملًا |
| `refactor/category-icon-mapper-2026-12-11` | `7ef711b72458bf04ee646254afff9aab041ae7f1` | PR مغلق غير مدمج (#107) — أرشيف؛ لا يدمج كاملًا |
| `refactor/compose-architecture-preserve-features-2026-12-11` | `810cdc0c17d3d1bbddc9a94e7254c6b64accde97` | PR مغلق غير مدمج (#103) — أرشيف؛ لا يدمج كاملًا |
| `refactor/content-display-mapper-2026-12-11` | `f4b5620b39d8ca5eb65443a43787f96b7f3a5f0d` | PR مغلق غير مدمج (#104) — أرشيف؛ لا يدمج كاملًا |
| `refactor/content-import-utilities-2026-12-11` | `fd6f051e3f3080de3f0997719c70d9545581cf33` | PR مغلق غير مدمج (#105) — أرشيف؛ لا يدمج كاملًا |
| `refactor/dhikr-order-scope-utility-2026-12-11` | `804f9d9785363888a6cf92f95343493a3f1bf2fd` | PR مغلق غير مدمج (#106) — أرشيف؛ لا يدمج كاملًا |
| `refactor/integrity-metric-component-2026-12-11` | `3e2b2b3dbc43667407aeb11812f7fbe46fd3947f` | PR مغلق غير مدمج (#108) — أرشيف؛ لا يدمج كاملًا |
| `refactor/navigation-item-component-2026-12-11` | `caebf11e2678d08684c100e36adf683d595ac997` | PR مغلق غير مدمج (#109) — أرشيف؛ لا يدمج كاملًا |
| `refactor/prayer-expandable-header-2026-12-11` | `e247d6b9b9d6f0fbba774fe76b544f775fcdb1b0` | PR مغلق غير مدمج (#112) — أرشيف؛ لا يدمج كاملًا |
| `refactor/prayer-times-resolver-2026-12-11` | `49897cbd84d8fc0b1fcf0f94c809be8d43b96ceb` | PR مغلق غير مدمج (#111) — أرشيف؛ لا يدمج كاملًا |
| `safety/mainactivity-pre-decomposition-2026-12-11` | `0fbb34a0b88bb29f11d6d4103d89e21e09c1cbc2` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `staging/azkar-domain-batch-2026-12-11` | `7d054850a5b13edf2d06fbc7b3740a0fcd614355` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `test/prayer-iqama-time-boundaries-2026-12-09` | `026a20290f3b6da37a9cd1cf96ca272b5768191c` | مدمج سابقًا (#45) — تاريخ محفوظ؛ لا يعاد دمجه |
| `test/user-storage-regression-coverage-2026-12-10` | `31f9eb727174587e385ccbdd34193103d95a0bc4` | PR مغلق غير مدمج (#97) — أرشيف؛ لا يدمج كاملًا |
| `work/complete-mushaf-download-center-2026-12-08` | `49696d6a12309078ddf8c59c06a70f6eb160ffd4` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `work/content-v1-codec-contract-2026-12-11` | `ebee2b00411905fefdcccfc560214ff46d69ab90` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `work/dhikr-placement-domain-2026-12-11` | `4cf528b0493c16698fefef35a17037597e52ebc9` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `work/mushaf-download-center-integrity` | `93d5ea00ac9c1040b1485568a25369a7bf94c73d` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `work/prayer-mushaf-download-center-integration` | `d7d3ce50a6993a855d5097c2f1eb90d77cf685d4` | مدمج سابقًا (#30) — تاريخ محفوظ؛ لا يعاد دمجه |
| `work/prayer-routine-ui-2026-12-17` | `7ca279de76311ba6a381b848f5436452a9609dbf` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `work/quran-catalog-clean-current-main-2026-12-08` | `5711c6aff02dfd35d38a614cef5eeb4979d58503` | مدمج سابقًا (#36) — تاريخ محفوظ؛ لا يعاد دمجه |
| `work/quran-catalog-main-sync-2026-12-08` | `443311bf9e3cd508606f7fd94c72f27c1170914d` | PR مغلق غير مدمج (#33) — أرشيف؛ لا يدمج كاملًا |
| `work/quran-content-publishing-2026-12-08` | `2133c2e327655f07a38fda2df16a8d07291b502c` | PR مغلق غير مدمج (#32) — أرشيف؛ لا يدمج كاملًا |
| `work/quran-rule-management-2026-12-18` | `ab6a759df180e45e57f428e89bfcb16254f3e9e5` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `work/v2-achievement-read-model-2026-12-17` | `5425d6d01e2d5794588bae94634f291e35890402` | PR مغلق غير مدمج (#131) — أرشيف؛ لا يدمج كاملًا |
| `work/v2-closure-archive-2026-12-17` | `d8c8f5e5fb7d80127f871106af3423e1ed4778b4` | لا يوجد PR مرتبط — محفوظ تاريخيًا/غير مراجع؛ لا يعاد استخدامه إلا بمراجعة انتقائية |
| `work/v2-closure-archive-audit-2026-12-17` | `36207affd331e7563babfbe35c90c70f3b3b20ec` | مدمج سابقًا (#128) — تاريخ محفوظ؛ لا يعاد دمجه |
| `work/v2-daily-plan-workspaces-preview-2026-12-17` | `43a1a78c03a82037663b50851dc81cd6f8647e0e` | مدمج سابقًا (#130) — تاريخ محفوظ؛ لا يعاد دمجه |

## Important interpretation
This is an archival index, not a feature acceptance certificate. Code already present in `main` is not merged again. Old branches containing partial or incompatible work remain isolated. V2 acceptance remains open until the daily-plan Create/View/Achievement flow, Mushaf rendering, reader navigation, and real phone/tablet checks are complete.
