---
type: Ticket Record
title: "PGAPP-0007: The build runs on JDK 17 whatever JDK launches Gradle"
description: "Android lint and compilation failed in JdkImageTransform when Gradle was started with JDK 21, because Android Gradle Plugin 8.1.4 does not support it and nothing pinned the JVM."
tags: [ticket, app]
status: stable
ticket: PGAPP-0007
loop: LOOP-2026-12-01-020036-6fce1d
authors:
  - XYLent main session
date: 2026-11-30
summary: "Android lint and compilation failed in JdkImageTransform when Gradle was started with JDK 21, because Android Gradle Plugin 8.1.4 does not support it and nothing pinned the JVM. gradle/gradle-daemon-jvm.properties now pins the Gradle daemon to JDK 17, the version the build targets."
---

# PGAPP-0007 — The build runs on JDK 17 whatever JDK launches Gradle

## Problem

The build compiles for Java 17 with Android Gradle Plugin 8.1.4. Started with JDK 21,
`:androidApp:compileDebugJavaWithJavac` fails with "Execution failed for JdkImageTransform". The
outcome depended on `JAVA_HOME` of the shell, the IDE or the CI runner.

## Change

`gradle/gradle-daemon-jvm.properties`, generated with `./gradlew updateDaemonJvm --jvm-version=17`.
Gradle starts its daemon on an installed JDK 17 even when a different JDK launches the wrapper.

## Requirement

A JDK 17 must be installed. Gradle 8.12 finds it but does not download it.

## Verified

`./gradlew lint` passes when launched with JDK 21 and with JDK 17. It failed with JDK 21 before.

## Not done

Upgrading Android Gradle Plugin so the build also runs on JDK 21. That is a dependency upgrade
with its own ticket.
