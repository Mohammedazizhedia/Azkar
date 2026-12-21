## 2026-12-21 — V2 editing beside unverified legacy dates

- A valid V1 date without an exact-date verified migration journal must not silently appear as an empty V2 plan or block all V2 authoring.
- Keep the V1 source and progress untouched. Expose a separate V2 projection with a persistent notice and explicit legacy-plan route.
- Do not merge legacy tasks/progress into V2 until the exact-date fingerprint, staged payload and identity mapping pass the verified migration gate.
- Corrupt data, mismatched dates, incomplete staged migration payloads and fingerprint mismatches remain fail-closed.
- Build 15 is already a verified artifact; this code follow-up uses BUILD_NUMBER 16. Keep VERSION 0.3.0-dev, app ID and stable signing key unchanged.

---

