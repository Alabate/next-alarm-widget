#!/usr/bin/env bash
# Takes README screenshots on a running emulator: sets an alarm in the Clock app,
# pins the widget to the home screen, then captures light (English) and
# dark (French) variants.
set -euo pipefail

PKG=com.nextalarmwidget
OUT=docs/screenshots
UI="python3 .github/scripts/ui.py"
mkdir -p "$OUT"

adb install -r app/build/outputs/apk/debug/app-debug.apk

# Quiet, deterministic status bar.
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command enter
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 2200
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false
adb shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false

# Alarm for tomorrow 7:30 through the standard Clock intent.
adb shell am start -W -a android.intent.action.SET_ALARM \
  --ei android.intent.extra.alarm.HOUR 7 \
  --ei android.intent.extra.alarm.MINUTES 30 \
  --ez android.intent.extra.alarm.SKIP_UI true
sleep 3
adb shell input keyevent KEYCODE_HOME
sleep 2

# Pin the widget from the app's "Add widget" button, accept the launcher dialog.
adb shell am start -W -n "$PKG/.MainActivity"
$UI tap '^add widget$'
$UI tap '^(add|add automatically|add to home screen)$'
sleep 3
adb shell input keyevent KEYCODE_HOME
sleep 3

refresh() {
  adb shell am broadcast -n "$PKG/.NextAlarmWidget" -a "$PKG.MIDNIGHT_REFRESH" >/dev/null
  sleep 3
}

capture() { # name
  refresh
  adb exec-out screencap -p > "$OUT/$1-home.png"
  read -r l t r b < <($UI bounds "$PKG:id/widget_root")
  python3 - "$OUT/$1-home.png" "$OUT/$1-widget.png" "$l" "$t" "$r" "$b" <<'PY'
import sys
from PIL import Image
src, dst, l, t, r, b = sys.argv[1], sys.argv[2], *map(int, sys.argv[3:])
pad = 48
img = Image.open(src)
img.crop((max(l - pad, 0), max(t - pad, 0), min(r + pad, img.width), min(b + pad, img.height))).save(dst)
PY
}

adb shell cmd uimode night no
adb shell cmd locale set-app-locales "$PKG" --locales en-US
sleep 3
capture light-en

adb shell cmd uimode night yes
adb shell cmd locale set-app-locales "$PKG" --locales fr-FR
sleep 5
capture dark-fr
