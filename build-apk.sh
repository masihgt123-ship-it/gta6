#!/usr/bin/env bash
# Build and sign an installable test APK. Do not publish the test signing key.
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME to an SDK with Android Platform 35 and Build Tools 35.0.0}"
tools="$ANDROID_HOME/build-tools/35.0.0"
platform="$ANDROID_HOME/platforms/android-35/android.jar"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/assets" "$work/classes" "$work/dex" dist
cp index.html "$work/assets/index.html"
cp -r media "$work/assets/media"
"$tools/aapt2" compile --dir android/res -o "$work/resources.zip"
"$tools/aapt2" link -I "$platform" --manifest android/AndroidManifest.xml \
  -A "$work/assets" -o "$work/resources.apk" "$work/resources.zip"
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$platform" \
  -d "$work/classes" android/MainActivity.java
"$tools/d8" --release --min-api 26 --lib "$platform" --output "$work/dex" \
  "$work/classes/org/leonidafan/guidefa/"*.class
python3 android/pack.py "$work/resources.apk" "$work/dex/classes.dex" "$work/unsigned.apk"

key="${GUIDE_TEST_KEYSTORE:-$HOME/.android/leonida-guide-test.p12}"
if [[ ! -f "$key" ]]; then
  mkdir -p "$(dirname "$key")"
  (umask 077; keytool -genkeypair -noprompt -storetype PKCS12 -keystore "$key" \
    -storepass android -keypass android -alias guide-test -keyalg RSA -keysize 2048 \
    -dname 'CN=Leonida Fan Guide Test' -validity 10000)
fi
"$tools/apksigner" sign --ks "$key" --ks-pass pass:android --ks-key-alias guide-test --key-pass pass:android \
  --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true --v4-signing-enabled false \
  --out "$work/signed.apk" "$work/unsigned.apk"
"$tools/apksigner" verify --verbose "$work/signed.apk"
cp "$work/signed.apk" dist/GTA6-Guide-Test.apk
