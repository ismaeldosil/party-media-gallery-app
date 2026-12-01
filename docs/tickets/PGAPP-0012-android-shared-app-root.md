---
type: Ticket Record
title: "PGAPP-0012: Android runs the shared app instead of a greeting"
description: "Android showed a template greeting while desktop and iOS each kept their own copy of the app root; the root now lives once in commonMain and all three call it."
tags: [ticket, app, android]
status: stable
ticket: PGAPP-0012
authors:
  - XYLent main session
date: 2026-12-01
summary: "Android showed a template greeting while desktop and iOS each kept their own copy of the app root. The root now lives once in commonMain and all three call it."
---

# PGAPP-0012 — Android runs the shared app instead of a greeting

## TL;DR

- **Before:** Android opened on "Hello, Android 34!" and the build version; the real app existed only on desktop and iOS.
- **Cause:** the app root (`PartyGalleryApp`, `SignUpFlowScreen`, `SimpleLoginScreen`) was copied into `desktopApp` and `iosMain`, and never into Android.
- **Now:** one root in `shared/src/commonMain/kotlin/com/partygallery/ui/PartyGalleryApp.kt`; Android, desktop and iOS only wrap it in `PartyGalleryTheme(darkTheme = true)`.

---

## Change

| File | Before | After |
|---|---|---|
| `shared/src/commonMain/.../ui/PartyGalleryApp.kt` | Did not exist | The app root, moved from `iosMain` without logic changes |
| `shared/src/iosMain/.../MainViewController.kt` | 476 lines, its own copy of the root | Entry point only |
| `desktopApp/.../desktop/Main.kt` | 475 lines, its own copy of the root | Entry point only |
| `androidApp/.../MainActivity.kt` | Greeting, version text and a plain `MaterialTheme` | Shared root inside the shared theme |

- The two removed copies differed only in visibility and fully qualified names (checked with `diff`).
- Only `PartyGalleryApp` is public; the screens and the `Screen` enum stay private to the file.

## Verification

| Check | Result |
|---|---|
| `:androidApp:assembleDebug`, `:desktopApp:compileKotlin`, `:shared:compileKotlinIosSimulatorArm64` | Verified, all pass |
| Emulator API 34: install and launch | Verified: dark sign-in screen, no crash in the crash log |
| `ktlintCheck`, `detekt`, `:androidApp:testDebugUnitTest`, `:shared:build`, `:desktopApp:jar`, `:shared:linkDebugFrameworkIosSimulatorArm64` | Verified, all pass with `:shared:compileIosMainKotlinMetadata` excluded (see below) |

## Still open

- **Pre-existing, macOS only:** `:shared:compileIosMainKotlinMetadata` crashes inside the Compose compiler (`NullPointerException` in `AnnotationUtils.kt:38`) on the composable call in `MainViewController.kt`. It fails the same way on `develop` before this change. CI runs `:shared:build` on Linux, where the task does not run.
- The Android status bar keeps the colour of `Theme.PartyGallery`, not the app's dark background.
- The shared `LoginScreen` is still unused; `SimpleLoginScreen` is the one every platform shows.

## What it means for you

- Change a screen once, in `commonMain`; every platform but web picks it up.
- To try it on Android: run `androidApp` from Android Studio, or `./gradlew :androidApp:installDebug`.
