#!/bin/sh
set -eu

run_gradle_with_transient_retry() {
  attempt=1
  status=0
  log_file="${RUNNER_TEMP}/azkar-emulator-gradle.log"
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

if [ "$AZKAR_FULL_ANDROID_TESTS" = "true" ]; then
  echo "Release candidate: run the complete Android instrumentation suite."
  run_gradle_with_transient_retry :androidApp:connectedDebugAndroidTest
else
  echo "Pull-request smoke: run the app launch instrumentation test only; the full suite is reserved for the release candidate."
  run_gradle_with_transient_retry :androidApp:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=ai.bfb.azkar.MainActivityLaunchTest
fi
