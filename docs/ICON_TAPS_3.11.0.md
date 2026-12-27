# Notification-icon taps — 3.11.0

## Added apps

The existing optional Tap notification icons switch now supports WhatsApp and WhatsApp Business (com.whatsapp / com.whatsapp.w4b), official Telegram Play and direct-download packages (org.telegram.messenger / org.telegram.messenger.web), plus completed downloads posted by Titanium (io.github.jqssun.helium). AquaMail, YAATA and Phone remain supported. Third-party Telegram forks and downloads posted by an external/system download manager are not automatically treated as Titanium notifications.

For messaging/Phone notifications, the app launcher is preferred; an activity notification content action is used if no launcher is available. For a completed Titanium download, the notification content action is preferred, as it can open the file or the downloads screen. Chromium may use a SERVICE PendingIntent for this content action, which the previous activity-only fallback could not handle. Only the contentIntent is used; action buttons (pause, cancel, delete, etc.) are never invoked. The notification is not explicitly dismissed by the Pack, though its normal content action may update it.

Completed download recognition uses the Chromium completed_downloads channel, or offline_pin artwork in a downloads group. Ongoing/indeterminate/incomplete-progress notifications are excluded; paused/failed notifications are not inferred completed merely because they are non-ongoing or use stat_sys_download_done. No filenames, message text, senders or notification keys are logged or parsed for this decision. Titanium forks/versions with different metadata need separate verification.

## Tap reliability changes

- The outer StatusBarWindowView is hooked where present, with PhoneStatusBarView fallback. Nested superclass/forwarded dispatch is depth-guarded so one gesture is processed once; native child CANCELs no longer reset the recognizer while an outer window is dispatching.
- Nearest-icon selection uses both X and Y with bounded padding and clipping to the status-bar band. This distinguishes icons in Iconify's dual rows. All icons participate before app eligibility is filtered, so touching an unsupported icon cannot launch a supported neighbour.
- The app selected on DOWN is retained. If AquaMail/YAATA replaces or regroups its notification view before UP, a current notification of the same package/user can supply the app route. It never switches to another app. A Titanium file action requires the same notification key, preventing a different file being substituted mid-tap.
- StatusBarIconView subclasses and notification-entry wrappers are recognized.
- ActivityStarter is captured when constructed where supported, with Dependency lookup and direct-launch fallback. If an ActivityStarter method body throws, the action is not blindly retried because it may already have been sent.

Keyguard remains respected. Other-user/work-profile notifications remain excluded. Swipes beyond Android touch slop, multi-touch, long presses and genuine outer-window CANCELs do not launch an app. No gesture threshold is widened, no background polling or automatic app force-stop is added.

## Install and verify

Build the included GitHub Actions ZIP, install the APK and reboot/restart System UI. Leave Status bar → Tap notification icons enabled. No new app scopes are needed for this feature: existing System UI scope is sufficient. Test AquaMail and YAATA simultaneously, each new app, both Iconify rows and one completed Titanium download. Swipe down from the same area to verify native shade behaviour.

If a tap fails, copy Pack startup diagnostics immediately. notification_tap identifies installed surfaces; notification_tap_selection identifies the app selected; notification_tap_last records misses/cancellations; notification_tap_open records launch requests/errors. A launch-requested message means the API accepted the request, not verified foreground visibility. Phone testing is still required.

Square tools navigation, battery/Iconify compatibility, roaming work and CI repository/report changes from 3.10.2 are retained. This release does not claim to resolve the outstanding ROM-specific roaming R report.

## References inspected

Titanium package: https://play.google.com/store/apps/details?id=io.github.jqssun.helium
Chromium download notification construction and completion metadata: https://github.com/chromium/chromium/blob/58b4236bf694bb276be6befa2add1d1acd1aacf6/chrome/android/java/src/org/chromium/chrome/browser/download/DownloadNotificationFactory.java
Chromium channels: https://github.com/chromium/chromium/blob/58b4236bf694bb276be6befa2add1d1acd1aacf6/chrome/browser/notifications/android/java/src/org/chromium/chrome/browser/notifications/channels/ChromeChannelDefinitions.java
SystemUI activity/content-action interface: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-release/packages/SystemUI/plugin/src/com/android/systemui/plugins/ActivityStarter.java
