# Upload and Build Instructions

## Upload to GitHub from a tablet or phone
1. Download and extract `Azkar_Android_0.1.0.zip`.
2. Open the repository: https://github.com/Mohammedazizhedia/Azkar
3. Choose **Add file → Upload files**.
4. Select the files and folders *inside* the extracted `Azkar_Android_0.1.0` folder. Do not upload only the outer folder.
5. Commit the files to the default branch.

## Run the build
1. Open the repository's **Actions** tab.
2. Select **Android Build**.
3. Press **Run workflow** if it did not start automatically.
4. Wait for the job to finish.
5. Open the successful run and download the `azkar-debug-apk` artifact.

## If the workflow fails
Open the failed job, copy the first meaningful error and share it. Do not change toolchain versions randomly; diagnose the actual failure first.

The APK produced by this workflow is a debug APK for validation, not a signed production release.
