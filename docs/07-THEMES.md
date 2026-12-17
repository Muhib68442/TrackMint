# 07 — Themes and Appearance

## 1. Current theming model

- **Theme mode:** System / Light / Dark.
- **Dynamic color:** off by default; toggle shown only on Android 12+ (API 31+).
- **Accent:** fixed mint brand palette. An `accent_theme` preference exists with
  default `mint`, but there is no accent picker and the theme does not read it.
- **Font size:** in-app slider from 85% to 130%.
- **Tap sounds:** fixed on; the settings toggle is intentionally commented out.

Settings are stored in Preferences DataStore and applied immediately through
`MainActivity` and `TrackMintTheme` without recreating the activity.

## 2. Theme implementation

`TrackMintTheme` in `ui/theme/Theme.kt`:

- Computes `darkTheme` from system setting or the user's choice.
- Uses `dynamicDarkColorScheme` / `dynamicLightColorScheme` when the dynamic
  toggle is enabled on API 31+.
- Otherwise uses the fixed light/dark mint `ColorScheme`s.
- Provides `TrackMintColors` through a composition local for semantic colors.
- Applies font scale through `LocalDensity`.
- Provides `LocalSoundEnabled` for click feedback.

## 3. Color roles

Light and dark Material 3 schemes are defined in `ui/theme/Color.kt`. The mint
brand roles are:

| Role | Light | Dark |
|------|-------|------|
| Primary | `#1E6A3C` | `#8BD5A2` |
| On primary | `#FFFFFF` | `#00391C` |
| Primary container | `#A6F2BE` | `#00522B` |
| On primary container | `#00210F` | `#A6F2BE` |

Additional Material 3 roles (secondary, tertiary, error, surface containers,
outline) are defined for both schemes.

Semantic extension colors:

| Token | Light | Dark |
|-------|-------|------|
| Success | `#1B7A3D` | `#7FDB9A` |
| Danger | `#B3261E` | `#FFFFB4AB` |
| Warning | `#8A5A00` | `#F2C166` |
| Info | `#2F5D8A` | `#A9C9EA` |
| Success soft | `#E3F4E8` | `#123324` |
| Danger soft | `#FBE6E3` | `#3B1512` |

Dynamic color replaces the Material scheme but does not override these semantic
colors.

## 4. Typography

- Poppins is bundled under `res/font/` in Medium and SemiBold.
- `TrackMintTypography` applies Poppins to all Material 3 typography roles.
- Weight mapping: SemiBold for display/headline/large titles, Medium for medium
  titles, labels, and default body text.
- The font is licensed under the SIL Open Font License and credited in About.

## 5. Shape and elevation

`TrackMintShapes`:

| Role | Radius |
|------|--------|
| extraSmall | 6 dp |
| small | 8 dp |
| medium | 10 dp |
| large | 12 dp |
| extraLarge | 16 dp |

Cards, sheets, dialogs, and navigation surfaces use zero shadow and zero tonal
elevation. Visual separation comes from surface colors and subtle borders.

## 6. Font-size control

- `SettingsScreen` shows a slider with value range `0.85f..1.30f` and 8 steps.
- The current value is displayed as a percentage.
- `SettingsRepositoryImpl` clamps stored values to the same range.
- `TrackMintTheme` applies it via `Density(density.density, fontScale)`.

## 7. Tap sound

- `rememberClickSound()` plays a soft click from `SoundFeedback`.
- It is used on navigation, rows, buttons, chips, and dialogs.
- `sound_enabled` defaults to `true` and is passed into `TrackMintTheme`.
- The settings toggle code remains commented out; sound is intentionally fixed on.

## 8. Persistence keys

| Key | Values | Default | Used by theme |
|-----|--------|---------|---------------|
| `theme_mode` | `SYSTEM` / `LIGHT` / `DARK` | `SYSTEM` | Yes |
| `use_dynamic_color` | Boolean | `false` | Yes, API 31+ |
| `font_scale` | Float | `1.0` | Yes |
| `sound_enabled` | Boolean | `true` | Yes, for click feedback |
| `accent_theme` | String | `mint` | No |
| `currency_code` | Currency code | `BDT` | Formatting, not colors |

## 9. Assets

- Adaptive launcher icon with legacy, round, foreground, background, and
  monochrome layers.
- In-app vector logo `ic_trackmint_logo.xml` used on Dashboard and About.
- Dynamic shortcut icon `ic_shortcut_new_record.xml`.
- No raster logo assets are used.

## 10. Not implemented

- Accent color picker
- High-contrast mode
- Splash-screen API customization beyond the default launcher theme
- v1 settings migration (`theme`, `fontSize`, `isFirstTime`, `appLock`)
