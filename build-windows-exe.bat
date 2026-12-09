@echo off
setlocal
echo Building Guts: Eclipse Android APK and Windows PC Package...
call gradlew.bat :app:assembleDebug :desktop:packageFatJar :desktop:packageDesktopApp
if %ERRORLEVEL% neq 0 (
    echo Build failed. Make sure JDK 17+ with jpackage (Windows) is active.
    exit /b %ERRORLEVEL%
)
echo.
echo Build complete!
echo Android APK: app\build\outputs\apk\debug\app-debug.apk
echo PC Fat JAR : desktop\build\libs\GutsEclipse-PC.jar
echo Windows EXE: desktop\build\package\
endlocal
