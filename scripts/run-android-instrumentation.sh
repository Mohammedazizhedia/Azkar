#!/usr/bin/env bash
set -uo pipefail

DIAGNOSTICS_FILE="${RUNNER_TEMP:-/tmp}/azkar-instrumentation-logcat.txt"
ADB_BIN="${ANDROID_HOME:-/usr/local/lib/android/sdk}/platform-tools/adb"

collect_diagnostics() {
  "$ADB_BIN" logcat -d -v threadtime > "$DIAGNOSTICS_FILE" 2>/dev/null || true
}

trap 'collect_diagnostics' EXIT
trap 'collect_diagnostics; exit 143' TERM
trap 'collect_diagnostics; exit 130' INT

if [[ ! -x "$ADB_BIN" ]]; then
  echo "Android Debug Bridge not found at $ADB_BIN" >&2
  exit 1
fi

"$ADB_BIN" wait-for-device
BOOT_STATE="$("$ADB_BIN" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')"
if [[ "$BOOT_STATE" != "1" ]]; then
  echo "Android emulator did not report boot completion (sys.boot_completed=$BOOT_STATE)." >&2
  exit 1
fi

"$ADB_BIN" logcat -c || true
gradle --no-daemon --console=plain --stacktrace :androidApp:connectedDebugAndroidTest
