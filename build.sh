#!/bin/bash
set -e
cd "$(dirname "$0")"
JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
FW=/usr/share/android-framework-res/framework-res.apk
VER=${VER:-0.1.0}
rm -rf build && mkdir -p build/gen build/classes build/stubs
# resources + manifest + assets (models stored uncompressed so first-run copy is fast)
aapt package -f -m -J build/gen -M AndroidManifest.xml -S res -A assets -I "$FW" -F build/res.apk \
  --min-sdk-version 30 --target-sdk-version 34 --version-code ${VC:-1} --version-name "$VER" -0 arsc -0 onnx
# compile-only stubs for newer framework classes (not packaged)
javac -nowarn -Xlint:-options -source 8 -target 8 -bootclasspath "$JAR" -d build/stubs $(find stubs -name '*.java')
javac -nowarn -Xlint:-options -source 8 -target 8 -encoding UTF-8 -bootclasspath "$JAR" -classpath build/stubs -d build/classes \
  $(find src build/gen -name '*.java')
dalvik-exchange --dex --min-sdk-version=26 --output=build/classes.dex build/classes
cp build/res.apk build/unsigned.apk
(cd build && zip -q unsigned.apk classes.dex)
(cd native && zip -q -r ../build/unsigned.apk lib)
zipalign -p -f 4 build/unsigned.apk build/aligned.apk
[ -f ../tools/release.jks ] || keytool -genkeypair -keystore ../tools/release.jks -storepass CHANGE_ME -keypass CHANGE_ME \
  -alias freefall -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Freefall, O=Freefall" >/dev/null 2>&1
apksigner sign --ks ../tools/release.jks --ks-pass pass:CHANGE_ME --key-pass pass:CHANGE_ME --ks-key-alias freefall \
  --out build/Freefall.apk build/aligned.apk
apksigner verify build/Freefall.apk && echo "signature OK"
ls -la build/Freefall.apk
