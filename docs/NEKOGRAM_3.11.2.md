# Nekogram notification-icon taps — 3.11.2

Adds Nekogram (tw.nekomimi.nekogram) and its official beta (tw.nekomimi.nekogram.beta) to the existing notification-icon APP route. These package IDs are documented by Nekogram's official project: https://github.com/Nekogram/Nekogram.

Tapping a visible Nekogram notification icon opens that Nekogram app through the same launcher/content-activity fallback as Telegram, AquaMail and YAATA. Nekogram notification icons use the existing nearest-icon selection, refreshed-icon handling and lock-screen restrictions. The message/conversation itself is not promised when the app launcher is used. No extra Nekogram LSPosed scope is required for this feature; the existing System UI scope and Tap notification icons switch suffice.

Build, install and reboot/restart System UI. Keep Tap notification icons enabled. All other tap targets, Square tools artwork, battery/Iconify placement, roaming hooks, CI runtime-repository fix and typed status-bar-service lookup fix remain unchanged.
