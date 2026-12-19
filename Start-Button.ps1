#Requires -Version 7.3
param([switch]$Stop)
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
$sdk=if($env:ANDROID_HOME){$env:ANDROID_HOME}else{$env:ANDROID_SDK_ROOT}
$adb=if($sdk -and (Test-Path "$sdk\platform-tools\adb.exe")){"$sdk\platform-tools\adb.exe"}else{'adb'}
if(!$Stop -and !(Test-Path "$PSScriptRoot\out\tool\classes.dex")){throw 'Run build.ps1 first.'}
if((& $adb -d shell getprop ro.product.model) -notmatch '1907'){throw "Connect Vivo 1907"}
& $adb -d shell 'for p in $(pidof sidepress_helper); do for c in $(pidof getevent); do if [ "$(ps -p $c -o PPID | tail -1 | tr -d " ")" = "$p" ]; then kill "$c"; fi; done; kill "$p" 2>/dev/null; done; true'
if($Stop){return}
$info=(& $adb -d shell getevent -pl) -join "`n"
if($info -notmatch 'add device \d+: (/dev/input/event\d+)\s+name:\s+"mtk-kpd"'){throw "Keypad missing"}
$device=$Matches[1]
& $adb -d push "$PSScriptRoot\out\tool\classes.dex" /data/local/tmp/sidepress.dex
& $adb -d shell "CLASSPATH=/data/local/tmp/sidepress.dex nohup app_process /system/bin --nice-name=sidepress_helper local.sidepress.Bridge $device </dev/null >/data/local/tmp/sidepress.log 2>&1 &"
Start-Sleep -Seconds 2
& $adb -d shell 'cat /data/local/tmp/sidepress.log; pidof sidepress_helper'
