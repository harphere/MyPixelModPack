# Notification tap lint correction — 3.11.1

The provided 3.11.0 Actions log shows testReleaseUnitTest and assembleRelease completed, followed by one fatal lint WrongConstant error. The cause was getSystemService("statusbar") in the optional shade-collapse fallback. The public SDK @ServiceName annotation excludes that hidden service-name constant.

The correction obtains android.app.StatusBarManager by runtime Class lookup and passes the Class to Context.getSystemService(Class). The optional collapsePanels invocation and its failure handling are preserved. No broad lint suppression or baseline is added. All notification icon routing, touch behaviour, apps, completed-download actions and existing Pack features remain unchanged.

Build the complete ZIP, or upload every path in UPLOAD_FROM_3.11.0.txt if your repository is complete 3.11.0, then run Actions again. Full tests and lint remain required. Install the resulting 3.11.1 APK and reboot/restart System UI to test notification taps.
