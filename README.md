# Lyriq

Lyriq is a Kotlin and Jetpack Compose music player for Android 7.0 and later. Its album carousel, glass surfaces and artwork-driven colours follow your selected theme.

## Build

Open the project in Android Studio with JDK 21 and Android SDK 36.1 installed. Sync Gradle, choose the app configuration and run on an emulator or device. On Windows you can also run the following from the project root with Java on the path and ANDROID_HOME configured.

```powershell
java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:testDebugUnitTest :app:assembleDebug
```

Android uses the default debug key when no project debug.keystore is present. To update an existing installation, sign with the same key as that installation. Release signing remains separate.

## Identity

The brand folder contains editable SVG artwork. Android uses adaptive foreground and background vectors, a monochrome layer for themed icons, legacy raster icons and a white media notification mark. The in-player wordmark adapts its text and dot to the active theme. The original creator credit and the Echo shortcut remain in place.

LyriqIntro plays over the initializing player on fresh launcher starts. Tap to dismiss it. Disabling Android animator duration skips the intro. Set LYRIQ_PREVIEW=1 before running LyriqBrandTest to export native Canvas frames under app/build/lyriq-preview.

The application ID, database, DataStore, download paths and credential aliases retain their original identifiers for update compatibility.
