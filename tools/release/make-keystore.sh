#!/usr/bin/env bash
# Generates a release keystore and the matching keystore.properties at the repo root (gitignored).
# Usage: tools/release/make-keystore.sh [alias]
# The keystore goes to $WATERI_KEYSTORE (default ~/.wateri/release.jks), outside the repo.
# The password comes from WATERI_STORE_PASSWORD, or a random 32-character one is generated; it is
# written only to keystore.properties and never printed. Back up ~/.wateri/ and keystore.properties:
# losing them means no future update can be installed over an existing release (see docs/RELEASE.md).
set -euo pipefail

root="$(cd "$(dirname "$0")/../.." && pwd)"
alias="${1:-wateri}"
store="${WATERI_KEYSTORE:-$HOME/.wateri/release.jks}"
props="$root/keystore.properties"

if [[ -e "$store" || -e "$props" ]]; then
    echo "Refusing to overwrite $store or $props; move them away first." >&2
    exit 1
fi

store_pw="${WATERI_STORE_PASSWORD:-}"
if [[ -z "$store_pw" ]]; then
    store_pw="$(LC_ALL=C tr -dc 'A-Za-z0-9' </dev/urandom | head -c 32 || true)"
fi
# PKCS12 keystores use one password for the store and the key.
key_pw="$store_pw"
export WATERI_PW="$store_pw"

umask 077
mkdir -p "$(dirname "$store")"
keytool -genkeypair \
    -keystore "$store" -storetype PKCS12 \
    -alias "$alias" -keyalg RSA -keysize 4096 -validity 10000 \
    -storepass:env WATERI_PW -keypass:env WATERI_PW \
    -dname "CN=Wateri, O=Wateri, C=EG" 2>&1 | grep -v -i pass || true
[[ -s "$store" ]] || { echo "keytool failed" >&2; exit 1; }

cat > "$props" <<PROPS
storeFile=$store
storePassword=$store_pw
keyAlias=$alias
keyPassword=$key_pw
PROPS
echo "Wrote $store and $props. ./gradlew :app:assembleRelease now signs with this key."
