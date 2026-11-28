# IdleGuard

LSPosed module for preventing ordinary application UIDs from mutating the persistent DeviceIdle user whitelist.

## Stack

- LSPosed Modern Xposed API 102
- System process scope: `android` (system_server)
- Miuix Compose UI
- GitHub Actions APK build

## Behavior

The module hooks only public persistent whitelist mutation methods on
`DeviceIdleController.BinderService`:

- `addPowerSaveWhitelistApp(String)`
- `addPowerSaveWhitelistApps(List<String>)`
- `removePowerSaveWhitelistApp(String)`

Calls from ordinary application UIDs (10000+) are blocked. System and shell
UIDs are allowed. Internal controller methods are deliberately not hooked, so
system-owned internal maintenance is not intercepted.

Temporary allowlist APIs, WakeLock APIs, system/system-excidle internals,
PowerKeeper, Thermal, IPA, Modem, RIL and notification services are not hooked.

## Compatibility

HyperOS can customize DeviceIdleController. The module logs the exact Binder
methods it hooks. If no methods are matched, it reports available whitelist
methods instead of claiming the guard is active. Verify the `IdleGuard` tag
after reboot before relying on it.

The supplied device audit showed no user/user-excidle entries at that time and
an empty immutable `/data/system/deviceidle.xml`. This module does not edit
that file and does not run any periodic task.

## Build

GitHub Actions builds `app-debug.apk` on pushes to `main`. Download the
`IdleGuard-debug-apk` artifact from the workflow run.
