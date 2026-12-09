# Building for Android & PC Desktop

This project shares the core game engine, pixel-art sprites (`PixelSpriteBank`), and PCM sound synthesizer across both targets via the `:shared` module:

- **Android APK**:
  ```bash
  ./gradlew :app:assembleDebug
  ```
  Output: `app/build/outputs/apk/debug/app-debug.apk`

- **Run on PC Desktop directly**:
  ```bash
  ./gradlew :desktop:run
  ```

- **Build Standalone PC Runnable JAR**:
  ```bash
  ./gradlew :desktop:packageFatJar
  ```
  Output: `desktop/build/libs/GutsEclipse-PC.jar` (`java -jar desktop/build/libs/GutsEclipse-PC.jar`)

- **Build Native Windows `.exe` (on Windows with JDK 17+)**:
  ```bat
  gradlew.bat :desktop:packageDesktopApp
  ```
  (or run `build-windows-exe.bat`)
  Output: `desktop/build/package/`
