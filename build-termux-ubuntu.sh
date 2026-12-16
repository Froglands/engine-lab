#!/usr/bin/env bash
set -e
# Jalankan di Ubuntu/proot dengan JDK 17, Gradle 8.9+, Android SDK terpasang.
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle belum terpasang. Pasang Gradle 8.9+ dan JDK 17 terlebih dahulu."
  exit 1
fi
gradle --no-daemon assembleDebug
echo
echo "APK: app/build/outputs/apk/debug/app-debug.apk"
