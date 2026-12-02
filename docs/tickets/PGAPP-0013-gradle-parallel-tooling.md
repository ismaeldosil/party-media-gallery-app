---
type: Ticket Record
title: "PGAPP-0013: Keep the parallel IDE sync property"
description: "Android Studio added org.gradle.tooling.parallel to gradle.properties during sync; it is kept, with a comment saying it takes effect from Gradle 9.4."
tags: [ticket, app, build]
status: stable
ticket: PGAPP-0013
authors:
  - XYLent main session
date: 2026-12-02
summary: "Android Studio added org.gradle.tooling.parallel to gradle.properties during sync. It is kept, with a comment saying it takes effect from Gradle 9.4."
---

# PGAPP-0013 — Keep the parallel IDE sync property

## TL;DR

- **What:** `org.gradle.tooling.parallel=true` in `gradle.properties`, added by Android Studio 2026.2.3 on its first sync.
- **Effect today:** none. The wrapper is Gradle 8.12, which does not read it.
- **Effect later:** from Gradle 9.4, the IDE sync builds its models in parallel.

---

## Evidence

| Check | Result |
|---|---|
| The property in the Gradle 8.12 distribution | Not found in any jar of `gradle-8.12/lib` |
| The property in Android Studio 2026.2.3 | Found in its bundled Gradle API 9.6.0 and in the Android and Gradle plugins |

## Change

- `gradle.properties` keeps the line and gains a comment that says which Gradle version reads it.
- The file also gains the final newline it was missing.

## What it means for you

- Nothing changes with the current wrapper.
- When the wrapper moves to Gradle 9.4 or later, check that the IDE sync still succeeds.
