# Architecture & Product Decisions

| Decision | Current choice | Notes |
|---|---|---|
| Active platform | Android only | HarmonyOS deferred |
| UI | Kotlin + Jetpack Compose | Native Android |
| Minimum Android | API 26 | Reassess only with compatibility evidence |
| Content model | Offline-first | Optional downloadable content |
| Google services | Excluded | Google Mode A |
| Language | Follow device language | Arabic and English support planned |
| App lock | Optional, off by default | User-controlled |
| Package ID | `ai.bfb.azkar` | Do not change after stable release without approval |
| Version | `0.1.0` | Semantic Versioning |
| Build number | `1` | Increase for each approved build |

## Change control
Do not delete or materially weaken an approved requirement without explicit user approval. Record new decisions here and update `PROJECT_STATE.md`, `ROADMAP.md`, and `CHANGELOG.md` in the same change batch.
