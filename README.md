# Nothing Calendar

Today + Agenda is a native Android home-screen widget with a dot-matrix date and a dark palette derived from the home-screen wallpaper. It displays up to four readable events. Ongoing and upcoming events from today take priority, then the widget fills spare rows with upcoming events within 14 days.

## Install and add the widget

1. Build the debug APK with `./gradlew assembleDebug`, then install `app/build/outputs/apk/debug/app-debug.apk`.
2. Open Nothing Calendar and grant calendar access.
3. Long-press the home screen, open the widget picker, and add **Today + Agenda** under **Nothing Calendar**.

The requested size is four columns by two rows. Actual dimensions depend on the launcher. Tap the date to open the calendar or tap an event to open that occurrence. The app reads calendar data without editing it.

The widget refreshes on calendar and time changes and when Android reports new home-screen wallpaper colors. Android also schedules periodic widget updates. When wallpaper colors are unavailable, the widget uses its default dark palette.

## Build and test

Use JDK 25, Android SDK 37, and an Android 10 (API 29) or newer device or emulator.

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
./gradlew connectedDebugAndroidTest
```

Verify the widget picker, wallpaper changes, row fit at larger system text sizes, and event taps on the target launcher.

## Fonts

The bundled [Doto](https://github.com/oliverlalan/Doto) font is licensed under the SIL Open Font License 1.1. The license is included in `app/src/main/res/raw/doto_ofl.txt`.
