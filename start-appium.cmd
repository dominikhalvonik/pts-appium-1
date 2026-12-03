@echo off
setlocal
cd /d "%~dp0"
where appium.cmd >nul 2>nul
if errorlevel 1 (
    echo ERROR: Appium is not on PATH. Read docs\01_INSTALACIA_WINDOWS.md.
    exit /b 1
)
echo Keep this terminal open. Appium URL: http://127.0.0.1:4723/
call appium.cmd --address 127.0.0.1 --port 4723 --log-level info
exit /b %ERRORLEVEL%
