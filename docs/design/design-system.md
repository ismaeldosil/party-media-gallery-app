---
type: Guide
title: "Party Gallery design system"
description: "Colours, typography, spacing, shapes and components as the code defines them, how the theme is applied, and where the old spec differs."
tags: [design, design-system, theme, compose, colors, typography]
status: draft
sources:
  - id: theme-code
    resource: "shared/src/commonMain/kotlin/com/partygallery/ui/theme/"
    title: "Color.kt, Theme.kt, Typography.kt, Spacing.kt, Shape.kt"
  - id: components-code
    resource: "shared/src/commonMain/kotlin/com/partygallery/ui/components/"
    title: "Shared Compose components"
  - id: design-system-v2
    resource: "party-media-gallery-docs/design/DESIGN_SYSTEM.md"
    title: "Material 3 Theme - Party Gallery Design System v2.0 (private docs repository)"
---
# Party Gallery design system

## TL;DR

- **The code is the source of truth.** Every value here was read from `shared/.../ui/theme/`; the old spec differs in many places (see the last section).
- **Use `Theme.colors`, `Theme.typography`, `Theme.shapes`, `Theme.spacing`.** The theme is a custom one, not `MaterialTheme`.
- **Dark mode first.** Desktop and iOS force the dark theme; amber `#F59E0B` is the one accent.

---

## Where the design system lives

All paths are under `shared/src/commonMain/kotlin/com/partygallery/ui/`.

| File | What it defines |
|---|---|
| [`theme/Color.kt`](../../shared/src/commonMain/kotlin/com/partygallery/ui/theme/Color.kt) | `PartyGalleryColors`: raw palette |
| [`theme/Theme.kt`](../../shared/src/commonMain/kotlin/com/partygallery/ui/theme/Theme.kt) | Dark and light schemes, `PartyGalleryTheme`, `Theme` accessor |
| [`theme/Typography.kt`](../../shared/src/commonMain/kotlin/com/partygallery/ui/theme/Typography.kt) | `PartyGalleryTypography`: 15 scale styles plus 6 app styles |
| [`theme/Spacing.kt`](../../shared/src/commonMain/kotlin/com/partygallery/ui/theme/Spacing.kt) | `PartyGallerySpacing`: scale plus component spacing |
| [`theme/Shape.kt`](../../shared/src/commonMain/kotlin/com/partygallery/ui/theme/Shape.kt) | `PartyGalleryShapes`: radii plus named shapes |
| [`components/`](../../shared/src/commonMain/kotlin/com/partygallery/ui/components/) | Buttons, cards, inputs, tabs, avatars, tags, badges, bottom bar |

The brand behind these choices is in [brand identity](brand-identity.md).

## How the theme is applied

```mermaid
flowchart TD
  C[Color.kt: PartyGalleryColors] --> S[Theme.kt: DarkColorScheme / LightColorScheme]
  T[Typography.kt] --> P
  SP[Spacing.kt] --> P
  SH[Shape.kt] --> P
  S --> P[PartyGalleryTheme: CompositionLocalProvider]
  P --> A[Theme.colors / typography / shapes / spacing]
  A --> UI[Components and screens]
```

- `PartyGalleryTheme(darkTheme = isSystemInDarkTheme())` provides four composition locals.
- Inside it, read values through the `Theme` object, for example `Theme.colors.primary`.
- **Desktop** (`desktopApp/.../Main.kt`) and **iOS** (`shared/src/iosMain/.../MainViewController.kt`) call it with `darkTheme = true`.
- **Android** is different (To verify): `androidApp/.../MainActivity.kt` declares its own `PartyGalleryTheme` that wraps a plain `MaterialTheme`, and does not use the shared theme.
- Components use Material 3 widgets such as `Text` and `Icon`, but `MaterialTheme` is not configured with these colours.
- Usage example: the KDoc of the `Theme` object in `Theme.kt`.

---

## Colours

### Scheme roles (`Theme.colors`)

| Role | Dark | Light | Use |
|---|---|---|---|
| `primary` | `#F59E0B` | `#F59E0B` | Main actions, accents (Amber 500) |
| `secondary` | `#FBBF24` | `#FBBF24` | Secondary actions, badges (Amber 400) |
| `tertiary` | `#FCD34D` | `#FCD34D` | Tertiary accent (Amber 300) |
| `onPrimary` | `#1F1F1F` | `#1F1F1F` | Text on amber |
| `background` | `#0A0A0A` | `#FAFAFA` | App background |
| `surface` | `#141414` | `#FFFFFF` | Base containers |
| `surfaceVariant` | `#1E1E1E` | `#F5F5F5` | Cards, sheets, inputs |
| `surfaceContainer` | `#262626` | `#EEEEEE` | Containers, dialogs |
| `surfaceContainerHigh` | `#2E2E2E` | `#F5F5F5` | Elevated elements |
| `onBackground` | `#FFFFFF` | `#1F1F1F` | Primary text |
| `onBackgroundVariant` | `#B3FFFFFF` (70% white) | `#B31F1F1F` (70%) | Secondary text |
| `onBackgroundDisabled` | `#66FFFFFF` (40% white) | `#661F1F1F` (40%) | Placeholders, disabled |
| `border` | `#2E2E2E` | `#E5E5E5` | Borders |
| `divider` | `#33FFFFFF` (20% white) | `#1F000000` (12% black) | Dividers |
| `scrim` | `#CC000000` (80% black) | `#66000000` (40% black) | Modal overlay |

Hex values with 8 digits are `AARRGGBB`, as written in `Color.kt`.

### Semantic colours (same in both themes)

| Role | Value | Use |
|---|---|---|
| `error` | `#EF4444` | Errors, destructive actions, live indicator |
| `errorVariant` | `#DC2626` | Darker error |
| `success` | `#22C55E` | Confirmations, uploads complete |
| `warning` | `#F59E0B` | Attention needed (same as primary, on purpose) |
| `info` | `#3B82F6` | Neutral information |

### Mood colours

Defined in `Color.kt`, mapped in `components/MoodTag.kt` (`MoodColors`). Tags draw the colour at 20% alpha as background, full colour as text.

| Mood | Colour | Emoji shown by `MoodTag` |
|---|---|---|
| HYPE | `#FF6B35` orange | fire |
| CHILL | `#8B5CF6` purple | water wave |
| WILD | `#EC4899` pink | party popper |
| ROMANTIC | `#F43F5E` rose | two hearts |
| CRAZY | `#06B6D4` cyan | zany face |
| ELEGANT | `#F59E0B` amber | sparkles |

**To verify:** `domain/model/MediaContent.kt` (`PartyMood.emoji`) uses other emojis for CHILL, WILD, ROMANTIC and CRAZY. Two sources disagree inside the code.

### Gradients in code

| Name | Colours | File |
|---|---|---|
| `AvatarGradients.amberBorder` | `#F59E0B` to `#FCD34D` to `#FB923C` | `components/Avatar.kt` |
| `AvatarGradients.liveBorder` | `#EF4444` to `#EC4899` | `components/Avatar.kt` |
| `MediaCardGradients.darkFadeBottom` | transparent to 60% black to 94% black | `components/MediaCard.kt` |
| `MediaCardGradients.darkFadeTop` | the same, reversed | `components/MediaCard.kt` |
| `MediaCardGradients.scrim` | transparent to 80% black | `components/MediaCard.kt` |

---

## Typography

- **Font family:** none is set, so each platform uses its **default sans-serif**. No font files are bundled.
- Sizes in `sp`; weights: Normal 400, Medium 500, SemiBold 600, Bold 700.

| Style | Size / line height | Weight | Letter spacing |
|---|---|---|---|
| `displayLarge` | 57 / 64 | Bold | -0.25 |
| `displayMedium` | 45 / 52 | Bold | 0 |
| `displaySmall` | 36 / 44 | Bold | 0 |
| `headlineLarge` | 32 / 40 | SemiBold | 0 |
| `headlineMedium` | 28 / 36 | SemiBold | 0 |
| `headlineSmall` | 24 / 32 | SemiBold | 0 |
| `titleLarge` | 22 / 28 | SemiBold | 0 |
| `titleMedium` | 16 / 24 | Medium | 0.15 |
| `titleSmall` | 14 / 20 | Medium | 0.1 |
| `bodyLarge` | 16 / 24 | Normal | 0.5 |
| `bodyMedium` | 14 / 20 | Normal | 0.25 |
| `bodySmall` | 12 / 16 | Normal | 0.4 |
| `labelLarge` | 14 / 20 | Medium | 0.1 |
| `labelMedium` | 12 / 16 | Medium | 0.5 |
| `labelSmall` | 11 / 16 | Medium | 0.5 |

App-specific styles:

| Style | Size / line height | Weight | Use |
|---|---|---|---|
| `username` | 16 / 20 | Bold | User names |
| `partyTitle` | 20 / 26 | Bold | Party titles |
| `caption` | 14 / 20 | Normal | Media captions |
| `timestamp` | 12 / 16 | Normal | Times |
| `counter` | 14 / 18 | SemiBold | Likes, views |
| `chatMessage` | 15 / 22 | Normal | Chat text |

---

## Spacing

`Spacing.kt` says the grid is **8dp**, with 4dp and 12dp steps.

| Token | Value | Token | Value |
|---|---|---|---|
| `none` | 0dp | `xl` | 24dp |
| `xxs` | 4dp | `xxl` | 32dp |
| `xs` | 8dp | `xxxl` | 40dp |
| `sm` | 12dp | `section` | 48dp |
| `md` | 16dp | `sectionLarge` | 64dp |
| `lg` | 20dp | | |

Component spacing:

| Token | Value | Token | Value |
|---|---|---|---|
| `screenHorizontal`, `screenVertical` | 16dp | `chipPaddingHorizontal` / `Vertical` | 12dp / 6dp |
| `cardPadding`, `listItemPadding` | 16dp | `inputPadding` | 16dp |
| `listItemSpacing` | 8dp | `dialogPadding`, `bottomSheetPadding` | 24dp |
| `buttonPaddingHorizontal` / `Vertical` | 24dp / 12dp | `navBarHeight` | 80dp |
| `iconButtonPadding` | 12dp | `appBarHeight` / `tabBarHeight` | 64dp / 48dp |
| `gridSpacing` / `gallerySpacing` | 2dp / 4dp | `storySpacing` / `feedItemSpacing` | 12dp / 16dp |

---

## Shapes

| Token | Radius | Token | Radius |
|---|---|---|---|
| `extraSmall` | 4dp | `chip`, `moodBadge` | 8dp |
| `small` | 8dp | `mediaCard`, `button`, `inputField` | 12dp |
| `medium` | 12dp | `fab` | 16dp |
| `large` | 16dp | `dialog` | 20dp |
| `extraLarge` | 20dp | `bottomSheet` | 20dp top corners only |
| `full`, `avatar`, `story`, `navBarIndicator` | 50% (circle or pill) | `searchBar` | 24dp |
| `tabIndicator` | 4dp top corners only | | |

---

## Components

All in `shared/src/commonMain/kotlin/com/partygallery/ui/components/`.

| Component | File | Key styling |
|---|---|---|
| `PartyButton` | `PartyButton.kt` | Variants PRIMARY (solid amber, `onPrimary` text), SECONDARY (transparent, amber text), GHOST, DESTRUCTIVE (error, white text). Shape `button` 12dp. Disabled at 50% alpha |
| `PartyCard` | `PartyCard.kt` | Elevation FLAT/LOW/MEDIUM/HIGH maps to background/surfaceVariant/surfaceContainer/surfaceContainerHigh. 16dp padding, optional 1dp `border` |
| `MediaCard`, `FeaturedMediaCard`, `MediaCardWithInfo`, `CompactMediaCard` | `PartyCard.kt`, `MediaCard.kt` | Shape `mediaCard` 12dp, default ratio 16:10, dark fade overlay, `counter` style for likes |
| `PartyTextField`, `PartySearchField` | `PartyTextField.kt` | `surfaceVariant` fill; 1dp border: `border`, `primary` on focus, `error` on error; amber cursor; search uses `searchBar` 24dp |
| `PillTabs`, `ScrollablePillTabs`, `IconPillTabs` | `PillTabs.kt` | Selected: `surfaceVariant`, `onBackground`. Unselected: transparent, 1dp `border`. 20dp radius, `labelMedium` |
| `Avatar`, `AvatarWithInitials`, `StoryAvatar`, `AvatarGroup` | `Avatar.kt` | Sizes XS 24, SMALL 32, MEDIUM 40, LARGE 56, XL 80, XXL 120dp; amber or live gradient border |
| `MoodTag`, `MoodTagWithCount`, `SelectableMoodTag` | `MoodTag.kt` | Mood colour at 20% background, `moodBadge` 8dp, `labelSmall` |
| `LiveBadge`, `LiveIndicator`, `LiveBadgeWithCount`, `RecordingIndicator` | `LiveBadge.kt` | `error` red; 8dp dot pulsing alpha 1 to 0.5 every 800ms |
| `BottomNavBar` | `BottomNavBar.kt` | 4 items: Home, Favorites, Studio, Profile. Amber selected, 70% white unselected, 200ms colour fade, 24dp icons, `labelSmall` |

Icons: Material Icons, **filled when selected, outlined when not**.

### Code observations (To verify)

- `PartyButton` computes a border colour for SECONDARY but never draws it, so the secondary button has **no visible border**.
- `PillTabs.kt` uses a literal `RoundedCornerShape(20.dp)`; no shape token has that value.
- `BottomNavBar.kt` uses `PartyGalleryColors` directly (dark background and text), so it ignores the light theme.
- `PartySearchField` shows a magnifier emoji as a placeholder icon, not a real icon.

---

## Accessibility targets

From the old spec; not yet checked against the running app (To verify).

- **Contrast:** WCAG AA at least: 4.5:1 for body text, 3:1 for large text and UI elements.
- **Touch targets:** minimum 44x44dp, recommended 48x48dp, 8dp between targets.
- **Motion:** respect reduced-motion settings, 400ms maximum, no flashing content.

---

## Differences from the old design spec

The old spec is `DESIGN_SYSTEM.md` and `BRAND_IDENTITY.md` v2.0 in the private docs repository.
Its `design-tokens.json` (v1.0.0) is older still: violet `#8B5CF6` and pink `#EC4899` brand, `#0F0F23` background. **The code is the source of truth**; that file is not copied here.

| Item | Spec value | Code value | File |
|---|---|---|---|
| Theme mechanism | `MaterialTheme` with `darkColorScheme` | Custom composition locals, `Theme` accessor | `Theme.kt` |
| Default theme | Dark always (`darkTheme = true`) | System setting; desktop and iOS pass `true` | `Theme.kt` |
| `tertiary` | `#FB923C` | `#FCD34D` | `Color.kt` |
| `onPrimary` | `#000000` (light: `#FFFFFF`) | `#1F1F1F` in both | `Color.kt` |
| `primaryContainer` | `#422006` | Not defined | `Color.kt` |
| `surfaceContainer` | `#252525` | `#262626` | `Color.kt` |
| Secondary text | `#A1A1AA` | `#B3FFFFFF` (70% white) | `Color.kt` |
| Muted text | `#71717A` | `#66FFFFFF` (40% white) | `Color.kt` |
| Outline / border | `#3F3F46` | `#2E2E2E` | `Color.kt` |
| Outline variant / divider | `#27272A` | `#33FFFFFF` (20% white) | `Color.kt` |
| `warning` | `#FBBF24` | `#F59E0B` | `Color.kt` |
| Light `primary` | `#D97706` | `#F59E0B` | `Theme.kt` |
| Light surface variant, text, outline | `#F4F4F5`, `#18181B`, `#E4E4E7` | `#F5F5F5`, `#1F1F1F`, `#E5E5E5` | `Color.kt` |
| Light error, success, info | `#DC2626`, `#16A34A`, `#2563EB` | Same as dark: `#EF4444`, `#22C55E`, `#3B82F6` | `Theme.kt` |
| Mood HYPE, CHILL, WILD | `#EF4444`, `#3B82F6`, `#F59E0B` | `#FF6B35`, `#8B5CF6`, `#EC4899` | `Color.kt` |
| Mood ROMANTIC, CRAZY, ELEGANT | `#EC4899`, `#8B5CF6`, `#71717A` | `#F43F5E`, `#06B6D4`, `#F59E0B` | `Color.kt` |
| Avatar gradient | `#F59E0B`, `#FB923C`, `#F97316` | `#F59E0B`, `#FCD34D`, `#FB923C` | `Avatar.kt` |
| Dark fade overlay | `#0A0A0A` at 60% and 95% | Black at 60% and 94% | `MediaCard.kt` |
| Primary button fill | Amber gradient `#F59E0B` to `#D97706` | Solid `primary` | `PartyButton.kt` |
| Card glow (hover) | Radial amber 15% | Not implemented | - |
| Font | Inter; Space Grotesk for display | Platform default; no font family set | `Typography.kt` |
| Display L / M / S | 48/56, 36/44, 30/38 (600) | 57/64, 45/52, 36/44 (Bold) | `Typography.kt` |
| Headline L / M / S | 24/32 (700), 20/28, 18/26 | 32/40, 28/36, 24/32 (all SemiBold) | `Typography.kt` |
| Title L / M / S | 18/26, 16/24, 14/20, all 600 | 22/28 SemiBold, 16/24 Medium, 14/20 Medium | `Typography.kt` |
| Spacing names | `xxs` 2, `xs` 4, `sm` 8, `md` 12, `lg` 16, `xl` 20, `2xl` 24, `3xl` 32, `4xl` 48 | `xxs` 4, `xs` 8, `sm` 12, `md` 16, `lg` 20, `xl` 24, `xxl` 32, `xxxl` 40, `section` 48 | `Spacing.kt` |
| Base grid | 4px | 8dp | `Spacing.kt` |
| Card radius | 16dp (`lg`) | 12dp (`mediaCard`) | `Shape.kt` |
| Bottom sheet radius | 24dp | 20dp, top only | `Shape.kt` |
| Full radius | 9999 | 50% | `Shape.kt` |
| Pill tab border | `#3F3F46` | `border` `#2E2E2E` | `PillTabs.kt` |
| Text input | No border; `#141414` fill, `#1E1E1E` on focus; 12/16 padding | 1dp border; `surfaceVariant` fill; 16dp padding | `PartyTextField.kt` |
| Placeholder | `#71717A` | `onBackgroundDisabled` (40% white) | `PartyTextField.kt` |
| Bottom nav items | 5: Home, Search, Create, Chat, Profile | 4: Home, Favorites, Studio, Profile | `BottomNavBar.kt` |
| Bottom nav height, label, indicator | 56dp, 12px, `#1E1E1E` pill | `navBarHeight` 80dp token, `labelSmall` 11sp, no pill | `BottomNavBar.kt`, `Spacing.kt` |
| Avatar sizes | 24, 32, 40, 48, 64 | 24, 32, 40, 56, 80, 120 | `Avatar.kt` |
| Avatar border | 2px plus 2px gap | 1 to 4dp by size, no gap | `Avatar.kt` |
| Party status colours | PLANNED `#71717A`, LIVE `#EF4444`, ENDED `#F59E0B`, CANCELLED `#3F3F46` | Only LIVE is drawn (`error`); status is a plain string in `PartyEventDto.kt` | `LiveBadge.kt` |
| Icon set | Phosphor (recommended) or Material Symbols | Material Icons | `BottomNavBar.kt` |

---

## What it means for you

- Building UI? Read values from **`Theme.colors`, `Theme.typography`, `Theme.shapes`, `Theme.spacing`**; never write a hex or dp literal.
- Need a value that does not exist? **Add a token in `ui/theme/` first**, then update this page.
- Changing the theme? Update the tables here and the differences table in the same change.
- Wiring Android? Its entry point does not use the shared theme yet (To verify above).
