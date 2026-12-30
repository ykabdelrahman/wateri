#!/usr/bin/env bash
# Records the startup profile that ships in the release APK (app/src/release/generated/baselineProfiles).
# `./gradlew :app:generateBaselineProfile` does the same in one go, but keeps Gradle and the emulator in memory
# together. Here they take turns, which fits a small machine:
#
#   tools/release/baseline-profile.sh build     # Gradle only, then stop the daemon
#   tools/release/baseline-profile.sh record    # a phone or emulator (API 33+) only
set -euo pipefail
cd "$(dirname "$0")/../.."
app=app/build/outputs/apk/nonMinifiedRelease/app-nonMinifiedRelease.apk
tests=baselineprofile/build/outputs/apk/nonMinifiedRelease/baselineprofile-nonMinifiedRelease.apk
out=app/src/release/generated/baselineProfiles
remote=/sdcard/Android/media/com.wateri.baselineprofile

case "${1:-}" in
build)
    ./gradlew :app:assembleNonMinifiedRelease :baselineprofile:assembleNonMinifiedRelease
    ;;
record)
    adb install -r "$app"
    adb install -r "$tests"
    adb shell rm -rf "$remote"
    adb shell am instrument -w \
        -e androidx.benchmark.enabledRules BaselineProfile \
        -e androidx.benchmark.suppressErrors EMULATOR \
        com.wateri.baselineprofile/androidx.test.runner.AndroidJUnitRunner | tee /dev/stderr | grep -q '^OK'
    mkdir -p "$out"
    # The generator records one journey for both files: what to compile, and what to place first in the dex.
    recorded=$(adb shell ls "$remote" | tr -d '\r' | grep -E 'generate-startup-prof\.txt$' | head -1)
    adb pull "$remote/$recorded" "$out/baseline-prof.txt"
    cp "$out/baseline-prof.txt" "$out/startup-prof.txt"
    wc -l "$out"/*.txt
    ;;
*)
    echo "usage: $0 build|record" >&2
    exit 2
    ;;
esac
