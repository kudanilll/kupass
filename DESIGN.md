# Kupass Design

The Kupass brand and how the Android app applies it. The source of truth for the brand is the Design System page of `Kupass.figcraft` (brand guidelines v1.0, 2026-12-05); the source of truth for the app is `core/designsystem` (`Color.kt`, `Type.kt`, `Theme.kt`, `MochiColors.kt`). When they disagree, fix whichever is stale in the same change, and record product decisions in [`docs/ai/prd.md`](docs/ai/prd.md) §8.

## Brand essence

Kupass is an offline, open-source password manager for Android. Its campaign line is "your vault never leaves your phone", and three principles follow from it:

1. Offline by design. Passwords stay on the phone, encrypted with the Android Keystore. No account, no sync server, no telemetry.
2. Open source. GPL-3.0. Anyone can read and build the code that guards their passwords.
3. Calm, plain words. Say what Kupass does and stop. No fear, no hype, no jargon a person has to look up.

## Logo

The only mark is the Kupass key (a bow with one eye, a shaft and two teeth) on a rounded badge.

| Rule         | Value                                                                                                               |
| ------------ | ------------------------------------------------------------------------------------------------------------------- |
| Construction | 16 × 16 grid of 6.5 units in a 104-unit badge; badge corner radius 29.25 (28.125% of the badge side)                |
| Clear space  | A quarter of the badge on every side                                                                                |
| Minimum size | 24 px on screen, 8 mm in print                                                                                      |
| Lockup       | Badge plus the lowercase wordmark `kupass` in Google Sans Flex Regular, tracking −5%                                |
| Versions     | Deep badge (default, on light grounds), Mint (on Deep or Green), Lime (campaigns on Night), Night (on Mint or Lime) |
| Never        | Rotate, stretch, recolor outside the palette, add shadows, outlines or glows                                        |

In the app the key is drawn by `drawable/ic_launcher_foreground.xml` (launcher, mint `#DFFBC0` on `ic_launcher_background` `#004D25`, with a monochrome layer for themed icons) and `drawable/splash_icon.xml` / `drawable-v31/splash_icon.xml` (splash, in the theme's primary color). The launcher tile stays Deep in light and dark: a launcher cannot follow the in-app dynamic color setting.

## Color

### Brand palette

Every brand color is a step along one green (OKLCH hue 118–154), with Lime as the single bright highlight.

| Name    | Hex       | OKLCH           | Role                                            | Share of a layout |
| ------- | --------- | --------------- | ----------------------------------------------- | ----------------- |
| Deep    | `#004D25` | 36.8% 0.095 153 | The brand color: wordmark, headlines, the badge | ~35%              |
| Night   | `#03200F` | 21.6% 0.049 154 | Darkest ground, type on Lime and Mint           | ~10%              |
| Green   | `#008C45` | 56.0% 0.148 152 | Accent fills and large type only                | ~6%               |
| Lime    | `#AFEC2C` | 87.0% 0.212 127 | Highlight; one lime moment per layout           | ~4%               |
| Mint    | `#DFFBC0` | 95.3% 0.082 129 | Light grounds, text on Deep and Night           | ~25%              |
| Surface | `#F7FAEE` | 98.0% 0.016 118 | Page background                                 | ~20%              |

### Measured pairs

WCAG 2.1 ratio and APCA lightness contrast (Lc). Text needs 4.5:1; type of 24 px and up (or 18.7 px bold) needs 3:1.

| Use              | Pairs                                                                                                                                                                                                             |
| ---------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Text of any size | Deep on Surface 9.51 (Lc 89), Deep on Mint 8.95, Deep on Lime 7.11, Night on Lime 12.20, Night on Mint 15.36, Mint on Deep 8.95, Lime on Deep 7.11, White on Deep 10.06, Mint on Night 15.36, Lime on Night 12.20 |
| Large type only  | Green on Surface 4.11 (Lc 66), White on Green 4.34 (Lc 75), Mint on Green 3.87 (Lc 66)                                                                                                                            |
| Avoid for text   | Night on Green 3.97 (Lc 33): passes 3:1 but reads muddy                                                                                                                                                           |

### App color roles

`core/designsystem/.../theme/Color.kt` holds the static Material 3 scheme: tonal-spot roles seeded from Deep `#004D25`, tertiary from Lime. Deep is kept exact as the light `primary` and the dark `primaryContainer`; Surface `#F7FAEE` is the light `background`/`surface`. Dynamic color stays the default on Android 12+ (Settings › dynamic colors); this scheme is the fallback and what users see with dynamic colors off.

| Role                                      | Light                  | Dark                   | Text pair contrast (light / dark) |
| ----------------------------------------- | ---------------------- | ---------------------- | --------------------------------- |
| primary / onPrimary                       | `#004D25` / `#FFFFFF`  | `#80D998` / `#00391A`  | 10.06 / 7.68                      |
| primaryContainer / onPrimaryContainer     | `#9CF6B2` / `#004D25`  | `#004D25` / `#9CF6B2`  | 7.78 / 7.78                       |
| secondaryContainer / onSecondaryContainer | `#B7CCB8` / `#0E1F12`  | `#506352` / `#D2E8D3`  | 10.09 / 5.00                      |
| tertiaryContainer / onTertiaryContainer   | `#D0ED97` / `#374E07`  | `#374E07` / `#D0ED97`  | 7.20 / 7.20                       |
| onSurface on cards                        | `#191D19` on `#F2F5EE` | `#E0E3DD` on `#1D211D` | 15.49 / 12.58                     |
| onSurfaceVariant on cards                 | `#404941` on `#F2F5EE` | `#C0C9BE` on `#1D211D` | 8.49 / 9.58                       |
| outline / outlineVariant                  | `#707A70` / `#C0C9BE`  | `#8A9389` / `#535C53`  | non-text                          |

How Kupass places surfaces (`Theme.kt`):

- Light: pages on `surfaceContainerHigh` (`#E6E9E3`); Mochi cards, the tab bar and bar buttons on `surfaceContainerLow` (`#F2F5EE`, mapped from `surfaceContainerLowest`), so cards stand out without glare.
- Dark: pages on `background` (`#101411`), cards on `surfaceContainer` (`#1D211D`), the tab bar on `surfaceContainerHigh` (`#272B27`).
- The tab indicator is `secondaryContainer`: tone 80 in light, tone 40 in dark, so it shows on its bar (1.55:1 and 2.22:1). The selected tab also shows a filled icon, so color is not the only cue.
- The static splash uses `surfaceContainerHigh` and `primary` (`values/colors.xml`, `values-night/colors.xml`); with dynamic colors it follows the wallpaper (`values-v31`, `values-v34`).

Rules for app code:

- Use theme roles (`MaterialTheme.colorScheme`, `MochiTheme.colors`), never hex literals in screens. Brand hexes belong only in `Color.kt` and the launcher/splash resources.
- Pair every fill with its `on` role. Measure any new pair against the background it actually renders on, in light and dark, before shipping.
- Green `#008C45` is not an app role; do not add it for small text.

## Typography

| Family           | Where                                                                                                          |
| ---------------- | -------------------------------------------------------------------------------------------------------------- |
| Google Sans Flex | Wordmark, campaign headlines and taglines, web body; in the app every body and label role                      |
| Heming           | Metadata and labels in campaigns (URLs, licenses, captions); in the app every display, headline and title role |

JetBrains Mono is retired. Heming's font file has no family name, so design tools may list it as Unnamed.

Campaign scale, px at 1920 wide:

| Role            | Family           | Size | Weight | Line height | Tracking |
| --------------- | ---------------- | ---- | ------ | ----------- | -------- |
| Wordmark        | Google Sans Flex | 200  | 400    | 100%        | −5%      |
| Poster headline | Google Sans Flex | 180  | 400    | 100%        | −4%      |
| Tagline         | Google Sans Flex | 40   | 300    | 118%        | −3%      |
| Web body        | Google Sans Flex | 16   | 400    | 155%        | −2.5%    |
| Metadata        | Heming           | 32   | 400    | 120%        | 0%       |

In the app (`Type.kt`, `MochiColors.kt`) the Material 3 baseline sizes stay; only the families change. Heming draws display, headline and title roles plus Mochi's `largeTitle` and `navTitle`; Google Sans Flex draws body and label roles plus Mochi's `body`, `subhead` and `footnote` (Heming is too wide for one-line row titles). Both ship as variable fonts at 400 and 700, with the weight set in the font-family XML (MIUI 14 otherwise falls back to its system font).

Writing rules: the wordmark is always lowercase; headlines are lowercase, or all caps on posters, never Title Case; everything else is sentence case. User-facing strings live in `values/strings.xml` and `values-in/strings.xml`.

## Graphic elements

Use one or two per layout, never all four.

- Dome: a radial glow from Deep through `#006B34`, Green, `#26A73E`, `#5DC736`, `#8CE030`, Lime, `#CBF57A` into Mint, fading out. It rises from an edge or under the phone, never behind body text.
- Grain: a film-grain texture at 20% opacity over campaign layouts.
- Type blocks: a short line set in stacked bars, each a palette color, each shifted a little; every bar uses a pair from the text table above.
- The app: real screens on a tilted phone with one soft shadow tinted Deep (x −24, y 40, blur 70, 25%). Never mock data that looks like real passwords.

These are campaign elements. The app UI stays flat: no gradients or grain in screens.

## Applications

The launch pieces on the Banner Design page are the templates: the Stay/Secure poster (1024 × 1536), the type-block poster (1024 × 1536) and the GitHub banner (1920 × 1080).
