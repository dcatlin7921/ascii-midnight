# ASCII Midnight · New Year’s live wallpaper for Android

A spinning ball of 500 crystal panels descends over a city of lights. Look closely for the ASCII characters on each face. At zero, the marquee lights up with the new year and fireworks fill the sky.

**[Download the signed APK](https://github.com/dcatlin7921/ascii-midnight/releases/download/v1.0.0/ASCII-Midnight-1.0.0.apk)** · [Release notes and checksum](https://github.com/dcatlin7921/ascii-midnight/releases/tag/v1.0.0) · [Build from source](#build)

<img src="app/src/main/res/drawable-nodpi/midnight_preview.webp" alt="A jewel-toned crystal ball over a gold 2027 sign, with turquoise and gold fireworks" width="248"> <img src="preview/drop.webp" alt="The last ten seconds of the ball drop and the fireworks at midnight" width="309">

## Set the wallpaper

1. Install the APK on an Android 10 or newer device with live wallpaper support and OpenGL ES 3.0.
2. Open **ASCII Midnight**. Tap **Set wallpaper** in the Android preview and choose a screen.
3. Tap the sky to launch extra fireworks. If your launcher handles taps itself, try this in the preview.

ASCII Midnight runs offline, requests no app permissions and installs alongside [ASCII Spruce](https://github.com/dcatlin7921/ascii-spruce).

## When the ball drops

The show normally repeats every 32 seconds, including a ten-second countdown. On December 31, the ball waits at the top before the real countdown starts at 11:59 pm local time. It descends in the last ten seconds and lands at midnight.

The animation pauses when hidden. Opening it again picks up at the current time on the phone. The wallpaper never wakes the screen or sets an alarm. To watch the real drop, keep the wallpaper visible. The sign celebrates the incoming year from July through December and the new year from January through June.

## Build

Use JDK 17, Android SDK Platform 36 and Build Tools 36.0.0. Set `ANDROID_HOME` to your SDK directory. On Windows PowerShell, use `.\gradlew.bat` in place of `./gradlew`.

```sh
git clone https://github.com/dcatlin7921/ascii-midnight.git
cd ascii-midnight
./gradlew :app:assembleDebug
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. It uses a different key from the signed GitHub release. Use a separate device or emulator to test if the release is already installed.

```sh
./gradlew :app:assembleRelease :app:lintRelease
```

The unsigned APK is at `app/build/outputs/apk/release/app-release-unsigned.apk`. [Sign your own builds](https://developer.android.com/studio/publish/app-signing) with a key you keep outside the project. Retain that key for updates.

### Check the local midnight calculation

The [clock tests](tests/ShowClockTest.java) run with JDK 17. They cover the ordinary replay, the switch to the final minute, time zone changes, daylight saving transitions and leap day.

```sh
javac -d app/build/clock app/src/main/java/com/dave/asciimidnight/ShowClock.java tests/ShowClockTest.java
java -cp app/build/clock com.dave.asciimidnight.ShowClockTest
```

<details>
<summary>Copyable AI prompts</summary>

**Build a test APK**

> Help me build ASCII Midnight from https://github.com/dcatlin7921/ascii-midnight. Check for JDK 17, Android SDK Platform 36 and Build Tools 36.0.0. Use the included Gradle wrapper to run :app:assembleDebug. Run the clock tests in the README, verify the APK signature with apksigner and tell me where to find the APK. Keep the source and credits unchanged.

**Troubleshoot a build**

> Help me find the first actionable error in the ASCII Midnight build log. Ask for a small excerpt with personal paths and secrets removed. Check the Java version, SDK location and Gradle wrapper, then suggest a minimal fix and explain how to verify it.

</details>

## Credits and license

[dcatlin7921](https://github.com/dcatlin7921) created the New Year’s scene and adapted the Android wallpaper framework from [ASCII Spruce](https://github.com/dcatlin7921/ascii-spruce). [Jesse C. Hale (JesseCHale)](https://github.com/JesseCHale) designed and programmed the original [3D ASCII Christmas Tree](https://github.com/JesseCHale/HaleHound-ASCII-Tree) that inspired these wallpapers.

The app includes the [MIT license](LICENSE) and [credits](app/src/main/assets/CREDITS.txt). This is an independent Android project. The [original project's branding](https://github.com/JesseCHale/HaleHound-ASCII-Tree/blob/dad018a92e1cee3635d4f218f1364330cf6a5a8c/TRADEMARK.md) belongs to Jesse C. Hale.
