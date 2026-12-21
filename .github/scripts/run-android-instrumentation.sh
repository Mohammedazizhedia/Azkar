#!/bin/sh
set -eu

DIAG_DIR="${RUNNER_TEMP}/azkar-emulator-diagnostics"
mkdir -p "$DIAG_DIR"

collect_emulator_diagnostics() {
  status="${1:-unknown}"
  echo "Instrumentation script exit status: $status" > "$DIAG_DIR/summary.txt"
  echo "Package under test: ai.bfb.azkar.debug" >> "$DIAG_DIR/summary.txt"
  echo "Captured at: $(date -u +%Y-%m-%dT%H:%M:%SZ)" >> "$DIAG_DIR/summary.txt"
  if [ -f "${RUNNER_TEMP}/azkar-instrumentation-results.log" ]; then
    cp "${RUNNER_TEMP}/azkar-instrumentation-results.log" "$DIAG_DIR/instrumentation-results.log" || true
  fi
  if command -v adb >/dev/null 2>&1; then
    adb devices -l > "$DIAG_DIR/adb-devices-before-root.txt" 2>&1 || true
    adb root > "$DIAG_DIR/adb-root.txt" 2>&1 || true
    adb wait-for-device >/dev/null 2>&1 || true
    adb devices -l > "$DIAG_DIR/adb-devices.txt" 2>&1 || true
    adb logcat -b all -d -v threadtime > "$DIAG_DIR/logcat-all.txt" 2>&1 || true
    adb logcat -b crash -d -v threadtime > "$DIAG_DIR/logcat-crash.txt" 2>&1 || true
    adb shell dumpsys activity lastanr > "$DIAG_DIR/activity-lastanr.txt" 2>&1 || true
    adb shell dumpsys activity processes > "$DIAG_DIR/activity-processes.txt" 2>&1 || true
    adb shell dumpsys activity exit-info ai.bfb.azkar.debug > "$DIAG_DIR/azkar-exit-info.txt" 2>&1 || true
    adb shell dumpsys dropbox --print data_app_anr > "$DIAG_DIR/dropbox-data-app-anr.txt" 2>&1 || true
    adb shell dumpsys dropbox --print system_app_anr > "$DIAG_DIR/dropbox-system-app-anr.txt" 2>&1 || true
    TRACE_PATH="$(sed -n 's/.*trace=//p' "$DIAG_DIR/azkar-exit-info.txt" | tail -n 1 | tr -d '\r')"
    if [ -n "$TRACE_PATH" ]; then
      adb pull "$TRACE_PATH" "$DIAG_DIR/azkar-exit-trace.gz" > "$DIAG_DIR/azkar-exit-trace-pull.txt" 2>&1 || true
    fi
    adb shell ls -lt /data/tombstones > "$DIAG_DIR/tombstone-directory.txt" 2>&1 || true
    adb pull /data/tombstones/. "$DIAG_DIR/tombstones" > "$DIAG_DIR/tombstones-pull.txt" 2>&1 || true
    adb shell dumpsys meminfo ai.bfb.azkar.debug > "$DIAG_DIR/azkar-meminfo.txt" 2>&1 || true
    adb shell dumpsys cpuinfo > "$DIAG_DIR/cpuinfo.txt" 2>&1 || true
    adb shell ps -A -o USER,PID,PPID,NAME,ARGS > "$DIAG_DIR/processes.txt" 2>&1 || adb shell ps -A > "$DIAG_DIR/processes.txt" 2>&1 || true
    adb shell ls -la /data/anr > "$DIAG_DIR/anr-directory.txt" 2>&1 || true
    adb pull /data/anr/. "$DIAG_DIR/anr-files" > "$DIAG_DIR/anr-pull.txt" 2>&1 || true
    adb shell cat /data/anr/* > "$DIAG_DIR/anr-traces.txt" 2>&1 || true
    adb shell pm list instrumentation > "$DIAG_DIR/instrumentations.txt" 2>&1 || true
  fi
  echo "Diagnostic capture completed; some protected Android files may be inaccessible on a non-root emulator." >> "$DIAG_DIR/summary.txt"
}

on_exit() {
  result=$?
  if [ "$result" -ne 0 ]; then
    echo "Failure detected; capturing ANR, process, crash, and full logcat diagnostics."
    collect_emulator_diagnostics "$result"
  fi
  exit "$result"
}
trap on_exit EXIT

run_gradle_with_transient_retry() {
  attempt=1
  status=0
  log_file="${RUNNER_TEMP}/azkar-instrumentation-gradle.log"
  while [ "$attempt" -le 4 ]; do
    if gradle --no-daemon --console=plain --stacktrace --no-parallel --max-workers=2 "$@" >"$log_file" 2>&1; then
      cat "$log_file"
      return 0
    else
      status=$?
      cat "$log_file"
    fi
    if grep -Eqi 'status code (429|5[0-9]{2})|HTTP (response code: )?(429|5[0-9]{2})|Too Many Requests|Service Unavailable|Bad Gateway|Gateway Timeout|temporarily unavailable' "$log_file" && [ "$attempt" -lt 4 ]; then
      next_attempt=$((attempt + 1))
      case "$attempt" in
        1) delay=30 ;;
        2) delay=60 ;;
        *) delay=120 ;;
      esac
      echo "Transient Maven/repository failure; retry $next_attempt/4 after $delay seconds."
      sleep "$delay"
      attempt=$next_attempt
    else
      return "$status"
    fi
  done
  return "$status"
}

# Keep emulator execution independent from AGP's EmulatorConsole connection.
run_gradle_with_transient_retry :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest

adb start-server >/dev/null
adb wait-for-device
boot_completed=0
attempt=1
while [ "$attempt" -le 180 ]; do
  boot_completed="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
  if [ "$boot_completed" = "1" ]; then break; fi
  sleep 2
  attempt=$((attempt + 1))
done
if [ "$boot_completed" != "1" ]; then
  echo "Android emulator did not report sys.boot_completed=1."
  exit 1
fi

APP_APK="androidApp/build/outputs/apk/debug/androidApp-debug.apk"
TEST_APK="androidApp/build/outputs/apk/androidTest/debug/androidApp-debug-androidTest.apk"
test -s "$APP_APK"
test -s "$TEST_APK"

# Record the exact APK/Dex footprint before installation so ART verification
# time can be correlated with package size and multidex layout.
{
  echo "Debug APK: $APP_APK"
  stat -c 'APK bytes: %s' "$APP_APK"
  sha256sum "$APP_APK"
  echo "DEX entries:"
  unzip -l "$APP_APK" | awk '/classes[0-9]*\.dex$/ { print; count++; total += $1 } END { printf "DEX count: %d\nDEX total bytes: %d\n", count, total }'
} > "$DIAG_DIR/apk-dex-report.txt"

# This emulator is disposable. Remove every installed Azkar package variant
# (including legacy IDs if any) so old receivers/processes cannot survive into
# the V2 launch test. Preserve the inventory and uninstall outcomes as evidence.
adb shell pm list packages > "$DIAG_DIR/packages-before-cleanup.txt"
adb shell pm list packages | tr -d '\r' | sed 's/^package://' | grep -i azkar > "$DIAG_DIR/matching-packages.txt" || true
: > "$DIAG_DIR/package-cleanup.txt"
while IFS= read -r package; do
  [ -n "$package" ] || continue
  adb shell am force-stop "$package" >> "$DIAG_DIR/package-cleanup.txt" 2>&1 || true
  adb uninstall "$package" >> "$DIAG_DIR/package-cleanup.txt" 2>&1 || true
done < "$DIAG_DIR/matching-packages.txt"
adb shell pm list packages | tr -d '\r' | grep -i azkar > "$DIAG_DIR/packages-after-cleanup.txt" || true
if [ -s "$DIAG_DIR/packages-after-cleanup.txt" ]; then
  echo "Azkar packages remain after cleanup:"
  cat "$DIAG_DIR/packages-after-cleanup.txt"
  exit 1
fi

adb install -r "$APP_APK"
adb install -r -t "$TEST_APK"

# The emulator's first instrumentation bind otherwise verifies the full DEX
# payload on the app process main thread. Precompile both installed packages
# before launching AndroidJUnitRunner to avoid a cold-start ANR on slow runners.
{
  echo "Precompiling target app with ART speed mode."
  adb shell cmd package compile -m speed -f ai.bfb.azkar.debug
  echo "Precompiling instrumentation package with ART speed mode."
  adb shell cmd package compile -m speed -f ai.bfb.azkar.debug.test
} > "$DIAG_DIR/art-precompile.txt" 2>&1

# Launch the real application directly before AndroidJUnitRunner. This keeps
# app startup health independent from failures in the instrumentation runtime.
LAUNCH_LOG="$DIAG_DIR/main-activity-launch.txt"
adb logcat -c
adb shell am force-stop ai.bfb.azkar.debug
adb shell am start -W -n ai.bfb.azkar.debug/ai.bfb.azkar.MainActivity > "$LAUNCH_LOG" 2>&1
sleep 12
APP_PID="$(adb shell pidof ai.bfb.azkar.debug | tr -d '\r' || true)"
adb shell dumpsys activity activities > "$DIAG_DIR/main-activity-state.txt" 2>&1
adb logcat -d -v threadtime > "$DIAG_DIR/main-activity-logcat.txt"
if [ -z "$APP_PID" ] || grep -Eq 'FATAL EXCEPTION|ANR in ai\.bfb\.azkar\.debug' "$DIAG_DIR/main-activity-logcat.txt"; then
  echo "MainActivity did not remain alive after direct launch."
  cat "$LAUNCH_LOG"
  grep -E 'FATAL EXCEPTION|ANR in ai\.bfb\.azkar\.debug|Process: ai\.bfb\.azkar\.debug' "$DIAG_DIR/main-activity-logcat.txt" || true
  exit 1
fi
echo "MainActivity direct launch succeeded; process $APP_PID remained alive for 12 seconds." | tee -a "$LAUNCH_LOG"
adb shell am force-stop ai.bfb.azkar.debug


INSTRUMENTATION="$(adb shell pm list instrumentation | tr -d '\r' | grep 'androidx.test.runner.AndroidJUnitRunner' | grep 'target=ai.bfb.azkar.debug' | sed -n 's/^instrumentation:\([^ ]*\).*/\1/p' | head -n 1)"
if [ -z "$INSTRUMENTATION" ]; then
  echo "Could not resolve the installed AndroidJUnitRunner for ai.bfb.azkar.debug."
  adb shell pm list instrumentation
  exit 1
fi

TEST_LOG="${RUNNER_TEMP}/azkar-instrumentation-results.log"
set +e
if [ "$AZKAR_FULL_ANDROID_TESTS" = "true" ]; then
  echo "Release candidate: run the complete Android instrumentation suite through ADB."
  adb shell am instrument -w -r "$INSTRUMENTATION" >"$TEST_LOG" 2>&1
else
  echo "Pull-request smoke: run MainActivityLaunchTest through ADB."
  adb shell am instrument -w -r -e class ai.bfb.azkar.MainActivityLaunchTest "$INSTRUMENTATION" >"$TEST_LOG" 2>&1
fi
instrumentation_status=$?
set -e
cat "$TEST_LOG"
if [ "$instrumentation_status" -ne 0 ] || grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED|shortMsg=Process crashed' "$TEST_LOG"; then
  echo "Android instrumentation reported a failure; full diagnostics will be captured by the exit trap."
  adb logcat -b crash -d -v threadtime || true
  exit 1
fi
if ! grep -Eq 'OK \([0-9]+ tests?\)' "$TEST_LOG"; then
  echo "Android instrumentation did not report a completed test summary."
  echo "Instrumentation returned no completed test summary; full diagnostics will be captured by the exit trap."
  exit 1
fi
