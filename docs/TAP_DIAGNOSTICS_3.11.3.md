# Notification-icon tap cancellation diagnostics

The supplied 3.11.2 report shows YAATA was selected among three icons and then cancelled. The previous combined message cannot distinguish movement, timeout, extra pointers or a native window CANCEL.

3.11.3 records these separately. Each cancellation includes the selected app package, event action, duration in milliseconds, maximum displacement from DOWN in screen pixels, configured touch slop in pixels, timeout, pointer count, matching DOWN time and dispatch surface. Maximum displacement is preserved even when the finger returns. Repeated MOVE events do not write diagnostics. No notification content, file names, notification keys or absolute touch locations are logged.

A dedicated notification_tap_cancel entry preserves the latest selected-gesture cancellation even if opening the Pack or touching a locked screen later replaces notification_tap_last. notification_tap_release records an accepted UP before launch; it is not confirmation the application opened. notification_tap_open retains launch-request results. A new DOWN replacing an unfinished gesture is reported separately. notification_tap_hooks preserves installation details in a key the dispatcher does not overwrite.

A window_CANCEL means the native dispatch path delivered ACTION_CANCEL; it alone does not explain why System UI cancelled it. A slop violation means the measured displacement exceeded the existing Android threshold. Thresholds, lock checks, drag handling, target selection and activity launch paths remain unchanged.

Install, reboot, verify 3.11.3, unlock fully, tap YAATA once, and immediately copy the six notification_tap_* entries listed in REPLACE_FILES.md. No additional app scope is required.
