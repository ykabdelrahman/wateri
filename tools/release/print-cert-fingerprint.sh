#!/usr/bin/env bash
# Prints the signing certificate (subject and SHA-256 fingerprint) of an APK; safe to share.
# Usage: tools/release/print-cert-fingerprint.sh [apk]   (default: the release APK)
set -euo pipefail

root="$(cd "$(dirname "$0")/../.." && pwd)"
apk="${1:-$root/app/build/outputs/apk/release/app-release.apk}"
apksigner="$(command -v apksigner || ls -d "${ANDROID_HOME:-$HOME/Android/Sdk}"/build-tools/*/apksigner | sort -V | tail -1)"

"$apksigner" verify --print-certs "$apk" | grep -E "DN:|SHA-256"
