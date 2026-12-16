#!/bin/bash
set -eu
export PATH="$ANDROID_HOME/build-tools/34.0.0:$PATH"
jar="$ANDROID_HOME/platforms/android-34/android.jar"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
mkdir "$tmp/classes"
javac --release 8 -classpath "$jar" -d "$tmp/classes" Main.java
d8 --min-api 24 --lib "$jar" --output "$tmp" "$tmp"/classes/pk/tj/notebooks/*.class
aapt2 compile --dir res -o "$tmp/res.zip"
aapt2 link -I "$jar" --manifest AndroidManifest.xml -A assets -o "$tmp/base.apk" "$tmp/res.zip"
zip -jq "$tmp/base.apk" "$tmp/classes.dex"
zipalign -f 4 "$tmp/base.apk" "$tmp/aligned.apk"
keytool -genkeypair -keystore "$tmp/test.p12" -storepass android -alias test -keyalg RSA -validity 3650 -dname "CN=Catalog Test"
apksigner sign --ks "$tmp/test.p12" --ks-pass pass:android --out TJ-Catalog.apk "$tmp/aligned.apk"
apksigner verify TJ-Catalog.apk
