---
type: Ticket Record
title: "PGAPP-0008: Stop tracking generated and machine-specific files"
description: "The repository tracked 148 Gradle cache files, two Xcode user-state files and local.properties, so every build left the working tree dirty."
tags: [ticket, app]
status: stable
ticket: PGAPP-0008
loop: LOOP-2026-12-01-020036-6fce1d
authors:
  - XYLent main session
date: 2026-11-30
summary: "The repository tracked 148 Gradle cache files, two Xcode user-state files and local.properties, so every build left the working tree dirty. They are removed from the index and local.properties and xcuserdata are ignored. The files stay on disk."
---

# PGAPP-0008 — Stop tracking generated and machine-specific files

## Change

Removed from the index, not from disk:

- `.gradle/` and `buildSrc/.gradle/` (already in `.gitignore`, committed before the rule existed)
- `iosApp/**/xcuserdata/`
- `local.properties`, which holds the Android SDK path of one machine

`.gitignore` gains `local.properties` and `xcuserdata/`. `kotlin-js-store/yarn.lock` stays tracked;
it is the lock file of the web target.

## Effect on existing checkouts

Pulling this change deletes `local.properties` from the checkout. Android Studio recreates it. From
the command line set `ANDROID_HOME` or write `sdk.dir` again.

## Still open

The build rewrites `webApp/src/jsMain/resources/version.js`, which is tracked.
