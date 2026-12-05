#!/usr/bin/env bash
set -euo pipefail

AVD_ROOT="${ANDROID_AVD_HOME:-$HOME/.android/avd}"
AVD_CONFIG="$AVD_ROOT/test.avd/config.ini"

if [[ ! -f "$AVD_CONFIG" ]]; then
  AVD_CONFIG="$(find "$HOME/.android/avd" -path '*/test.avd/config.ini' -print -quit)"
fi

if [[ -z "$AVD_CONFIG" || ! -f "$AVD_CONFIG" ]]; then
  echo "Android AVD config was not found under $AVD_ROOT" >&2
  find "$HOME/.android" -maxdepth 4 -type f -name config.ini -print >&2 || true
  exit 1
fi

if grep -q '^disk.dataPartition.size=' "$AVD_CONFIG"; then
  sed -i 's/^disk.dataPartition.size=.*/disk.dataPartition.size=2G/' "$AVD_CONFIG"
else
  printf '\ndisk.dataPartition.size=2G\n' >> "$AVD_CONFIG"
fi

grep -q '^disk.dataPartition.size=2G$' "$AVD_CONFIG"
echo "Configured AVD userdata partition: $(grep '^disk.dataPartition.size=' "$AVD_CONFIG")"
df -h "$HOME" "$AVD_ROOT"
