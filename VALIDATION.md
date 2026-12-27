# 3.11.0 validation

Completed locally: targeted Android 16/Xposed API 82 compilation of the notification tap hook and Home settings UI; 20 real JUnit 4 tests covering app/download eligibility, pending completion metadata, app refresh vs file identity, horizontal and dual-row selection, touch bounds and drag/long-press/multi-touch cancellation. All 20 passed. Source/XML/workflow, version, baseline-preservation and release ZIP digest checks passed.

The full Android/Robolectric suite, native rendering, lint and APK packaging run through GitHub Actions and were not run locally for this release. Live LSPosed dispatch, Iconify rows and file-opening behaviour need device validation. The identified code gaps are not proof of the cause of every intermittent tap failure.

CI's alternate Robolectric runtime endpoint, full exception logs and always-uploaded test reports remain enabled. No tests are skipped.
