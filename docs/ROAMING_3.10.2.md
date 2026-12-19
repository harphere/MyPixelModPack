# Roaming R coverage correction — 3.10.2

The previous implementation resolved two IDs during process startup and stopped entirely if they were absent. It also only targeted traditional ImageView-based roaming indicators. This revision retains hooks even if startup lookup would have failed and matches the roaming resource names against each actual view's Resources. Caches are separated by Resources instance to avoid collisions with Iconify/module view IDs.

The new primary path intercepts roaming-display getters on SystemUI mobile UI view-model classes (MobileIconViewModel, CellularIconViewModel and known wrapper variants). When the getter returns a Flow/StateFlow it supplies a false StateFlow; boolean variants receive false. It only replaces a flow when its type is compatible, preserves original getter exceptions and leaves the view fallback active if reflection is unavailable. No interactor, repository, TelephonyManager or radio data is modified. Compose consumers of these same UI getters are covered without needing a child roaming ImageView.

View fallback covers mobile_roaming, mobile_roaming_space, mobile_roaming_icon and mobile_roaming_indicator and rescans at mobile binder/status-bar attachment boundaries. It does not hide arbitrary text containing the letter R. No periodic scanning or background polling is added. These paths are source-based compatibility improvements, not a confirmed diagnosis of the user's live layout.

Build/install and reboot; keep Status bar → Hide roaming indicator (R) enabled and System UI scoped. Existing enabled switches/settings survive the update. To restore the stock R, turn this switch off and reboot/restart System UI.

If R remains, copy Pack diagnostics after the status bar appears: hide_roaming_hooks reports which UI getters were hooked; hide_roaming_flow records an actual getter replacement; hide_roaming_view records an actual view match. A screenshot of where the R appears and the Android/ROM version will distinguish any remaining different layout implementation. An installed hook is not proof that the live UI used it.

All Square tools navigation artwork, previous components, battery/Iconify placement and CI runtime-download fixes remain unchanged.
