#Requires -Version 7.3
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
Set-Location $PSScriptRoot
if(!$env:ANDROID_HOME){$env:ANDROID_HOME=$env:ANDROID_SDK_ROOT}
if(!$env:ANDROID_HOME){throw "Set ANDROID_HOME to the Android SDK folder."}
$jar="$env:ANDROID_HOME\platforms\android-35\android.jar"
if($env:JAVA_HOME){$env:Path="$env:JAVA_HOME\bin;$env:Path"}
$env:Path="$env:ANDROID_HOME\build-tools\35.0.0;$env:Path"
if(!(Test-Path $jar)){throw "Install Android SDK Platform 35."}
New-Item -ItemType Directory -Force out, out/app,out/helper,out/dex,out/tool | Out-Null
aapt package -f -M AndroidManifest.xml -S res -I $jar -F out/base.apk
javac -encoding UTF-8 --release 8 -cp $jar -d out/app src/*.java
javac --release 8 -d out/helper src/Gestures.java helper/Bridge.java
jar cf out/helper.jar -C out/helper .
jar cf out/app.jar -C out/app .
d8 --lib $jar --min-api 29 --output out/tool out/helper.jar
d8 --lib $jar --min-api 29 --output out/dex out/app.jar
Push-Location out/dex
try {aapt add ../base.apk classes.dex} finally {Pop-Location}
zipalign -f 4 out/base.apk out/aligned.apk
if(!(Test-Path sidepress.jks)){keytool -genkeypair -keystore sidepress.jks -storepass android -keypass android -alias local -keyalg RSA -validity 3650 -dname "CN=Sidepress Local Debug"}
apksigner sign --ks sidepress.jks --ks-pass pass:android --out Sidepress.apk out/aligned.apk
apksigner verify Sidepress.apk
