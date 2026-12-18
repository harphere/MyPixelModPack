# 3.10.0 validation

Completed locally:
- Verified recovered 3.9.0 ZIP against its locked source hashes before editing.
- Compiled changed navigation hook, shared vector renderer and settings Activity, including their referenced Pack source dependencies, against Android 16 and Xposed API 82 with Java 17 source/target. Deprecation/toolchain warnings only.
- Inspected matching vector geometry rendered in black and white: gear with transparent hole, outward arrow and filled-corner square. This is a vector preview, not a phone screenshot.
- Source-integrity, XML/manifest and final ZIP integrity/digest checks.

Added native Robolectric rendering checks for bounded/distinct/tinted artwork, the gear hole, keyboard rotation and Canvas/Paint state preservation. Extended the existing settings UI test to exercise the new option and retain the old styles. These Android tests, full unit suite, lint, APK build and version/signature checks run in GitHub Actions; they were not run locally.

Device validation remains: select Square tools (photo), reboot/restart Launcher3; verify Back/Home/Recents actions, dark/light bars, keyboard rotation, OPA and Gboard arrows. Existing feature scopes and touch handling are unchanged.
