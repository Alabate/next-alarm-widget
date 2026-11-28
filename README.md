# Next Alarm Widget

A minimal Android home screen widget that shows **your next alarm** (time +
"Today" / "Tomorrow" / day). Tapping it opens the **alarm list of your default
Clock app**.

- No sensitive permissions, no network access, no dependencies.
- Updates instantly when an alarm is added, changed or removed
  (`ACTION_NEXT_ALARM_CLOCK_CHANGED`), plus a refresh at midnight.
- Material You colors (Android 12+), light/dark theme, resizable, lock screen support.
- Translated into English, French, German, Spanish, Italian, Portuguese
  (Portugal and Brazil), Dutch and Polish. Time and date follow your system settings.
- Android 8.0+ (API 26).

> The widget shows the next alarm known to the system
> (`AlarmManager.getNextAlarmClock()`), i.e. your Clock app's next alarm — or
> another alarm app's, if it schedules an earlier one.

## Install

1. Download `next-alarm-widget.apk` from the [Releases](../../releases) page
   (or the artifact of the latest build in the *Actions* tab).
2. Open it on your phone and allow installs from that source.
3. Long-press the home screen → **Widgets** → **Next alarm**
   (or open the app and tap "Add widget").

## Build

```sh
./gradlew assembleRelease
# → app/build/outputs/apk/release/app-release.apk
```

Every push to `main` builds the APK and publishes (or updates) the
`v<versionName>` release. Bump `versionCode` / `versionName` in
`app/build.gradle` to ship a new version.

## Signing

APKs are signed with `signing/shared.keystore`, an **intentionally public** key
(password `android`) so that each build can be installed over the previous one.
Use your own key if you ever distribute the app on the Play Store.

## Contributing translations

Add a `app/src/main/res/values-<lang>/strings.xml` file, copying the keys from
`app/src/main/res/values/strings.xml`.
