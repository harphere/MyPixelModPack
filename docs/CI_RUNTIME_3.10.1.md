# CI runtime download correction — 3.10.1

Run 50349585902 at commit 086d7403d9b1f8976772477875391b441c71f952 compiled production and test Java successfully. All 21 Robolectric classes failed at classMethod during MavenArtifactFetcher runtime resolution (IOException); their test assertions were never reached. The other 23 plain-Java tests passed. The abbreviated log did not include the HTTP response code or artifact URL, so a specific rate-limit/server failure is not established.

Robolectric fetches Android SDK jars separately from Gradle dependencies. This build explicitly configures each test JVM to resolve those jars through https://repo.maven.apache.org/maven2 instead of Robolectric's default repo1 endpoint. See https://robolectric.org/configuring/ and https://robolectric.org/blog/2023/11/11/improving-android-all-downloading/.

Test logging now prints full exceptions and causes. Actions always uploads HTML/XML test reports plus available lint/problem reports, including on test failure, as MyPixelModPack-3.10.1-test-reports. Tests remain required; nothing is skipped or ignored. This change addresses the known fetch stage; it does not establish that all Android assertions pass afterward. Re-run Actions to verify.

All Square tools navigation artwork and earlier runtime features are retained. Version/build identifiers are updated only for this release. The targetSdk/minSdk warning is separate from the confirmed download failure; those runtime-sensitive values are unchanged.
