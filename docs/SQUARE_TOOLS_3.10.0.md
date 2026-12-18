# Square tools navigation — 3.10.0

Adds Navigation → Navigation icons → Customize → Square tools (photo), reproducing the supplied reference as original code-drawn vectors:
- Left square with a gear: Back.
- Middle open square with an outward arrow: Home.
- Right open square with a filled corner: Recents.

The image is used as a visual reference only: button actions, touch targets, accessibility labels and long-press actions remain Launcher3's existing navigation behaviour. These icons do not launch Settings or an external-link action. The Back graphic rotates with keyboard visibility; Home/Recents do not. Existing black/white live navigation tint, pressed opacity, OPA Home animation, Gboard arrows and Nav Bar Match hooks are retained.

The new style is optional. Dots, hashmarks and mixed dots remain available with the same stored values; upgrading does not change the chosen style. Previews use the same renderer as the navigation hook. The settings page scrolls on shorter screens.

Build/install using the complete source ZIP and included GitHub Actions workflow, then select Square tools (photo), ensure the Pack's Navigation icons switch is enabled, and restart Launcher3 or reboot. Existing Launcher3 scope is sufficient. No System Framework scope is needed. This remains a three-button navigation feature; it does not add buttons in gesture navigation.

All 3.9.0 components, including Iconify dual-status-bar battery placement and the optional roaming R toggle, remain in the package. The charging bolt remains removed.
