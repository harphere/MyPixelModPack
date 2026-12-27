# 3.11.2 validation

Verified the complete recovered 3.11.1 baseline against its source hashes. Extended the existing app-route test inputs for Nekogram stable and beta. The 20 targeted pure-Java JUnit routing, hit-selection and gesture tests passed locally. Updated policy/Home UI compilation against Android 16 and Xposed API 82, source/XML/workflow/version checks and final ZIP integrity checks passed.

Full Android/Robolectric suite, lint and APK build must run in GitHub Actions; those tasks were not executed locally. Live Nekogram icon taps need device verification. The 3.11.1 class-based StatusBarManager lookup fix is retained byte-for-byte in NotificationIconTapModule.
