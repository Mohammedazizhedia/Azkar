#!/bin/sh
set -eu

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

adb install -r "$APP_APK"
adb install -r -t "$TEST_APK"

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
  echo "Android instrumentation reported a failure; collecting emulator diagnostics."
  echo "----- Recent AndroidRuntime / fatal exception lines -----"
  adb logcat -d -v threadtime -t 6000 | grep -E -i -C 8 'FATAL EXCEPTION|AndroidRuntime|Process:|Fatal signal|am_crash|instrumentation|NoClassDefFoundError|ExceptionInInitializerError' || true
  echo "----- Full recent logcat (last 6000 lines) -----"
  adb logcat -d -v threadtime -t 6000 || true
  echo "----- Installed instrumentation packages -----"
  adb shell pm list instrumentation || true
  exit 1
fi
if ! grep -Eq 'OK \([0-9]+ tests?\)' "$TEST_LOG"; then
  echo "Android instrumentation did not report a completed test summary."
  echo "----- Recent AndroidRuntime / fatal exception lines -----"
  adb logcat -d -v threadtime -t 6000 | grep -E -i -C 8 'FATAL EXCEPTION|AndroidRuntime|Process:|Fatal signal|am_crash|instrumentation' || true
  exit 1
fi
