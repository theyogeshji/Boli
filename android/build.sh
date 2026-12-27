#!/bin/sh
# Needs (Ubuntu): aapt apksigner zipalign dalvik-exchange android-sdk-platform-23
set -e
cd "$(dirname "$0")"
JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf out && mkdir -p out/classes
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath $JAR -d out/classes src/com/theyogeshji/boli/*.java
dalvik-exchange --dex --output=out/classes.dex out/classes
aapt package -f -0 arsc -M AndroidManifest.xml -S res -I $JAR -F out/unaligned.apk
(cd out && aapt add unaligned.apk classes.dex >/dev/null)
zipalign -f 4 out/unaligned.apk out/aligned.apk
[ -f boli.keystore ] || keytool -genkeypair -keystore boli.keystore -storepass boliboli -keypass boliboli -alias boli -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Boli
apksigner sign --ks boli.keystore --ks-pass pass:boliboli --out Boli.apk out/aligned.apk
apksigner verify --verbose Boli.apk
