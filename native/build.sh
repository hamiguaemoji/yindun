#!/bin/bash
set -e
SDK=/root/android/sdk
BT=$SDK/build-tools/34.0.0
AJ=$SDK/platforms/android-34/android.jar
cd /root/yindun-native
rm -rf gen classes dex res.zip unsigned.apk aligned.apk stage.apk 隐盾.apk
mkdir -p gen classes dex
echo "[1/7] 编译资源"
$BT/aapt2 compile --dir res -o res.zip
echo "[2/7] 链接资源 + R.java"
$BT/aapt2 link -o unsigned.apk -I $AJ --manifest AndroidManifest.xml -R res.zip \
  --java gen --min-sdk-version 24 --target-sdk-version 34 --auto-add-overlay
echo "[3/7] javac"
rm -rf classes && mkdir -p classes
javac --release 11 -encoding UTF-8 -classpath $AJ -d classes $(find java gen -name "*.java")
echo "[4/7] d8"
$BT/d8 --release --min-api 24 --lib $AJ --output dex $(find classes -name "*.class" | tr '\n' ' ')
echo "[5/7] 打包"
python3 - <<'PY2'
import zipfile, shutil
shutil.copy('unsigned.apk','stage.apk')
with zipfile.ZipFile('stage.apk','a',zipfile.ZIP_DEFLATED) as z:
    z.write('dex/classes.dex','classes.dex')
PY2
echo "[6/7] zipalign"
$BT/zipalign -f 4 stage.apk aligned.apk
echo "[7/7] 签名"
if [ ! -f yindun.jks ]; then
  keytool -genkeypair -keystore yindun.jks -alias yindun -keyalg RSA -keysize 2048 -validity 10950 \
    -storepass yindun2026 -keypass yindun2026 \
    -dname "CN=Hamigua EMOJI, OU=Yindun, O=Hamigua, L=Xupu, ST=Hunan, C=CN" > /dev/null 2>&1
  echo "  已生成 yindun.jks"
fi
$BT/apksigner sign --ks yindun.jks --ks-pass pass:yindun2026 --key-pass pass:yindun2026 --out yindun.apk aligned.apk
$BT/apksigner verify --print-certs yindun.apk | head -4
ls -lh yindun.apk
