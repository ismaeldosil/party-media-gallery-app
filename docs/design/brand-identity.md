---
type: Guide
title: "Party Gallery brand identity"
description: "Who Party Gallery sounds and looks like: personality, voice, logo, illustration, photography, motion and where brand assets live."
tags: [design, brand, logo, assets, voice]
status: draft
sources:
  - id: brand-identity-v2
    resource: "party-media-gallery-docs/BRAND_IDENTITY.md"
    title: "Party Gallery Brand Identity v2.0 (private docs repository)"
  - id: visual-assets-v1
    resource: "party-media-gallery-docs/VISUAL_ASSETS.md"
    title: "Party Gallery Visual Assets Specification v1.0 (private docs repository)"
---
# Party Gallery brand identity

## TL;DR

- **Dark mode first, amber accents.** Photos and videos are the hero; the UI stays dark and calm around them.
- **Voice is friendly and celebratory.** Casual party language, light humour, never formal, never sarcastic.
- **Most brand assets do not exist yet.** No logo files, illustrations or animations are in this repository today.

---

## The brand in one table

| Item | Value |
|---|---|
| Product name | **Party Gallery** |
| Tagline | "Capture the moment. Share the vibe." |
| Category | Social event media sharing app |
| Design philosophy | **Dark mode first**, immersive and visual |
| Accent | **Amber** (`#F59E0B`), warm and energetic |

Exact colours, type and spacing live in the [design system](design-system.md); the code is the source of truth.

## Why dark mode first

- **Content is the hero:** photos and videos stand out on a near-black background.
- **Less eye strain:** the app is used at night, at parties, in low light.
- **Premium feel:** modern and sophisticated, without being exclusive.
- **Engagement in view:** likes, comments and live status stay visible.

## How we stand apart

| Point | Versus the benchmark (Partiful, Hobnob, Posh, Luma, BeReal, Dispo) |
|---|---|
| **Dark immersive UI** | Like Posh, but more approachable |
| **Media-first cards** | Large images lead every card |
| **Amber accents** | Warm and energetic, never cold |
| **Real-time gallery** | A shared album that fills up during the event |

## Brand personality

| Attribute | Meaning | How it shows in the product |
|---|---|---|
| **Vibrant** | Energetic, full of life | Warm amber accents, large images |
| **Inclusive** | For everyone, not exclusive | Accessible UI, comfortable dark mode |
| **Spontaneous** | Captures real moments | Fast UX, no friction |
| **Social** | Connects people | Visible engagement metrics |
| **Memorable** | Keeps the memories | Organised galleries, highlights |

## Brand voice

- **Tone:** friendly and enthusiastic, never formal. **Humour:** light and celebratory, never sarcastic.
- **Language:** casual, uses party-culture expressions.
- **Examples:** "Your party pics are waiting!" · "The vibes were immaculate" · "Everyone's uploading - join the fun!"

---

## Logo

### Concept

- **The capture:** a camera and gallery shape.
- **The celebration:** confetti and party elements.

| Mark | Description |
|---|---|
| Primary logo | Icon plus "Party Gallery" wordmark, tagline underneath |
| Icon | Rounded square (camera, gallery), grid inside, party-popper accent on top |
| App icon | Rounded square at **20% corner radius**, shutter or grid pattern, confetti spark top left, full gradient background |

**Colour note (To verify):** the visual-assets spec fills the logo with "Electric Violet to Party Pink".
That gradient comes from the earlier violet and pink palette, which brand identity v2.0 replaced with amber.
Decide the logo colours against the amber brand before any logo is drawn.

### Logo variants

| Variant | File name | Use |
|---|---|---|
| Full colour, horizontal | `logo-full-color.svg` | Primary, light backgrounds |
| Full colour, stacked | `logo-stacked.svg` | Square formats |
| Gradient | `logo-gradient.svg` | Hero sections, marketing |
| White | `logo-white.svg` | Dark backgrounds, photos |
| Black | `logo-black.svg` | Print, documents |
| Icon only, colour | `icon-color.svg` | Favicons, small spaces |
| Icon only, white | `icon-white.svg` | Dark UI elements |

Status: **Not started.** None of these files exist in this repository.

### App icon sizes

| Platform | Sizes and rules |
|---|---|
| iOS | 1024x1024 (App Store), 180x180 (@3x), 120x120 (@2x), 60x60 (@1x). No transparency; the system rounds corners |
| Android adaptive | Foreground 108dp with a 66dp safe zone; solid gradient or colour background; 512x512 for Play Store; mdpi to xxxhdpi |
| Web | `favicon.ico` (16, 32, 48), `favicon-192.png`, `favicon-512.png`, `apple-touch-icon.png` (180x180) |

Today `iosApp/.../AppIcon.appiconset/` holds only `Contents.json`, and Android has no launcher icon resources.

---

## Illustration

- **Style:** flat design with personality.
- **Proportions:** slightly large heads, stylised bodies.
- **Colours:** the brand palette only.
- **No outlines:** solid shapes with soft shadows.
- **Expressions:** happy, celebratory, inclusive.

| Scene | Where it is used | Key elements |
|---|---|---|
| Welcome Party | Onboarding intro | Group celebrating, confetti |
| Empty Gallery | No photos yet | Camera going from sad to happy |
| Upload Success | Photo uploaded | Confetti burst, check mark |
| Party Live | Event in progress | Pulsing elements, people dancing |
| First Photo | Nudge to upload | Person with phone, spotlight |
| No Events | Empty events list | Calendar wearing a party hat |

Feature icons, one illustration each: **Create party, Upload media, Browse gallery, Live party, Chat, Profile.**

---

## Photography

| Attribute | Guideline |
|---|---|
| Mood | Energetic, authentic, joyful |
| Lighting | Low light is fine (party settings) |
| Subjects | Groups, candid moments, celebrations |
| Colour | Vibrant; neon and party lights welcome |
| Composition | Dynamic, not overly posed |

Do:

- Real moments of connection.
- Diverse groups of people.
- Many party types: house party, club, birthday, wedding.
- Phones used in a natural way, and authentic expressions.

Don't:

- Corporate or sterile party photos, or obviously staged ones.
- Events that look exclusive or VIP-only.
- Photos without diversity.
- Over-polished or heavily filtered images.

Stock sources: **Unsplash** ("party", "celebration", "friends gathering") and **Pexels** ("nightlife", "birthday party", "social event").

---

## Motion

1. **Quick and responsive:** the UI should feel instant.
2. **Natural:** ease-out for entrances.
3. **Subtle:** animations never get in the way.
4. **Dark-friendly:** no white flashes.

### Animations to produce (Lottie)

| Animation | Trigger | Duration | Loops |
|---|---|---|---|
| Confetti Burst | Upload success, RSVP confirmed | 1.5 s | No |
| Party Popper | Party created | 1 s | No |
| Loading Dots | Data loading | 1 s | Yes |
| Heart Pop | Like or reaction | 0.5 s | No |
| Camera Flash | Photo captured | 0.3 s | No |
| Pulse Ring | Live indicator | 2 s | Yes |
| Shimmer | Skeleton loading | 1.5 s | Yes |
| Check Success | Generic success | 0.5 s | No |

Status: **Not started.** No Lottie files yet; the live dot already pulses in code ([components](design-system.md#components)).

### Micro-interactions

| Interaction | Animation |
|---|---|
| Button press | Scale down to 0.98, spring back |
| Card tap | Scale up to 1.02 |
| Pull to refresh | Custom party animation |
| Tab switch | Cross-fade with slide |
| Modal open | Scale from 0.9 plus fade |
| Toast | Slide from top plus fade |

---

## Marketing assets

**App Store screenshots** (iPhone 6.7 inch, 1290x2796), in order:

1. **Hero shot:** a party in action with the app on top.
2. **Create party:** the creation flow.
3. **Live gallery:** the real-time photo stream.
4. **Mood tags:** organising by vibe.
5. **Social features:** chat and reactions.
6. **Dark mode:** the dark theme on show.

Rules: device frames optional, brand-colour gradient backgrounds, large readable text, the real app UI (not mockups), diverse people.

| Format | Size | Templates |
|---|---|---|
| Instagram post | 1080x1080 | Announcement, feature highlight, user testimonial, party tips |
| Instagram story | 1080x1920 | New feature, poll or question, behind the scenes, user content reshare |
| X header | 1500x500 | Brand header with tagline, campaign headers |

---

## Where brand assets live

Planned folder layout:

```mermaid
flowchart LR
  A[assets] --> L[logo: 7 SVG variants]
  A --> I[app-icons: ios, android, web]
  A --> IL[illustrations: onboarding, empty-states, features]
  A --> P[photography: stock-approved]
  A --> AN[animations: lottie]
  A --> M[marketing: app-store, social, press-kit]
  A --> U[ui-components: badges, icons, patterns]
```

Status: **Not started.** No `assets/` folder yet; platform icons go where each platform expects them (iOS: `AppIcon.appiconset`).

## Asset checklist

| Priority | Asset | Status |
|---|---|---|
| 1 (launch) | App icon for iOS, Android and web | Not started |
| 1 (launch) | Primary logo, colour and white | Not started |
| 1 (launch) | 3 onboarding and 5 empty-state illustrations | Not started |
| 1 (launch) | Loading and success animations (Lottie) | Not started |
| 1 (launch) | Mood tag badges | Done, in code (`MoodTag.kt`) |
| 1 (launch) | Party status indicators | In progress: live badge in code; other states not drawn |
| 2 (after launch) | Full logo suite, App Store screenshots, social templates, press kit, more Lottie, marketing illustrations | Not started |
| 3 (growth) | Video content, animated logo, seasonal variants, partnership templates, merchandise | Not started |

---

## What it means for you

- Writing UI copy? Use the **friendly, celebratory voice** and the examples above.
- Need a colour, font size or radius? Take it from the [design system](design-system.md), never from this page.
- Making the logo or icons? **Settle the logo colours against amber first** (To verify above), then follow the sizes here.
