# Next Alarm Widget

A minimal Android home screen widget that shows **your next alarm** (time +
"Today" / "Tomorrow" / day). Tapping it opens the **alarm list of your default
Clock app**.

> 🤖 Built entirely with AI, open to contributions — see [Contributing](#contributing).

<p align="center">
  <img src="docs/screenshots/light-en-widget.png" alt="Widget, light theme, English" width="280">
  <img src="docs/screenshots/dark-fr-widget.png" alt="Widget, dark theme, French" width="280">
</p>
<p align="center">
  <img src="docs/screenshots/light-en-home.png" alt="Widget on the home screen" width="270">
</p>

<sub>Screenshots are taken automatically on an Android 14 emulator by the
[Screenshots workflow](.github/workflows/screenshots.yml).</sub>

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

Release APKs are signed in CI with a private key stored in the repository
secrets. Without these secrets, CI only builds a debug APK (artifact, no release).

To set it up, generate a key once on your computer:

```sh
keytool -genkeypair -v -keystore release.keystore -alias nextalarm \
  -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Next Alarm Widget"
base64 -w0 release.keystore > release.keystore.b64   # macOS: base64 -i release.keystore -o release.keystore.b64
```

Then add these secrets under *Settings → Secrets and variables → Actions*
(or with `gh secret set NAME`):

| Secret | Value |
| --- | --- |
| `SIGNING_KEYSTORE_BASE64` | contents of `release.keystore.b64` |
| `SIGNING_KEYSTORE_PASSWORD` | keystore password |
| `SIGNING_KEY_ALIAS` | `nextalarm` |
| `SIGNING_KEY_PASSWORD` | key password (same as the keystore password by default) |

Keep `release.keystore` somewhere safe and never commit it: losing it means
future updates can no longer be installed over existing installs.

To build a signed APK locally, export `SIGNING_KEYSTORE_PATH` and the three
other variables before running `./gradlew assembleRelease`.

## Contributing

This project was written entirely with AI ([Claude Code](https://claude.com/claude-code)),
from the widget code to the CI workflows and this README. It is nonetheless a
regular open source project: issues and pull requests are welcome, whether
written by hand or with AI.

- **Bugs and ideas:** open an [issue](../../issues), ideally with your Android
  version, phone model and Clock app.
- **Code:** open a pull request against `main`. CI builds the APK, and the
  [Screenshots workflow](.github/workflows/screenshots.yml) refreshes the README
  screenshots once it is merged.
- **Translations:** add `app/src/main/res/values-<lang>/strings.xml`, copying
  the keys from `app/src/main/res/values/strings.xml`.

## License

[MIT](LICENSE)
