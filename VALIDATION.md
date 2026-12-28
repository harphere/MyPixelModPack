# 3.11.3 validation

Recovered complete 3.11.2 and verified the ZIP SHA-256 and every locked source digest before editing.

Locally executed 26 JUnit tests for app/download routing, two-dimensional hit selection and gesture qualification. All passed, including six new cases covering distinct movement, timeout, pointer and reversed-time reasons; exact threshold boundaries; maximum displacement; and per-gesture diagnostic reset. No gesture thresholds were widened.

Compiled NotificationIconTapModule and its pure-Java dependencies against Android 16 and Xposed API 82 using Java source/target 17 and a minimal PackRuntime reporting stub. This checks the changed hook's Android API usage, not live hook execution. The compiler emitted the source-17 system-module-path warning and existing deprecated-API notes.

Source/integrity checks, release metadata and final ZIP integrity passed. Compared runtime sources with 3.11.2: only IconTapGesture, NotificationIconTapModule and the HomeActivity diagnostic build identifier changed. The 3.11.1 typed StatusBarManager service-lookup lint fix is retained.

Full Gradle/Robolectric tests, lint and APK packaging were not run locally and remain enabled in GitHub Actions. No live phone validation has been performed. This is a diagnostic release, not a confirmed correction of the reported cancellation.
