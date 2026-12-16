#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
export PATH="$ANDROID_HOME/build-tools/34.0.0:$PATH"
jar="$ANDROID_HOME/platforms/android-34/android.jar"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
mkdir "$tmp/classes"
javac --release 8 -classpath "$jar" -d "$tmp/classes" Main.java
d8 --min-api 24 --lib "$jar" --output "$tmp" "$tmp"/classes/pk/tj/notebooks/online/*.class
aapt2 compile --dir res -o "$tmp/res.zip"
aapt2 link -I "$jar" --manifest AndroidManifest.xml -o "$tmp/base.apk" "$tmp/res.zip"
zip -jq "$tmp/base.apk" "$tmp/classes.dex"
zipalign -f 4 "$tmp/base.apk" "$tmp/aligned.apk"
# Test builds only. Use a securely stored persistent signing key for releases.
keytool -genkeypair -keystore "$tmp/test.p12" -storepass android -alias test -keyalg RSA -validity 3650 -dname "CN=TJ Online Test"
apksigner sign --ks "$tmp/test.p12" --ks-pass pass:android --out TJ-NoteBooks-Online.apk "$tmp/aligned.apk"
apksigner verify --verbose TJ-NoteBooks-Online.apk
