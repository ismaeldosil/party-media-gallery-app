---
type: Guide
title: "How the app is tested"
description: "The test pyramid the app follows, the test tools actually in the build, where tests live and the Gradle tasks that run them."
tags: [testing, kotlin-multiplatform, gradle, kover, ci]
status: draft
stale_after: 2027-06-01T00:00:00Z
---
# How the app is tested

## TL;DR

- **Most tests are store tests in `shared/src/commonTest`**: 180 run on desktop and pass (`Verified`, 2026-12-01).
- **Run them with `./gradlew :shared:desktopTest`**; `./gradlew check` runs every target plus ktlint and detekt.
- **No UI, instrumented or end-to-end tests exist yet**; manual testing covers that layer ([runbook](../runbooks/manual-testing.md)).

---

## The test pyramid

```mermaid
flowchart TB
    E2E["Manual and end-to-end<br/>manual runbook only"]
    INT["Integration and UI<br/>none yet"]
    UNIT["Unit<br/>store tests with fakes, platform checks"]
    E2E --- INT --- UNIT
```

| Layer | Share we aim for | Today |
|---|---|---|
| Unit | About 75% | 187 tests: 180 in `shared`, 7 in `androidApp` |
| Integration and UI | About 20% | None. Compose UI test libraries are declared, no tests use them |
| End-to-end | About 5% | Manual, see [manual-testing.md](../runbooks/manual-testing.md) |

- **The shares are a target, not a measurement.** They come from the old strategy and stay as guidance.
- **Repository implementations have no tests yet**; no screen uses them today (see [data-layer.md](../architecture/data-layer.md)).

## Tools actually in the build

Read from `shared/build.gradle.kts`, `androidApp/build.gradle.kts`, `webApp/build.gradle.kts` and `buildSrc/.../Dependencies.kt`.

| Tool | Version | Where | Used by tests today |
|---|---|---|---|
| `kotlin.test` | Kotlin 1.9.20 | `shared` commonTest | Yes |
| kotlinx-coroutines-test | 1.7.3 | `shared` commonTest | Yes: `runTest`, `StandardTestDispatcher` |
| Turbine | 1.0.0 | `shared` commonTest | Yes: `StateFlow` assertions |
| koin-test | 3.5.0 | `shared` commonTest | No: declared, not imported |
| JUnit 4 | 4.13.2 | `androidApp` test | Yes |
| AndroidX JUnit, Espresso, Compose `ui-test-junit4` | 1.1.5, 3.5.1, BOM 2023.10.01 | `androidApp` androidTest | No: no `androidTest` sources |
| Karma with headless Chrome | Kotlin/JS default | `webApp` jsTest | No: no `jsTest` sources |
| Kover | 0.7.6 | `shared` | Coverage reports |
| ktlint Gradle plugin (rules 1.1.1) | 12.1.0 | all subprojects | Style gate in CI |
| detekt | 1.23.4 | all subprojects | Static analysis gate in CI |

- **No mocking library is in the build.** Tests use hand-written fakes.
- **Kotest, MockK, Testcontainers and the Ktor test host are not used** in the app.

## Where tests live

| Source set | Path | Runs on | Content |
|---|---|---|---|
| `commonTest` | `shared/src/commonTest/kotlin/com/app/test/store/` | Every target | 6 store test classes, 173 tests |
| `commonTest` | `shared/src/commonTest/kotlin/com/partygallery/shared/` | Every target | `PlatformTest`, 3 tests |
| `commonTest` helpers | `shared/src/commonTest/kotlin/com/app/test/{repository,fixtures}/` | - | 5 fake repositories, `TestFixtures` |
| `desktopTest` | `shared/src/desktopTest/kotlin/com/partygallery/shared/` | Desktop JVM | `DesktopPlatformTest`, 4 tests |
| Android unit | `androidApp/src/test/java/com/partygallery/android/` | JVM | Application and notification service, 7 tests |

| Store test | Tests |
|---|---|
| `SignUpStoreTest` | 38 |
| `PartyDetailStoreTest` | 34 |
| `StudioStoreTest` | 33 |
| `FavoritesStoreTest` | 32 |
| `HomeStoreTest` | 23 |
| `LoginStoreTest` | 13 |

## How a store test is written

1. Build the store with a fake repository from `com.app.test.repository`.
   **Check:** no real network, database or Firebase call is reachable from the test.
2. If the store launches coroutines on the main dispatcher, set a `StandardTestDispatcher` in `@BeforeTest` and reset it in `@AfterTest`.
   **Check:** the class calls `Dispatchers.setMain` and `Dispatchers.resetMain` (4 of the 6 store tests do).
3. Send an intent, call `advanceUntilIdle()`, then assert on `state` with Turbine's `test { }`.
   **Check:** each test asserts one behaviour and its name says which.

## How to run the tests

| Goal | Command | Needs |
|---|---|---|
| Fast local loop | `./gradlew :shared:desktopTest` | JDK 17 |
| Shared tests on the Android JVM | `./gradlew :shared:testDebugUnitTest` | Android SDK |
| Shared tests on iOS simulator | `./gradlew :shared:iosSimulatorArm64Test` | macOS, Xcode |
| Shared tests on JS | `./gradlew :shared:jsTest` | A Chrome install, `To verify` |
| Every `shared` target, one report | `./gradlew :shared:allTests` | macOS for iOS targets |
| Android app unit tests | `./gradlew :androidApp:testDebugUnitTest` | Android SDK |
| Instrumented tests | `./gradlew :androidApp:connectedDebugAndroidTest` | Device or emulator; no tests yet |
| Everything, plus lint | `./gradlew check` | All of the above |

- **One class only:** `./gradlew :shared:desktopTest --tests "com.app.test.store.LoginStoreTest"`.
- **Reports:** `shared/build/reports/tests/<task>/index.html`.
- **iOS tests run in `:shared`:** `iosApp` is an Xcode project, not a Gradle module. The README and `CONTRIBUTING.md` named `:iosApp:iosSimulatorArm64Test` until PGAPP-0010.

## Coverage

1. Generate the reports: `./gradlew :shared:koverXmlReport :shared:koverHtmlReport`.
   **Check:** `shared/build/reports/kover/report.xml` exists.
2. Open the HTML report under `shared/build/reports/kover/`.
   **Check:** the report lists classes under `com.partygallery`.

- **Excluded from coverage:** generated database code, DI modules, `Platform*` classes, `BuildConfig`, `R`.
- **No minimum is enforced.** `koverVerify` has no rule and CI uploads to Codecov with `fail_ci_if_error: false`.
- **Coverage target:** not set in the build. The figure to enforce is `To verify` with the owner.

## Quality gates

| Command | What it checks | Fails the build |
|---|---|---|
| `./gradlew ktlintCheck` | Kotlin style | Yes (`ignoreFailures = false`) |
| `./gradlew ktlintFormat` | Fixes style in place | - |
| `./gradlew detekt` | Static analysis with `config/detekt/detekt.yml` and a baseline | Yes |

## What CI runs

| Job | Command | Workflow |
|---|---|---|
| Code Quality | `ktlintCheck`, `detekt` | `pr-check.yml`, `ci-full.yml` |
| Shared module | `:shared:build`, `:shared:koverXmlReport` | Both |
| Android | `:androidApp:assembleDebug`, `:androidApp:testDebugUnitTest` | Both |
| iOS | `:shared:linkDebugFrameworkIosSimulatorArm64`, `:shared:iosSimulatorArm64Test` | Both, on macOS |
| Desktop | `:desktopApp:jar :desktopApp:compileKotlin` | Both |
| Web | `:webApp:jsBrowserProductionWebpack` | Both |

- **No JS test task runs in CI.** Web is built, not tested.
- **The server repository** tests with Vitest, Supertest and V8 coverage (`npm test`, `npm run test:coverage`).

## When you add code

- **New store or intent:** add a test class next to the others in `com/app/test/store/`.
- **New repository wiring:** add a fake to `com/app/test/repository/` before the store uses it.
- **New network code** (see the [server integration plan](../plans/PGAPP-0005-server-integration-plan.md)): test the DTO mapping in `commonTest`.

## What it means for you

- Run `./gradlew :shared:desktopTest` before every push; it is the fastest full check of the stores.
- Run `./gradlew check` before a PR that touches platform code.
- Write fakes, not mocks: the build has no mocking library.
- Coverage is reported, not enforced; agree a threshold before relying on it.
