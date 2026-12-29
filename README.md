# ASCII Midnight · New Year’s live wallpaper for Android

A ball of moving text drops over a skyline of pipes, slashes and punctuation. It lands as the small clock in the upper right ticks over to the next minute. At local midnight, the ball turns gold and twelve waves of fireworks light the sky.

Every frame is a [grid of printable ASCII](app/src/main/java/com/dave/asciimidnight/AsciiFrame.java). The rotating ball uses the weight of individual characters to show light and shadow. Follow the `@` and `#` highlights, then watch them fade through `+`, `:` and `.` as they turn away from the light. The same text can be printed in a terminal.

**[Download the signed APK](https://github.com/dcatlin7921/ascii-midnight/releases/download/v1.2.0/ASCII-Midnight-1.2.0.apk)** · [Release notes and checksum](https://github.com/dcatlin7921/ascii-midnight/releases/tag/v1.2.0) · [Build from source](#build)

<img src="app/src/main/res/drawable-nodpi/midnight_preview.webp" alt="An ASCII sphere, two fireworks and a large 2027 made from number signs" width="248"> <img src="preview/drop.webp" alt="The last ten seconds of the ball drop and the fireworks at midnight" width="309">

## Set the wallpaper

1. Install the APK on an Android 10 or newer device with live wallpaper support and OpenGL ES 3.0.
2. Open **ASCII Midnight**. Tap **Set wallpaper** in the Android preview and choose a screen.
3. Tap the sky for a firework. Double-tap an empty area to send gold and cyan comets around the ball. They burst on opposite sides without changing the countdown. If your launcher reserves a gesture, try it in the Android wallpaper preview.

ASCII Midnight runs offline, requests no app permissions and installs alongside [ASCII Spruce](https://github.com/dcatlin7921/ascii-spruce).

## When the ball drops

The clock shows local time with seconds and follows the phone’s 12- or 24-hour setting. The ball starts down at 50 seconds and lands at zero every minute. The clock, countdown and animation all use the same instant, so changing time zones or waking the phone keeps them together.

Every night at midnight the ball glows gold, paired fireworks mark twelve beats and golden confetti falls. On December 31, the sign counts down the entire last minute from 60. The final ten seconds carry the ball down to the new year.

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

The [clock tests](tests/ShowClockTest.java) run with JDK 17. They cover minute boundaries, both clock formats, local midnight, New Year’s Eve, time zone changes, daylight saving transitions and leap day.

```sh
javac -d app/build/clock app/src/main/java/com/dave/asciimidnight/ShowClock.java tests/ShowClockTest.java
java -cp app/build/clock com.dave.asciimidnight.ShowClockTest
```

### Print the scene without Android

From the project root, these commands use only JDK 17. The first run checks the text grid, clock placement and tap handling. The last command prints the same grid the wallpaper shows 812 milliseconds after midnight. Use a negative number such as `-5000` to see the countdown.

```sh
javac -d app/build/ascii -sourcepath app/src/main/java tests/AsciiFrameTest.java
java -cp app/build/ascii com.dave.asciimidnight.AsciiFrameTest
java -cp app/build/ascii com.dave.asciimidnight.AsciiFrameTest 812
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
