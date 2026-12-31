#!/usr/bin/env bash
# Build, check and sign a pfikle release on the maintainer's own computer.
#
# The release key never goes to GitHub. GitHub Actions builds the same tag
# unsigned and publishes the unsigned APK's SHA-256 in the draft release; this
# script rebuilds the tag locally, compares against that checksum (pass it with
# --expect), signs with the release key and writes everything to upload into
# dist/<tag>/. See docs/RELEASING.md.
#
# Usage:
#   scripts/sign-release.sh <tag> <keystore> [--expect <unsigned-apk-sha256>]
#
# apksigner asks for the keystore password itself; never put it on the
# command line or in an environment variable.

set -euo pipefail

usage() {
    echo "Usage: $0 <tag> <keystore> [--expect <unsigned-apk-sha256>]" >&2
    exit 2
}

[ $# -ge 2 ] || usage
TAG="$1"
KEYSTORE="$2"
shift 2
EXPECT=""
if [ $# -gt 0 ]; then
    [ "$1" = "--expect" ] && [ $# -eq 2 ] || usage
    EXPECT="$2"
fi

KEY_ALIAS="pfikle"
CERT_FILE="docs/release-signing-certificate.txt"

fail() {
    echo "FAIL: $*" >&2
    exit 1
}

cd "$(git rev-parse --show-toplevel)"

case "$TAG" in
    pfikle-v*) ;;
    *) fail "tag must start with pfikle-v, got $TAG" ;;
esac
[ -f "$KEYSTORE" ] || fail "keystore not found: $KEYSTORE"
git rev-parse -q --verify "refs/tags/$TAG" >/dev/null || fail "no such tag: $TAG"
[ -z "$(git status --porcelain --untracked-files=no)" ] || fail "working tree has changes; commit or stash them"
[ "$(git rev-parse HEAD)" = "$(git rev-parse "$TAG^{commit}")" ] || fail "HEAD is not $TAG; run: git switch --detach $TAG"

# A file git stores with LF but that sits on disk with CRLF looks unchanged to
# git status, yet gets packed into the APK with CRLF, so the build cannot match
# the GitHub Actions build. This happens if the repo was cloned before
# .gitattributes existed, under core.autocrlf=true.
CRLF_FILES="$(git ls-files --eol | grep -E '^i/lf +w/crlf' | sed 's/^[^\t]*\t//' || true)"
if [ -n "$CRLF_FILES" ]; then
    echo "$CRLF_FILES" | head -5 >&2
    fail "$(echo "$CRLF_FILES" | wc -l) files have Windows (CRLF) line endings on disk; to fix, run: git rm -q --cached -r . && git reset -q --hard"
fi

# Android build tools (apksigner, zipalign).
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-${LOCALAPPDATA:-}/Android/Sdk}}"
BUILD_TOOLS="$(ls -d "$SDK"/build-tools/*/ 2>/dev/null | sort -V | tail -1)"
[ -n "$BUILD_TOOLS" ] || fail "Android build-tools not found; set ANDROID_HOME"
tool() {
    if [ -f "$BUILD_TOOLS/$1.bat" ]; then echo "$BUILD_TOOLS/$1.bat"; else echo "$BUILD_TOOLS/$1"; fi
}
APKSIGNER="$(tool apksigner)"
ZIPALIGN="$BUILD_TOOLS/zipalign"
[ -f "$ZIPALIGN.exe" ] && ZIPALIGN="$ZIPALIGN.exe"

python_cmd() {
    if command -v python3 >/dev/null 2>&1 && python3 -c "" >/dev/null 2>&1; then echo python3; else echo python; fi
}
sha256_of() {
    sha256sum "$1" | cut -d' ' -f1
}

OUT="dist/$TAG"
rm -rf "$OUT"

echo "== Building $TAG from a clean tree"
./gradlew --quiet clean assembleRelease
UNSIGNED="app/build/outputs/apk/release/app-release-unsigned.apk"
[ -f "$UNSIGNED" ] || fail "unsigned APK not found at $UNSIGNED"

echo "== Privacy checks"
bash scripts/verify-no-recorder.sh "$UNSIGNED"
./gradlew --quiet :app:dependencies --configuration releaseRuntimeClasspath > app/build/release-dependencies.txt
"$(python_cmd)" scripts/verify-privacy.py "$UNSIGNED" --deps app/build/release-dependencies.txt

UNSIGNED_SHA="$(sha256_of "$UNSIGNED")"
echo "== Unsigned APK SHA-256: $UNSIGNED_SHA"
if [ -n "$EXPECT" ]; then
    [ "$UNSIGNED_SHA" = "$EXPECT" ] || fail "unsigned APK differs from the GitHub Actions build ($EXPECT); do not sign it"
    echo "   matches the GitHub Actions build"
else
    echo "   (no --expect given: not compared with the GitHub Actions build)"
fi

"$ZIPALIGN" -c -P 16 4 "$UNSIGNED" >/dev/null || fail "unsigned APK is not zip-aligned"

mkdir -p "$OUT"
SIGNED="$OUT/$TAG.apk"

echo "== Signing with key '$KEY_ALIAS' (apksigner will ask for the password)"
"$APKSIGNER" sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" --v4-signing-enabled false \
    --out "$SIGNED" "$UNSIGNED"

echo "== Verifying the signature"
CERTS="$("$APKSIGNER" verify --verbose --print-certs "$SIGNED")"
echo "$CERTS" | grep -E "Verified using|certificate DN|certificate SHA-256"
echo "$CERTS" | grep -q "Signer #1 certificate DN: CN=pfikle" || fail "signed with an unexpected certificate"
SIGNER_SHA="$(echo "$CERTS" | sed -n 's/^Signer #1 certificate SHA-256 digest: //p')"
EXPECTED_CERT="$(sed -n 's/^SHA-256: *//p' "$CERT_FILE" 2>/dev/null | tr -d ': ' | tr 'A-F' 'a-f')"
if [[ "$EXPECTED_CERT" =~ ^[0-9a-f]{64}$ ]]; then
    [ "$SIGNER_SHA" = "$EXPECTED_CERT" ] || fail "certificate $SIGNER_SHA is not the pfikle release certificate in $CERT_FILE"
    echo "   matches $CERT_FILE"
else
    echo "   NOTE: no fingerprint recorded in $CERT_FILE yet. This key's certificate is: $SIGNER_SHA"
fi

echo "== Source archive"
VERSION="${TAG#pfikle-v}"
git archive --format=tar.gz --prefix="pfikle-$VERSION/" -o "$OUT/$TAG-source.tar.gz" "$TAG"

(cd "$OUT" && sha256sum "$TAG.apk" "$TAG-source.tar.gz" > SHA256SUMS.txt)
echo "unsigned APK built by this script: $UNSIGNED_SHA" > "$OUT/unsigned-apk-sha256.txt"

echo
echo "OK: release files are in $OUT:"
ls -1 "$OUT"
echo
echo "Next, upload them to the draft release (still not public):"
echo "  gh release upload $TAG $OUT/$TAG.apk $OUT/$TAG-source.tar.gz $OUT/SHA256SUMS.txt -R pfikle/pfikle"
