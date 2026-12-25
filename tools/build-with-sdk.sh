#!/usr/bin/env bash
# Optional dependency-light Linux build. The normal supported workflow is Gradle/Android Studio.
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK directory}"
: "${KOTLIN_HOME:?Set KOTLIN_HOME to the standalone Kotlin 2.1.10 compiler directory}"
SDK="$ANDROID_HOME/platforms/android-35/android.jar"
BT="$ANDROID_HOME/build-tools/35.0.0"
KOTLIN="$KOTLIN_HOME/bin/kotlinc"
STDLIB="$KOTLIN_HOME/lib/kotlin-stdlib.jar"
OUT="$PWD/build/standalone"
mkdir -p "$OUT"/{generated,classes,dex}
# Inject package identity and version/SDK using AAPT2 in lieu of AGP.
sed 's#<manifest xmlns:android=#<manifest package="com.shivamdu.portfolio" xmlns:android=#' \
    app/src/main/AndroidManifest.xml > "$OUT/AndroidManifest.xml"
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/resources.zip"
"$BT/aapt2" link -I "$SDK" --manifest "$OUT/AndroidManifest.xml" \
    --java "$OUT/generated" --min-sdk-version 29 --target-sdk-version 35 \
    --version-code 2 --version-name 1.0.1 --debug-mode \
    -o "$OUT/unsigned-res.apk" "$OUT/resources.zip"
if command -v javac >/dev/null; then
    javac --release 17 -d "$OUT/classes" "$OUT/generated/com/shivamdu/portfolio/R.java"
else
    : "${JAVA_COMPILER_JAR:?Install a JDK or set JAVA_COMPILER_JAR to an Eclipse ECJ compiler JAR}"
    java -jar "$JAVA_COMPILER_JAR" -17 -proc:none -d "$OUT/classes" "$OUT/generated/com/shivamdu/portfolio/R.java"
fi
"$KOTLIN" -jvm-target 17 -no-reflect -no-stdlib \
    -classpath "$SDK:$STDLIB:$OUT/classes" \
    app/src/main/java/com/shivamdu/portfolio/*.kt -d "$OUT/classes"
rm -f "$OUT/program.jar"
(cd "$OUT/classes" && zip -q -r "$OUT/program.jar" .)
if [ -n "${R8_JAR:-}" ]; then
    java -cp "$R8_JAR" com.android.tools.r8.D8 --debug --min-api 29 --lib "$SDK" --output "$OUT/dex" "$OUT/program.jar" "$STDLIB"
else
    "$BT/d8" --debug --min-api 29 --lib "$SDK" --output "$OUT/dex" "$OUT/program.jar" "$STDLIB"
fi
cp "$OUT/unsigned-res.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q -0 "$OUT/unsigned.apk" classes*.dex)
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
KEYSTORE="${DEBUG_KEYSTORE:-$HOME/.android/debug.keystore}"
mkdir -p "$(dirname "$KEYSTORE")"
if [ ! -e "$KEYSTORE" ]; then
    keytool -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
        -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US" >/dev/null
fi
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-key-alias androiddebugkey \
    --ks-pass pass:android --key-pass pass:android --out "$OUT/app-debug.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose "$OUT/app-debug.apk"
echo "Debug APK: $OUT/app-debug.apk"
