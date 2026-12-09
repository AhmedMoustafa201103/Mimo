# Mimo architecture notes

The runtime is organized around small boundaries rather than character-specific logic in the service:

- `PetStateMachine` handles interaction events and produces semantic states.
- `PetTheme` describes a theme's identity, palette, supported states, and default dimensions.
- `DefaultSquareView` is the first Canvas renderer. The service owns its Android window but does not determine the character's facial style.
- `PetSettingsStore` is the persistence boundary for user preferences.
- `PetOverlayService` owns the WindowManager window and foreground notification. The Compose activity handles permission onboarding and settings.

The overlay is started by a visible user action. The special-use foreground service declaration identifies its user-visible companion-overlay purpose on newer Android versions. System policy and vendor battery settings can still affect long-running behavior. The service does not restart automatically after reboot.

Position coordinates are stored in screen pixels from the top-left. A future display metrics/insets adapter should normalize and clamp the saved point on configuration changes. The current implementation clamps movement at the top/left and should be extended with cutout-aware bounds and snapping before claiming full rotation support.

## Extension points

Implement a `PetTheme` and matching renderer for a new visual style, then have a catalog return the available implementations. Keep expression mapping in the renderer and state changes in `PetStateMachine`. The initial catalog contains only `DEFAULT_SQUARE`.

## Runtime gaps to close

Ambient scheduling and lifecycle suspension, live settings updates inside the service, edge snapping, insets-aware rotation handling, and reliable live status reporting are not complete in this first foundation pass. The README's device checklist must be run on supported phones before release.
