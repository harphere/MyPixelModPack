# 3.11.1 validation

The supplied 3.11.0 Actions log shows its unit test and APK assembly tasks completed; lint failed on one WrongConstant error at the statusbar service-name lookup. This revision changes that lookup to Context.getSystemService(Class), without disabling lint or changing the intended runtime behaviour.

Locally: baseline source hashes verified; corrected notification hook compiled against Android 16/Xposed API 82; source-integrity, XML/workflow, version and ZIP checks passed. Full Android Gradle/lint execution must be verified in the next GitHub Actions run; it was not run locally. Device notification taps still need testing.
