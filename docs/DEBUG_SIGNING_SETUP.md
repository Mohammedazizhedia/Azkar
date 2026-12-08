# Stable Debug signing setup

## Why this is needed

Android only installs an update over an existing app when the application ID and signing certificate match. The CI runner's default Android Debug keystore is temporary, so each workflow run can produce a different certificate. This caused the previous Debug APK to require uninstalling before the next build.

## One-time maintainer action

1. Open the repository on GitHub: **Settings → Secrets and variables → Actions**.
2. Choose **New repository secret**.
3. Set the name to `AZKAR_DEBUG_KEYSTORE_BASE64`.
4. Set the value to the complete one-line contents of the separately supplied `AZKAR_DEBUG_KEYSTORE_BASE64.txt` file.
5. Save the secret, then rerun the **Android Build** workflow (or push the next approved feature-branch commit).

The workflow decodes the secret into the runner's temporary directory, validates the keystore, and signs only the Debug variant with it. The build metadata must report `Debug signing continuity: stable` after this setup.

## Key details

- Alias: `azkar-debug`
- Store/key password: `azkar-debug-only`
- Secret name: `AZKAR_DEBUG_KEYSTORE_BASE64`
- Expected certificate SHA-256: `8c2d244d8751e5a993f89ba989d11c4539d7bd78525c4de3b00161c98de1ccb3`

## Security boundary

This is a development-only signing key for `ai.bfb.azkar.debug`. Never commit the keystore or Base64 contents to this public repository. Never use this key to sign Release or production APKs. Release signing remains a separate, unconfigured process. Anyone who can read the Actions secret or obtain the private keystore can sign another Debug APK with the same identity; restrict repository and secret access accordingly.

Until the secret is configured, the workflow falls back to a temporary runner Debug key and marks the artifact `ephemeral`. Such APKs can require uninstalling the previous Debug app and should not be distributed as seamless updates.


## Important distinction: Debug key vs. installed-app update

This Debug-only key is not the application release key and cannot update a Release APK with package ID `ai.bfb.azkar`. The release-signed test workflow uses the existing `AZKAR_KEYSTORE_BASE64`, `AZKAR_KEYSTORE_PASSWORD`, `AZKAR_KEY_ALIAS`, and `AZKAR_KEY_PASSWORD` secrets and builds the Release variant. Never use the Debug key as a substitute for the installed app's signing certificate.
