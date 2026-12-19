# Branch retention index — pre-consolidation snapshot

**Snapshot:** 2026-12-11
**Source baseline:** `main` at `189c471dcf6932bc8c57a896dddc6657093b8651`.
**Purpose:** Preserve every existing branch reference and record its relationship to PRs before consolidation. This is an inventory, not an instruction to delete branches.

## Inventory totals

- Branches in the pre-consolidation inventory: 103.
- Pull requests: 93 (22 open; 71 closed; 40 merged; 31 closed without merge).
- Branches with no associated PR in the inventory: 11.

## Retention rules

- Keep `main`, `quran-content`, and the verified MainActivity safety branch.
- Keep all branches backing open PRs until their code/docs are either integrated and verified or explicitly rejected.
- Merged branches and closed-unmerged branches remain preserved until final application acceptance; do not delete them during this recovery phase.
- Branches without a PR are **unclassified**, not automatically obsolete. Review their unique commits/files before any future archive or deletion.
- Before eventual deletion, verify the canonical main tree contains every required change, the archive index has the branch SHA, no active PR depends on it, and the user has approved final cleanup.

## Branch inventory

| Branch | Head SHA | Related PR(s) | Current classification |
|---|---|---|---|
| `audit/v11-hadith-authenticity-2026-12-09` | `b3e4938b82e48393e34c9c3144e5efb9a5adbc61` | #62 merged | PRESERVE — merged history |
| `audit/v11-quran-text-and-virtues-2026-12-09` | `24ae066156b3cb6f622a473d475d6a2ca0d5cb9c` | #63 merged | PRESERVE — merged history |
| `build/enable-debug-apk-from-main-push-2026-12-09` | `cff8ac98f527f17e55a08dc0489cbd5d2b590225` | #79 merged | PRESERVE — merged history |
| `docs/mushaf-master-prompt-roadmap-2026-12-08` | `a895d879e70994227bf458d17047ac63ee420d66` | #29 closed-unmerged | PRESERVE — closed unmerged; review |
| `docs/optimization-audit-2026-12-10` | `dc972964008f872c89c3cc39b50c266428e5aee3` | #96 open | KEEP — open PR |
| `docs/post-merge-state-2026-12-10` | `466f828934584c91652d5111718e23887d509744` | #91 open | KEEP — open PR |
| `docs/prayer-card-calendar-redesign-2026-12-11` | `8279ff0665fced44a57a62fb4ce955ade56c54ab` | #102 open | KEEP — open PR |
| `docs/project-memory-current-main-2026-12-10` | `42b35372d8221f561fc826d5d1c15d12accb47e0` | #90 merged | PRESERVE — merged history |
| `docs/project-memory-keeper-2026-12-09` | `b58d1894d63b9cc321a5e57dff8d6d147aa0ac1b` | #74 closed-unmerged | PRESERVE — closed unmerged; review |
| `docs/quran-kfgqpc-page-reference-audit-2026-12-09` | `a84151d1bb43a5c8502801a3bc45509ab2d1c90b` | #65 closed-unmerged | PRESERVE — closed unmerged; review |
| `docs/quran-page-metadata-audit-2026-12-09` | `b12e803cf218fbb4e81140e654334c5de6eac4b4` | #46 closed-unmerged | PRESERVE — closed unmerged; review |
| `docs/v11-adhkar-verification-ledger-2026-12-09` | `de02acfc82d7a0ac2dd860028640f16b27b8d003` | — | UNCLASSIFIED — inspect before archiving |
| `docs/v11-adhkar-verification-ledger-main-2026-12-09` | `5fc32c06a2d0c49853388240944eda10af3f951c` | #60 merged | PRESERVE — merged history |
| `docs/workstream-status-and-roadmap-2026-12-09` | `602894bd3711080a9b4a847e6bfd18e26279bd1f` | #53 merged | PRESERVE — merged history |
| `docs/workstream-status-optimization-2026-12-11` | `487e6d7ec12bfd5c350e516a03c5484240ab97c8` | #113 open | KEEP — open PR |
| `feat/mushaf-madinah-reader-wiring-2026-12-10` | `afb8d075a6bb8530c44cbc471200c8a55850ceea` | #82 closed-unmerged | PRESERVE — closed unmerged; review |
| `feat/publish-madinah-pages-catalog-2026-12-10` | `760597e7f32b8e311b08697f95bd3ad0a9b13837` | #83 merged | PRESERVE — merged history |
| `feature/3d-dhikr-bubble-studio-2026-12-09` | `966367f802087d92de76042a62585fd7d7686685` | #71 closed-unmerged | PRESERVE — closed unmerged; review |
| `feature/adhkar-experience-redesign-2026-12-08` | `df931c9491fcd10ac1b3308ef06cdf5519eeef2b` | #31 closed-unmerged | PRESERVE — closed unmerged; review |
| `feature/adhkar-experience-redesign-2026-12-08-clean` | `e1674eae0c5d6b723b435a09faf05ff3a73ad366` | — | UNCLASSIFIED — inspect before archiving |
| `feature/azkar-v11-mushaf-integration-2026-12-07` | `d28685693e065ed212dee955b7aa4f5d015237a1` | #22 merged | PRESERVE — merged history |
| `feature/bubble-experience-main-integration-2026-12-09` | `ad54f3ba75eb050219c6e1b5c28ab9a5a7b8bf96` | — | UNCLASSIFIED — inspect before archiving |
| `feature/daily-plan-accountability-2026-12-09` | `2ed659e3bee2880f7de2cd94bd912b3ed51bc74e` | #43 closed-unmerged | PRESERVE — closed unmerged; review |
| `feature/daily-plan-dhikr-experience-2026-12-07` | `771a6602200dd6f83ca02b438960371fef4b8b30` | #26 merged | PRESERVE — merged history |
| `feature/daily-plan-dhikr-session-2026-12-07` | `fc70b230847afd62d2e90aa270368ec393567f43` | — | UNCLASSIFIED — inspect before archiving |
| `feature/daily-plan-dhikr-session-mainline-2026-12-09` | `458b9299a1872b2cc4ebd3056f9b85e266b2d4e4` | #78 merged | PRESERVE — merged history |
| `feature/daily-plan-session-visibility-2026-12-09` | `a96e4a1df7fa7cb6a288692050f941501eb9d8d7` | #80 closed-unmerged | PRESERVE — closed unmerged; review |
| `feature/dhikr-encyclopedia-management-2026-12-10` | `cd119efd9bc224a2a2a3030e2e206ddc8897974a` | #98 open | KEEP — open PR |
| `feature/mushaf-json-merge-2026-12-07` | `6079eb17d65cf0dc733407d0d5a7a95384e59f29` | #21 closed-unmerged, #20 merged | PRESERVE — mixed PR history; review |
| `feature/mushaf-reader-redesign-2026-12-07` | `fcdd075e6bf7031d31bbbec304d98fcfaaafc757` | — | UNCLASSIFIED — inspect before archiving |
| `feature/outside-app-dhikr-bubble-2026-12-09` | `b70bdfba7186152552a30b8f67bb2768df38ec5a` | #50 closed-unmerged | PRESERVE — closed unmerged; review |
| `feature/prayer-experience-implementation` | `8687d19dd95ecdfdd2295312ce8e07685a550653` | #28 merged | PRESERVE — merged history |
| `feature/quran-wird-widget-2026-12-08` | `184f1804aea8c4735fe3b759289a71728ca08293` | #35 closed-unmerged | PRESERVE — closed unmerged; review |
| `feature/quran-wird-widget-clean-after-catalog-2026-12-08` | `fbf0f418ea0de8be57f639fd7bf2f3f0d3b955d8` | #38 merged | PRESERVE — merged history |
| `feature/quran-wird-widget-clean-current-main-2026-12-08` | `0fbf9dcf23d69002ead135317c6e6b42b38e2479` | #37 closed-unmerged | PRESERVE — closed unmerged; review |
| `feature/quran-ws-madinah-download-worker-2026-12-09` | `1055ea60956e1e3b0c85dd5d4c693fe166c70a87` | #72 merged | PRESERVE — merged history |
| `feature/quran-ws-madinah-pages-installer-2026-12-09` | `9098bd487a4c2585c4a8bfe3520a134b02b588aa` | #68 closed-unmerged | PRESERVE — closed unmerged; review |
| `feature/quran-ws-mushaf-engine-final-2026-12-09` | `d588e56a22ffb6e2dfa502faafb25c7c2e2a164c` | #67 merged | PRESERVE — merged history |
| `feature/quran-ws-mushaf-engine-integration-2026-12-09` | `7b6f150890cc09822d39895c01f3108be7db850d` | #66 closed-unmerged | PRESERVE — closed unmerged; review |
| `fix/adhkar-file-import` | `e5455d5c87a3351de021df9dd99073b7d92dedef` | #3 closed-unmerged | PRESERVE — closed unmerged; review |
| `fix/apk-importer-tests-2026-12-07` | `8dd733db50f63f9e8e09062499d50c1e91168acd` | #16 merged | PRESERVE — merged history |
| `fix/bubble-palette-and-external-visibility-2026-12-10` | `598457ba3b9535c0c69a5b20038bd3a8658811a2` | #86 closed-unmerged | PRESERVE — closed unmerged; review |
| `fix/bubble-reading-speed-hold-2026-12-10` | `689745b0894a78f31d5a2f212332b14de7b406b0` | #84 closed-unmerged | PRESERVE — closed unmerged; review |
| `fix/curtain-cards-icons-reorder-2026-12-09` | `e8761c04064a77d16ca59e54dc093db90071023a` | — | UNCLASSIFIED — inspect before archiving |
| `fix/curtain-cards-icons-reorder-current-main-2026-12-09` | `39a1a2f2f081bd75d020f9b7f3188a6a73911b3d` | #81 closed-unmerged | PRESERVE — closed unmerged; review |
| `fix/curtain-cards-icons-reorder-current-mainline-2026-12-10` | `e34f7d401769d95bfd730c133d6d4f54c2ff32d3` | #88 merged | PRESERVE — merged history |
| `fix/curtain-disabled-entrypoints-2026-12-09` | `a4418ca581c5fff35a8f05f75d067126c02f349b` | #47 closed-unmerged | PRESERVE — closed unmerged; review |
| `fix/import-contracts-and-arabic-counts-20261207` | `aa45d7b693b87e570a7ab9a25d0a3f5015b27736` | #19 merged | PRESERVE — merged history |
| `fix/importer-matrix-regression-20261207` | `0f468e5f8591bd36246d63d324ae34edfbd4d9c4` | #17 closed-unmerged | PRESERVE — closed unmerged; review |
| `fix/importer-matrix-regression-v2-20261207` | `d0865ad60e0744796c7b64865d76c1b736bc781a` | #18 merged | PRESERVE — merged history |
| `fix/matrix-import-projection-audit-2026-12-09` | `549473305c2ac267bafb207e07656e6081308e15` | #54 closed-unmerged | PRESERVE — closed unmerged; review |
| `fix/pin-tanzil-metadata-sha-2026-12-09` | `515473da4b8256005dcf7b5b74d4cad621f57e98` | #49 merged | PRESERVE — merged history |
| `fix/prayer-scheduler-window-doc-2026-12-09` | `ecff1892024a9b26d9377a83bc85e16aa31c07c7` | #44 merged | PRESERVE — merged history |
| `fix/quran-ayah-card-format-no-wrapper-braces-2026-12-09` | `048aa9a57b3a228193666ccee17d7b24b08712a5` | #61 merged | PRESERVE — merged history |
| `fix/quran-metadata-integrity-2026-12-09` | `d849faea4cb0db39cfc6bebd9d65bfcb5d2365c0` | #42 merged | PRESERVE — merged history |
| `fix/quran-package-load-bounded-read-2026-12-08` | `d443aad60cc642a743a763af62c1981e5494122d` | #40 merged | PRESERVE — merged history |
| `fix/quran-word-tap-meaning-2026-12-08` | `19013109450d3ca4c79e43487a64baff03ec27e4` | #39 merged | PRESERVE — merged history |
| `fix/quran-ws-installer-pr68-clean-base-2026-12-09` | `bc3fa571de145bbbfb5f2bf51eb02fe0d01fd742` | #69 merged | PRESERVE — merged history |
| `fix/rotate-quran-catalog-signing-key-2026-12-10` | `0901c571cc444394723b70b8956a83b5b1b0ef5e` | #85 merged | PRESERVE — merged history |
| `fix/stable-debug-signing-continuity-2026-12-09` | `cc1556ba3713134b078a505ab5ca8ec1a82ce7b8` | #59 merged | PRESERVE — merged history |
| `fix/unified-quran-ayah-brackets-v11-2026-12-09` | `87f08c6471033b1d5e3e8bcd271e43000c2f2855` | #64 closed-unmerged | PRESERVE — closed unmerged; review |
| `fix/v11-quran-surah-al-mulk-routing-2026-12-09` | `98385b58255fadfa5308eb4275b7df2d2f7dc7a0` | #55 merged | PRESERVE — merged history |
| `fix/xlsx-import-fail-closed-2026-12-08` | `9894035197b52f25e97b53acde57f58410c59ca2` | #34 merged | PRESERVE — merged history |
| `integration/adhkar-experience-main-sync-2026-12-08` | `c6ea87e3da1b0d3cee6fb6de6e9914223babef36` | #41 merged | PRESERVE — merged history |
| `integration/bubble-3d-build-candidate-2026-12-09` | `9c84084bfa6a7101dafa1df36a313ac460ddd238` | #77 merged | PRESERVE — merged history |
| `integration/bubble-3d-mainline-2026-12-09` | `a958debf36d9b2f0897234160a8511e6a10fffa2` | #75 closed-unmerged | PRESERVE — closed unmerged; review |
| `integration/bubble-3d-verified-mainline-2026-12-09` | `9c84084bfa6a7101dafa1df36a313ac460ddd238` | #76 closed-unmerged | PRESERVE — closed unmerged; review |
| `integration/bubble-consolidation-2026-12-10` | `b58e2208f42c8a65872947ab2ec1681ad2939aff` | #87 merged | PRESERVE — merged history |
| `integration/bubble-curtain-coordination-2026-12-09` | `7e7cfebb8bdcf90d6cf55727b2b2af8a6259f275` | #51 closed-unmerged | PRESERVE — closed unmerged; review |
| `integration/bubble-curtain-coordination-main-2026-12-09` | `d11b24c5bec65f66be24a6331496e67446a645f1` | #52 merged | PRESERVE — merged history |
| `integration/curtain-and-outside-bubble-2026-12-09` | `ae663adf89e914e2a68d00a2ce0b1d089398be60` | #56 closed-unmerged | PRESERVE — closed unmerged; review |
| `integration/curtain-and-outside-bubble-mainline-2026-12-09` | `c54a99809d6eb8c2c5813155589dd300bcb9534f` | #57 closed-unmerged | PRESERVE — closed unmerged; review |
| `integration/daily-plan-mainline-2026-12-09` | `d56e2a80f148010cb47ac420505bd6a32aaa5a68` | #73 merged | PRESERVE — merged history |
| `integration/daily-plan-mainline-2026-12-10` | `71ff76c95813d5a4dd5052ecbbddc28b204599a7` | #89 merged | PRESERVE — merged history |
| `integration/quran-provenance-mainline-2026-12-09` | `47cae15f35557971fe13300370fbce7101ec8f92` | #58 merged | PRESERVE — merged history |
| `main` | `189c471dcf6932bc8c57a896dddc6657093b8651` | — | KEEP — canonical/content/safety |
| `optimization/daily-plan-group-index-2026-12-11` | `cd97b23fa7b7fa8b381dadfc59a48b085275af99` | #101 open | KEEP — open PR |
| `optimization/prayer-countdown-recomposition-2026-12-11` | `8889a17612f971e68f586f9f16c500c9020922e7` | #100 closed-unmerged | PRESERVE — closed unmerged; review |
| `optimization/prayer-dashboard-tick-isolation-2026-12-10` | `09552f221b89870db34c52e85c6858e18e88124e` | #99 open | KEEP — open PR |
| `optimization/prayer-refresh-policy-tests-2026-12-11` | `ccf4e40a3cf6be3b6a8670199ecba0b4af036ed5` | #110 open | KEEP — open PR |
| `optimization/quran-package-io-background-2026-12-10` | `8598d531260c8820f7ea9fde02e84c2a2dac800f` | #95 open | KEEP — open PR |
| `optimization/remove-dead-xlsx-helpers-2026-12-10` | `a753eb1d6e3d91fb440d59589e53ec9d2468193e` | #92 open | KEEP — open PR |
| `optimization/remove-unused-imports-2026-12-10` | `f8ea26cff54dc24661bb2ca36c19272d65fc4861` | #94 open | KEEP — open PR |
| `optimization/remove-unused-mainactivity-composables-2026-12-10` | `5a1cd8235b2eb26926da4d1dc72c6fa13ea1682a` | #93 open | KEEP — open PR |
| `quran-content` | `3005411ce007d4e11eb0afd93c35b3a121e09e38` | — | KEEP — canonical/content/safety |
| `refactor/category-icon-mapper-2026-12-11` | `7ef711b72458bf04ee646254afff9aab041ae7f1` | #107 open | KEEP — open PR |
| `refactor/compose-architecture-preserve-features-2026-12-11` | `810cdc0c17d3d1bbddc9a94e7254c6b64accde97` | #103 open | KEEP — open PR |
| `refactor/content-display-mapper-2026-12-11` | `f4b5620b39d8ca5eb65443a43787f96b7f3a5f0d` | #104 open | KEEP — open PR |
| `refactor/content-import-utilities-2026-12-11` | `fd6f051e3f3080de3f0997719c70d9545581cf33` | #105 open | KEEP — open PR |
| `refactor/dhikr-order-scope-utility-2026-12-11` | `804f9d9785363888a6cf92f95343493a3f1bf2fd` | #106 open | KEEP — open PR |
| `refactor/integrity-metric-component-2026-12-11` | `3e2b2b3dbc43667407aeb11812f7fbe46fd3947f` | #108 open | KEEP — open PR |
| `refactor/navigation-item-component-2026-12-11` | `caebf11e2678d08684c100e36adf683d595ac997` | #109 open | KEEP — open PR |
| `refactor/prayer-expandable-header-2026-12-11` | `e247d6b9b9d6f0fbba774fe76b544f775fcdb1b0` | #112 open | KEEP — open PR |
| `refactor/prayer-times-resolver-2026-12-11` | `49897cbd84d8fc0b1fcf0f94c809be8d43b96ceb` | #111 open | KEEP — open PR |
| `safety/mainactivity-pre-decomposition-2026-12-11` | `0fbb34a0b88bb29f11d6d4103d89e21e09c1cbc2` | — | KEEP — canonical/content/safety |
| `test/prayer-iqama-time-boundaries-2026-12-09` | `026a20290f3b6da37a9cd1cf96ca272b5768191c` | #45 merged | PRESERVE — merged history |
| `test/user-storage-regression-coverage-2026-12-10` | `31f9eb727174587e385ccbdd34193103d95a0bc4` | #97 open | KEEP — open PR |
| `work/complete-mushaf-download-center-2026-12-08` | `49696d6a12309078ddf8c59c06a70f6eb160ffd4` | — | UNCLASSIFIED — inspect before archiving |
| `work/mushaf-download-center-integrity` | `93d5ea00ac9c1040b1485568a25369a7bf94c73d` | — | UNCLASSIFIED — inspect before archiving |
| `work/prayer-mushaf-download-center-integration` | `d7d3ce50a6993a855d5097c2f1eb90d77cf685d4` | #30 merged | PRESERVE — merged history |
| `work/quran-catalog-clean-current-main-2026-12-08` | `5711c6aff02dfd35d38a614cef5eeb4979d58503` | #36 merged | PRESERVE — merged history |
| `work/quran-catalog-main-sync-2026-12-08` | `443311bf9e3cd508606f7fd94c72f27c1170914d` | #33 closed-unmerged | PRESERVE — closed unmerged; review |
| `work/quran-content-publishing-2026-12-08` | `2133c2e327655f07a38fda2df16a8d07291b502c` | #32 closed-unmerged | PRESERVE — closed unmerged; review |

## Deletion gate

No branch in this inventory is deleted by this consolidation. Branch deletion is deferred until the application has passed final code review, CI, data-integrity checks, install/update validation, and target-device acceptance, followed by explicit user approval.