# 3.10.1 validation

Inspected GitHub run 50349585902 and job 155323052147 through the GitHub connector. Production/test Java compilation succeeded. All 21 Robolectric test classes failed during Android-runtime artifact fetching; all 23 plain-Java tests passed. No Android test assertion result is claimed.

Configured per-test-JVM Robolectric repository properties as documented by Robolectric, with full exception logging and always-uploaded reports. Verified workflow YAML, release versions, source lock and ZIP integrity locally. Full Gradle/Android tests and build must be rerun in GitHub Actions. The runtime endpoint change is not a guarantee against every network/server failure.
