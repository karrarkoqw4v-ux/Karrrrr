@echo off
setlocal
cd /d "%~dp0"
echo ========================================
echo karii Voi - Android APK Builder
echo ========================================
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle was not found on PATH.
  echo Open this folder in Android Studio, wait for Gradle Sync,
  echo then select Build ^> Build Bundle(s) / APK(s) ^> Build APK(s).
  pause
  exit /b 1
)
gradle --no-daemon assembleDebug
if errorlevel 1 (
  echo Build failed. Review the Gradle error above.
  pause
  exit /b 1
)
echo.
echo APK created at:
echo app\build\outputs\apk\debug\app-debug.apk
pause
