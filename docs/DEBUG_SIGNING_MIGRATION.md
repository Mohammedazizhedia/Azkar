# Debug APK signing continuity — 2026-12-09

## Two different keys: installed Build 10 vs the user-provided stable Debug key

The user-provided key file was found in the Library:
- `AZKAR_DEBUG_KEYSTORE_BASE64.txt`, uploaded 2026-12-08 06:36 UTC.
- A second file `AZKAR_DEBUG_KEYSTORE_BASE64(1).txt` uploaded four seconds later is byte-for-byte identical.
- Both decode to the same 2,287-byte JKS (SHA-256: `da26e41134832bb919e91defb0014fd8c4566d623e1d8cddcc2f19e8712b1e2b`).
- The JKS contains one private-key entry, alias `azkar-debug`.
- Its X.509 certificate SHA-256 is `8c2d244d8751e5a993f89ba989d11c4539d7bd78525c4de3b00161c98de1ccb3`.

The associated GitHub Actions secret names supplied by the user are:
- Keystore bytes: `AZKAR_KEYSTORE_BASE64`
- Store password: `AZKAR_KEYSTORE_PASSWORD`
- Alias: `AZKAR_KEY_ALIAS`
- Private-key password: `AZKAR_KEY_PASSWORD`

The workflow reads the existing keystore secret `AZKAR_KEYSTORE_BASE64` and maps the existing password and alias secrets to the internal Debug signing environment variables. CI successfully decoded and opened this keystore, but its certificate fingerprint did not match the separately uploaded Debug keystore fingerprint (`8c2d...`). The actual public certificate fingerprint will be printed by the next verification run so we can identify whether this is the installed Build 10 key or another key. No secret values are printed. Do not ask the user to upload the keystore again or create another key.

## Installed Build 10 identity — verified from the exact Actions artifact

The Build 10 APK from Actions run [#1776](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47894715943), created 2026-12-07, was downloaded and its embedded `SIGNATURE-INFO.txt` and APK SHA-256 were checked directly.

- APK: `Azkar_v0.3.0-dev_build10_debug.apk`
- Application ID: `ai.bfb.azkar.debug`
- Android versionName: `0.3.0-dev-debug`
- versionCode: `10`
- APK SHA-256: `e9448689fbfa8face8b0ba28e77692b3751a951f01870c39c25c60e97ef9342a`
- Signing certificate SHA-256: `baf365309e0cc8022d406d20e3878af44d606c1600604611dffae7e8ddc118ac`
- Signer: generic Android Debug, RSA 2048.

## Compatibility finding — do not issue a normal update APK yet

The user-provided stable key fingerprint (`8c2d244d...`) does **not** match the installed Build 10 fingerprint (`baf365309e...`). Android will reject an APK signed by the new stable key as an in-place update of that Build 10 installation.

The original private key for Build 10 is not present in the downloaded Build 10 artifact; the artifact contains only the signed APK and public certificate information. The user-provided JKS is real and preserved, but it is a different key. This is a key-rotation/migration situation, not a missing-keystore situation.

Do not:
- claim the user never supplied a keystore;
- overwrite or regenerate the provided stable key;
- silently create an ephemeral Debug key;
- change application ID, version/build values, or Release signing;
- build or distribute an APK with the new key as though it updates the currently installed Build 10;
- ask the user to uninstall the app before a data-preserving migration is ready.

## CI safeguards added

- Keep Debug and Release keys separate.
- Read the existing keystore secret `AZKAR_KEYSTORE_BASE64` (not the nonexistent `AZKAR_DEBUG_KEYSTORE_BASE64`) and map the existing password/alias secrets to the Debug Gradle signing variables.
- Verify the JKS alias and certificate fingerprint in CI without producing an APK.
- Compare the resulting Debug APK signature again before any packaging.
- Require the explicit `allow_one_time_signing_migration` workflow input, default false, alongside `build_debug_apk`; no automatic push-triggered Debug APK build.
- The pinned fingerprint in `docs/DEBUG_SIGNING_CERT_SHA256` is the user-provided stable Debug key fingerprint, not the installed Build 10 certificate.

## Required next stage

1. Identify the actual certificate fingerprint from the existing `AZKAR_KEYSTORE_BASE64` secret. CI can open it, but the first check showed that it is not the uploaded Debug JKS fingerprint `8c2d244d...`. Compare the public fingerprint against the known installed Build 10 certificate before selecting the correct signing continuity path.
2. Design and implement a verified app-data export/import migration path, including integrity checks and a recovery procedure, before changing signing identity on the user's device.
3. Obtain the user's explicit approval for the one-time migration and explain that Android cannot accept the new signing key as an in-place update of Build 10.
4. Only after the data-safe migration is ready and all intended workstreams are merged with exact-main CI passing, build a Debug migration APK. Release remains out of scope.

## Build identity remains unchanged

- `VERSION=0.3.0-dev`
- `BUILD_NUMBER=10`
- Debug application ID: `ai.bfb.azkar.debug`
- Release application ID: `ai.bfb.azkar`

The content dataset version (for example JSON V11) is independent of Android Build 10.
