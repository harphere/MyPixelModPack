# 3.10.2 validation

Local validation: targeted compilation of RoamingIconModule against Android 16 and Xposed API 82; reflection check of the public MutableStateFlow(false) factory on kotlinx-coroutines 1.9.0 (returns compatible Flow and StateFlow with false value); resource-name allowlist checks; source/XML/workflow and final ZIP integrity checks.

Referenced AOSP android16-release MobileIconViewModel.kt: both aggregate MobileIconViewModel.roaming (Flow) and private CellularIconViewModel.roaming (StateFlow) are display-layer getters. https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-release/packages/SystemUI/src/com/android/systemui/statusbar/pipeline/mobile/ui/viewmodel/MobileIconViewModel.kt

These checks do not execute live LSPosed hooks, the user's ROM, Iconify or a device status bar. Full tests/lint/APK build run through the retained Actions workflow. Device verification is required; no promise that an unidentified ROM-specific R renderer is covered.
