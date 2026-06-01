@echo off
setlocal
cd /d "%~dp0"
echo =====================================================
echo Ollama Chat Mobile Client - APK build helper
echo =====================================================
echo.
echo This project is intended to be opened/built with Android Studio.
echo If Gradle + Android SDK are already installed and configured,
echo this script will try to build the debug APK.
echo.
if exist gradlew.bat (
  call gradlew.bat assembleDebug
) else (
  where gradle >nul 2>nul
  if errorlevel 1 (
    echo Gradle not found.
    echo Open this folder in Android Studio and build APK from the Build menu.
    pause
    exit /b 1
  )
  call gradle assembleDebug
)
if exist app\build\outputs\apk\debug\app-debug.apk (
  echo.
  echo Build OK:
  echo app\build\outputs\apk\debug\app-debug.apk
) else (
  echo.
  echo Build finished but APK not found. Check Android Studio/Gradle output.
)
pause
