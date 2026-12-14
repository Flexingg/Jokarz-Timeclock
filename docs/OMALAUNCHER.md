# Jokarz Timeclock on the Omalauncher home screen

From v2.12.0, Jokarz Timeclock shares the shift with [Omalauncher](https://github.com/Flexingg/omalauncher)
widgets, and they can clock you in and out without opening the app. Omalauncher ships a ready-made
widget for it, `examples/jokarz-timeclock.owl`.

## Setting it up

1. In Omalauncher, move `examples/jokarz-timeclock.owl` up into the widgets folder (or ask its agent
   to add the Jokarz Timeclock widget).
2. The widget says *tap, then allow this launcher*. Tap it: Jokarz Timeclock opens on Settings with a
   **LAUNCHERS** section listing Omalauncher. Turn its switch on.
3. Back on the home screen the widget shows the shift at once. Its button clocks in and out; while
   clocked in, a second one starts and ends a break.

Turning the switch off stops the widget reading anything. The list is kept on the phone only: it is
not in backups.

## How it works

Omalauncher's `android.app("com.randallengineering.jokarztimeclock")` (owl 29) calls this app's
provider, `com.randallengineering.jokarztimeclock.omalauncher`, method `read`
(`launcher/LauncherDataProvider.kt`, contract version 1 of Omalauncher's `docs/APP_DATA.md`):

- a launcher that is not allowed gets `status: ask` and is listed in Settings ▸ LAUNCHERS;
- an allowed one gets `status: ok` and the JSON below, built from the state already in memory.

Every change to the state (clock in/out, a break, an edit, an import) and every switch in Settings
calls `notifyChange` on `content://com.randallengineering.jokarztimeclock.omalauncher/data`, so the
widget reads again at once. The timer itself ticks in the widget from `shiftStart`: the app is
never woken up to move it.

The widget's buttons open `jokarz://launcher?action=…` links, handled by
`launcher/LauncherActionActivity.kt`, an activity with no UI that clocks in or out exactly as the
app's own widget does (live notification, Tasker event) and finishes with a toast.

## The JSON

Times are Unix seconds, durations whole seconds. Fields are only ever added, never renamed.

| field | |
|---|---|
| `version` | `1` |
| `clockedIn` | whether a shift is running |
| `onBreak` | whether a break is running |
| `shiftStart` | when the running shift started, or null |
| `breakStart` | when the running break started, or null |
| `breakSeconds` | breaks already finished in the running shift (the running one is `now - breakStart`) |
| `clockOutAt` | when the standard (non-overtime) shift ends, bank-adjusted Mon–Thu as in the app; null while clocked out |
| `dayStart` | local midnight that starts today |
| `todaySeconds` | clocked time of today's **finished** shifts |
| `weekStart` | local midnight that starts this week (Monday) |
| `weekSeconds` | clocked time of this week's finished shifts |
| `periodStart` | the start of the pay period |
| `periodEnd` | the end of the pay period |
| `periodSeconds` | clocked time of the pay period's finished shifts |
| `bankedHours` | hours banked this week (negative: behind), as of `asOf`, the running shift included |
| `standardShiftHours` | the standard shift length from Settings |
| `money` | earnings as of `asOf`, the running shift included; null when *Hide money amounts* is on |
| `money.today` | today's earnings |
| `money.period` | the pay period's earnings |
| `money.mode` | `gross` or `net`, whichever the app shows |
| `money.currency` | `USD` |
| `asOf` | when this was read |
| `links` | links a widget opens with `url(...)` |
| `links.open` | opens the app |
| `links.clockIn` | clocks in (nothing if already clocked in) |
| `links.clockOut` | clocks out (nothing if clocked out) |
| `links.toggle` | clocks in or out |
| `links.break` | starts or ends a break |
| `links.settings` | opens Settings, where launchers are allowed |

The totals leave the running shift out on purpose, so a widget adds it with its own clock:

```owl
source tc = android.app("com.randallengineering.jokarztimeclock")
source now = clock every 1s
let d = tc.data
let shift = d.clockedIn ? now - d.shiftStart : 0
let today = d.todaySeconds + (d.clockedIn && d.shiftStart >= d.dayStart ? shift : 0)
```

A shift belongs to the day it started on, as everywhere in the app, hence the `dayStart` check.

## Security

The provider is exported without a permission and decides per caller: Android sets
`callingPackage` from the caller's uid, so another app cannot pose as an allowed launcher. The
`jokarz://launcher` links can be opened by any app, as the existing `jokarz://timeclock?action=…`
link and the Tasker receiver already could; they only skip bringing the app to the front.
