#!/usr/bin/env bash
# A1-463 — build synthetic own-process test APK using only Android SDK.
# No Gradle/Maven, no Yandex code/assets or owner signing keys.
set -euo pipefail
src="android/a1-controlled-restart-lab/app/src/main"
sdk="${ANDROID_SDK_ROOT:?ANDROID_SDK_ROOT_REQUIRED}"
platform="$sdk/platforms/android-35/android.jar"
tools="$sdk/build-tools/35.0.0"
work="${RUNNER_TEMP:?RUNNER_TEMP_REQUIRED}/a1-463-sdk-only"
mkdir -p "$work/classes" "$work/dex"
test -s "$platform"
for binary in aapt2 d8 zipalign apksigner; do test -x "$tools/$binary"; done
javac --release 17 -encoding UTF-8 -cp "$platform" -d "$work/classes" \
  "$src/java/pro/celikom/restartlab/MainActivity.java" \
  "$src/java/pro/celikom/restartlab/TrampolineActivity.java"
"$tools/d8" --min-api 29 --lib "$platform" --output "$work/dex" \
  "$work/classes/pro/celikom/restartlab/"*.class
test -s "$work/dex/classes.dex"
"$tools/aapt2" link --manifest "$src/AndroidManifest.xml" -I "$platform" \
  --min-sdk-version 29 --target-sdk-version 33 \
  -o "$work/resources.apk"
python3 - "$work/resources.apk" "$work/dex/classes.dex" "$work/with-dex.apk" <<'PY'
import sys
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_STORED
res,dex,out=map(Path,sys.argv[1:])
with ZipFile(res) as src, ZipFile(out,"w") as dst:
    for info in src.infolist():
        dst.writestr(info, src.read(info.filename))
    info=ZipInfo("classes.dex")
    info.compress_type=ZIP_STORED
    dst.writestr(info,dex.read_bytes())
with ZipFile(out) as packaged:
    assert packaged.testzip() is None
    assert packaged.read("classes.dex")[:4]==b"dex\n"
PY
"$tools/zipalign" -f -p 4 "$work/with-dex.apk" "$work/aligned.apk"
keytool -genkeypair -noprompt -storetype PKCS12 \
  -keystore "$work/synthetic.jks" -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 1 \
  -dname "CN=A1 Synthetic Test Only,O=CELIKOM Lab,C=XX" >/dev/null 2>&1
"$tools/apksigner" sign --ks "$work/synthetic.jks" \
  --ks-key-alias androiddebugkey --ks-pass pass:android \
  --key-pass pass:android --out "$work/signed.apk" "$work/aligned.apk"
"$tools/apksigner" verify --verbose "$work/signed.apk" >/dev/null
mkdir -p android/a1-controlled-restart-lab/app/build/outputs/apk/debug
cp "$work/signed.apk" android/a1-controlled-restart-lab/app/build/outputs/apk/debug/app-debug.apk
echo "A1_463_SYNTHETIC_SDK_ONLY_APK_BUILT_NO_GRADLE_NO_OWNER_SIGNING"
