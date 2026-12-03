# APK pre mobilný test

& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices -l
npm install -g appium
appium --version
appium driver install uiautomator2
appium driver list --installed

Co mate v Tools - SDK Manager
$env:ANDROID_HOME = "C:\Users\Dominik\AppData\Local\Android\Sdk"
Test-Path "$env:ANDROID_HOME\platform-tools\adb.exe"

Spustenie Appium serveru
appium --address 127.0.0.1 --port 4723 --log-level info

Overenie BE: http://127.0.0.1:8080/api/index.php?route=/health