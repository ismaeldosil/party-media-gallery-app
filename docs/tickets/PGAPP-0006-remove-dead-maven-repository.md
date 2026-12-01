---
type: Ticket Record
title: "PGAPP-0006: Remove the Maven repository that no longer exists"
description: "The build listed the Compose dev Maven repository on maven.pkg.jetbrains.space first, and that host no longer resolves."
tags: [ticket, app]
status: stable
ticket: PGAPP-0006
loop: LOOP-2026-12-01-020036-6fce1d
authors:
  - XYLent main session
date: 2026-11-30
summary: "The build listed the Compose dev Maven repository on maven.pkg.jetbrains.space first, and that host no longer resolves. Any artifact missing from the local Gradle cache failed to resolve, which stopped allTests. The three entries are removed; every artifact comes from Google Maven or Maven Central."
---

# PGAPP-0006 — Remove the Maven repository that no longer exists

## Problem

`settings.gradle.kts` (plugin and dependency repositories) and `build.gradle.kts` listed
`https://maven.pkg.jetbrains.space/public/p/compose/dev` before Google and Maven Central. The host
does not resolve. Gradle treats an unreachable repository as an error, not as "not found", so
`./gradlew allTests` failed on `runtime-js-1.5.11.klib`. Machines with a full cache did not see it.

## Change

The three entries are removed. No version changed.

## Verified

`runtime-js 1.5.11` is served by Maven Central. `./gradlew allTests` passes: desktop, iOS simulator
and JS browser tests.
