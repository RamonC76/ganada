# CorMen Data — App Brand Guide (Android)

Scope: **logo, colors and typography only**. The general corporate identity (flyers, business cards, social media pieces, layouts) is intentionally NOT included. If the app's visual proposal changes, only the tokens below need to change.

CorMen Data is a Software · AI · Data consultancy in Mexico. Never use the old name "Trewik".

## Logo
Chip icon: rounded square with a teal border, an inner square with a teal border and a **coral** center, and four white pins (top, bottom, left, right). Next to it: **CorMen** (Sora Bold) with **DATA** (Inter SemiBold, uppercase, letter-spacing ~3.5px, teal).
- Dark backgrounds: `logo/logo-horizontal-dark.svg`. Light backgrounds: `logo/logo-horizontal-light.svg`. Icon only: `logo/icon.svg`.
- Do not distort, recolor the coral center, or use the dark logo on light backgrounds (or the reverse). Clear space: at least the width of one pin.
- Launcher icon: adaptive icon (`res/mipmap-anydpi-v26/ic_launcher*.xml`) with a monochrome layer for Android 13 themed icons; legacy PNGs for older versions; `store/ic_launcher_playstore.png` (512×512) for Google Play.

## Colors (tokens in `res/values/colors.xml`)
| Token | Hex | Use |
|---|---|---|
| cormen_navy | #1e2a5e | Gradient start, outlines on dark |
| cormen_navy_deep | #10132e | Gradient end, dark background, ink on light |
| cormen_chip | #161f49 | Cards/surfaces on dark, logo chip fill |
| cormen_teal | #00d9c0 | Primary accent on dark |
| cormen_teal_bright | #3aeed4 | Text/tagline on dark |
| cormen_teal_on_light | #00a896 | Primary on light (text, icons, links) |
| cormen_coral | #ff6b4a | Secondary accent, attention |
| cormen_coral_on_light | #e85c3a | Icons/bullets on light (never small text) |
| cormen_surface | #f4f6fb | Light background / cards |
| cormen_border / _strong | #e4e7f1 / #d8dcea | Borders on light |
| cormen_text_secondary / tertiary | #4a4f66 / #8a8fa3 | Secondary text on light |

Dark standard background: `linear-gradient(135deg, #1e2a5e → #10132e)`. Contrast: 4.5:1 minimum for text. Never convey state with color alone.

## Typography
- **Sora** (SemiBold/Bold/ExtraBold): headings, brand name, card titles.
- **Inter** (Regular/Medium/SemiBold/Bold): body, labels, buttons.
- Fonts are **bundled** in `res/font/` (not downloadable fonts): the Google Fonts provider needs Google Play Services, which Huawei devices lack.

## UI patterns
- Light content area with dark navy header or hero; cards ~18dp radius.
- Primary action: teal. Attention/destructive: coral.
- Tablet and phone layouts; touch targets ≥ 48dp.
