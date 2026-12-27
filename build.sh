#!/bin/bash
set -e
ROOT=$(cd "$(dirname "$0")" && pwd)
export JAVA_HOME=${JAVA_HOME:-$ROOT/tools/jdk-17.0.21.1+2}
export PATH=$JAVA_HOME/bin:$PATH
BT=$ROOT/sdk/build-tools/android-14
AJ=$ROOT/sdk/platforms/android-7.1.1/android.jar
chmod +x $BT/*
rm -rf $ROOT/build && mkdir -p $ROOT/build/classes $ROOT/build/dex
$BT/aapt2 compile --dir $ROOT/app/res -o $ROOT/build/res.zip
$BT/aapt2 link -o $ROOT/build/unsigned.apk -I $AJ --manifest $ROOT/app/AndroidManifest.xml $ROOT/build/res.zip --min-sdk-version 21 --target-sdk-version 25
javac -encoding UTF-8 --release 8 -classpath $AJ -d $ROOT/build/classes $(find $ROOT/app/src -name '*.java')
$BT/d8 --lib $AJ --min-api 21 --output $ROOT/build/dex $(find $ROOT/build/classes -name '*.class')
cd $ROOT/build/dex && zip -q ../unsigned.apk classes.dex
$BT/zipalign -f 4 $ROOT/build/unsigned.apk $ROOT/build/aligned.apk
if [ ! -f $ROOT/debug.keystore ]; then keytool -genkeypair -keystore $ROOT/debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=WS Echo Overlay"; fi
mkdir -p $ROOT/out
$BT/apksigner sign --ks $ROOT/debug.keystore --ks-pass pass:android --key-pass pass:android --out $ROOT/out/EchoOverlay-1.7.apk $ROOT/build/aligned.apk
$BT/apksigner verify --verbose $ROOT/out/EchoOverlay-1.7.apk
$BT/aapt2 dump badging $ROOT/out/EchoOverlay-1.7.apk | head -8
ls -lh $ROOT/out/EchoOverlay-1.7.apk; sha256sum $ROOT/out/EchoOverlay-1.7.apk
