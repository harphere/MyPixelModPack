<<<<<<< HEAD
# 3.10.0 validation

Completed locally:
- Verified recovered 3.9.0 ZIP against its locked source hashes before editing.
- Compiled changed navigation hook, shared vector renderer and settings Activity, including their referenced Pack source dependencies, against Android 16 and Xposed API 82 with Java 17 source/target. Deprecation/toolchain warnings only.
- Inspected matching vector geometry rendered in black and white: gear with transparent hole, outward arrow and filled-corner square. This is a vector preview, not a phone screenshot.
- Source-integrity, XML/manifest and final ZIP integrity/digest checks.

Added native Robolectric rendering checks for bounded/distinct/tinted artwork, the gear hole, keyboard rotation and Canvas/Paint state preservation. Extended the existing settings UI test to exercise the new option and retain the old styles. These Android tests, full unit suite, lint, APK build and version/signature checks run in GitHub Actions; they were not run locally.

Device validation remains: select Square tools (photo), reboot/restart Launcher3; verify Back/Home/Recents actions, dark/light bars, keyboard rotation, OPA and Gboard arrows. Existing feature scopes and touch handling are unchanged.
=======
# 3.9.0 validation

Completed locally:
- Recovered 3.8.2 source ZIP and verified all original locked SHA-256 digests.
- Compiled changed battery placement, battery hook, roaming hook and Home UI, including their referenced source dependencies, against Android/Xposed APIs with Java 17 source/target settings. Only deprecation/toolchain warnings.
- Eight battery hierarchy checks using a lightweight View fixture passed. These validate branch selection and anchor lookup, not Android measurement or rendering.
- Source-integrity, manifest/XML and release ZIP checks passed.

Added six Robolectric BatteryPlacementTest cases and a UI regression test for the roaming toggle's default/off/independent state. These, full existing tests, lint, APK compilation and signature/version checks run in GitHub Actions and were not executed locally. No device or Iconify debug-3054 binary testing is claimed.

Device validation: dual-row placement, swap rows, rotation and lock/unlock; roaming R hidden/restored after restart; existing battery animation/appearance and other components preserved.
>>>>>>> aeb0200698adbe929c72ff3f05f6efd9e2e7e166
