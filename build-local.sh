#!/usr/bin/env bash
set -euo pipefail
project_dir="$(cd "$(dirname "$0")" && pwd)"
sdk_dir="${ANDROID_SDK_ROOT:?Set ANDROID_SDK_ROOT to your Android SDK}"
java_dir="${JAVA_HOME:?Set JAVA_HOME to a JDK 17 installation}"
tools_dir="${CLOCK_BUILD_TOOLS:-$sdk_dir/build-tools/36.0.0}"
build_dir="${CLOCK_BUILD_DIR:-$(mktemp -d)}"
apk_output="${CLOCK_APK_OUTPUT:-$project_dir/../relaxing-clock-tv.apk}"
keystore_path="${CLOCK_KEYSTORE:-$build_dir/clock-development.jks}"
mkdir -p "$build_dir/generated" "$build_dir/classes" "$build_dir/dex"
python3 - "$project_dir" "$build_dir" <<'PY'
import pathlib,sys,xml.etree.ElementTree as E
project,build=map(pathlib.Path,sys.argv[1:])
E.register_namespace('android','http://schemas.android.com/apk/res/android')
tree=E.parse(project/'app/src/main/AndroidManifest.xml')
tree.getroot().set('package','app.relaxingclock.tv')
tree.write(build/'AndroidManifest.xml',encoding='utf-8',xml_declaration=True)
PY
"$tools_dir/aapt2" compile --dir "$project_dir/app/src/main/res" -o "$build_dir/resources.zip"
"$tools_dir/aapt2" link -I "$sdk_dir/platforms/android-35/android.jar" \
  --manifest "$build_dir/AndroidManifest.xml" --java "$build_dir/generated" \
  --min-sdk-version 26 --target-sdk-version 35 --version-code 2 --version-name 1.0.0 \
  -A "$project_dir/app/src/main/assets" -o "$build_dir/unsigned.apk" "$build_dir/resources.zip"
python3 - "$java_dir" "$sdk_dir" "$project_dir" "$build_dir" "$tools_dir" <<'PY'
import pathlib,subprocess,sys
java,sdk,project,build,tools=map(pathlib.Path,sys.argv[1:])
sources=list((project/'app/src/main/java').rglob('*.java'))+list((build/'generated').rglob('*.java'))
subprocess.run([str(java/'bin/javac'),'--release','8','-classpath',str(sdk/'platforms/android-35/android.jar'),'-d',str(build/'classes')]+list(map(str,sources)),check=True)
classes=list((build/'classes').rglob('*.class'))
subprocess.run([str(tools/'d8'),'--lib',str(sdk/'platforms/android-35/android.jar'),'--min-api','26','--output',str(build/'dex')]+list(map(str,classes)),check=True)
PY
zip -q -j "$build_dir/unsigned.apk" "$build_dir/dex/classes.dex"
"$tools_dir/zipalign" -f 4 "$build_dir/unsigned.apk" "$build_dir/aligned.apk"
if [[ ! -f "$keystore_path" ]]; then
  "$java_dir/bin/keytool" -genkeypair -keystore "$keystore_path" -alias clock-dev \
    -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Relaxing Clock TV Personal Build" \
    -storepass android -keypass android -noprompt
fi
"$tools_dir/apksigner" sign --ks "$keystore_path" --ks-key-alias clock-dev \
  --ks-pass pass:android --key-pass pass:android --out "$apk_output" "$build_dir/aligned.apk"
"$tools_dir/apksigner" verify --verbose "$apk_output"
echo "APK: $apk_output"
echo "Preserve your local development signing key for updates: $keystore_path"
