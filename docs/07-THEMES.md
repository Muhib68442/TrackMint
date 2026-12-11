# 07 — Themes and Appearance

## 1. Theming model

Material 3 theming with:

1. **Mode:** System / Light / Dark.
2. **Accent (seed) color:** Mint (default), Blue, Purple, Orange, Rose, Slate.
3. **Dynamic color:** optional on Android 12+ (uses wallpaper colors).
4. **Font size:** app-wide scale (Small / Medium / Large / Extra large).

Settings persist in DataStore and apply instantly, no restart.

## 2. Color roles

Every theme defines the Material 3 roles; screens only reference roles, never
hard-coded colors:

- `primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`
- `secondary`, `tertiary`, and their containers
- `background`, `onBackground`, `surface`, `onSurface`
- `surfaceVariant`, `outline`, `error`, `onError`
- Custom extension colors:
  - `deposit` (green) / `expense` (red) / `neutral`
  - `balancePositive` / `balanceNegative`

### Semantic colors (default proposal)

| Token | Light | Dark |
|-------|-------|------|
| Deposit | `#1E7E34` | `#4ADE80` |
| Expense | `#E63946` | `#F87171` |
| Warning | `#B45309` | `#FBBF24` |
| Info | `#2563EB` | `#60A5FA` |

> These are proposals; final values need contrast verification and your
> approval (see [14-OPEN-DECISIONS.md](./14-OPEN-DECISIONS.md)).

## 3. Accent themes

| Name | Seed | Feel |
|------|------|------|
| Mint (default) | `#3CA855` | Brand green, calm |
| Blue | `#2563EB` | Professional |
| Purple | `#7C3AED` | Modern |
| Orange | `#EA580C` | Energetic |
| Rose | `#E11D48` | Warm |
| Slate | `#475569` | Minimal |

The seed produces a full tonal palette via Material 3 color utilities. Accent
selection is stored as `accent_theme`.

## 4. Dynamic color

- If enabled **and** Android 12+, use `dynamicLightColorScheme(context)` /
  `dynamicDarkColorScheme(context)`.
- If disabled or older, fall back to the chosen accent palette.
- Toggle is hidden on API < 31.
- Dynamic color does not override semantic deposit/expense colors.

## 5. Typography

Options to confirm:

- **A. System default (Roboto)** — best performance, familiar, no bundled font.
- **B. Keep Poppins** (as v1) — brand consistency, bundled `.ttf` files.
- **C. Material 3 default with Poppins for titles only** — hybrid.

Proposal: **B or C** to retain TrackMint identity. Fonts must be licensed and
bundled under `res/font/`. Provide font family with weights 400/500/600.

## 6. Font size

Map to app text scale (not raw `sp` multiplication):

| Setting | Scale |
|---------|-------|
| Small | 0.85× |
| Medium | 1.0× (default) |
| Large | 1.15× |
| Extra large | 1.3× |

- Respect system font scale as the baseline; the app setting multiplies it.
- Layouts must remain usable at 200% system scale.
- Store `font_scale` in DataStore.

## 7. Compose implementation sketch

```kotlin
@Composable
fun TrackMintTheme(
    themeMode: ThemeMode,
    accent: AccentTheme,
    useDynamicColor: Boolean,
    fontScale: Float,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> accent.darkScheme()
        else -> accent.lightScheme()
    }

    val baseTypography = Typography()
    val scaledTypography = baseTypography.scaled(fontScale)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = scaledTypography,
        shapes = TrackMintShapes,
        content = content
    )
}
```

Access semantic colors through a `CompositionLocal`:

```kotlin
val LocalMoneyColors = staticCompositionLocalOf {
    MoneyColors(deposit = Color.Unspecified, expense = Color.Unspecified)
}
```

## 8. Persistence

| Key | Values | Default |
|-----|--------|---------|
| `theme_mode` | system / light / dark | system |
| `accent_theme` | mint / blue / purple / orange / rose / slate | mint |
| `use_dynamic_color` | Boolean | true (API 31+) |
| `font_scale` | Float | 1.0 |

Settings flow is collected at the app root; `MainActivity` wraps content in
`TrackMintTheme`.

## 9. Applying on startup

1. DataStore emits settings.
2. Root composable recomposes with new theme values.
3. No activity recreation required.
4. Edge-to-edge system bars use theme surface colors and icon contrast.

## 10. Contrast and accessibility

- Verify every text/background pair ≥ 4.5:1 (normal) / 3:1 (large).
- Do not encode +/− only with color; include sign and label.
- Test all accents in light and dark.
- Provide a "High contrast" option later if requested.
- Dynamic color can reduce contrast; keep semantic colors fixed.

## 11. Assets

- Adaptive launcher icon (foreground/background/monochrome).
- Splash screen using `SplashScreen` API with themed background.
- No dark-mode-incompatible raster assets; prefer vectors.
- v1 logo can be reused if resolution/licensing allows.

## 12. Migration from v1 settings

When importing a v1 backup or upgrading, map:

| v1 | v2 |
|----|----|
| `currency` | `currency_code` |
| `theme` (`light`/`dark`) | `theme_mode` |
| `fontSize` (`medium`/`large`) | `font_scale` (1.0 / 1.15) |
| `isFirstTime` | `first_run_completed` (inverse) |
| `appLock` | dropped (not in v2.0) |
