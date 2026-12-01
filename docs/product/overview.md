---
type: Overview
title: "Party Gallery: what the app is and how it is built"
description: "Who the app is for, its domain models, its screens and navigation, its modules and its tech stack, as verified in the code on 2026-12-01."
tags: [product, overview, app, kmp]
status: draft
stale_after: 2027-06-01T00:00:00Z
---

# Party Gallery: what the app is and how it is built

## TL;DR

- **A multiplatform social app for party moments.** People capture, share and discover photos and videos of parties, grouped by event.
- **Today it is a UI prototype on sample data.** Screens and stores work; no screen calls the server yet.
- **The server connection is planned, not built.** Follow the [server integration plan](../plans/PGAPP-0005-server-integration-plan.md).

---

## Source and date

- Read from `develop` of the app (commit `f275132`) and the server (commit `5c70f92`) on 2026-12-01.
- Replaces the old `APP_CONTEXT.md` and `README.md` of the former documentation folder.
- Where the old documents and the code disagree, this page follows the code and says so.

## What the app is

- **Product:** a social app to capture, share and relive party moments across Android, iOS, desktop and web.
- **Unit of content:** a party event; photos, videos and audio belong to one event.
- **Social layer:** follows, per-event group chats, likes, favorites and tagging of people.
- **Mood:** every media item can carry a party mood (Hype, Chill, Wild, Romantic, Crazy, Elegant).

## Who uses it

| Role | What they do |
|---|---|
| Guest | Browses parties, joins them, uploads and likes media, chats |
| Host | Creates a party, manages co-hosts and attendees, sees its media |
| Co-host | Helps the host run a party; the server stores the role but has no co-host endpoints |

- The roles come from the old product context and the server `PartyAttendee.role` field (`host`, `cohost`, `guest`, `prisma/schema.prisma`).
- Real user research or target audience data: **To verify**. None was found in either repository.

## Where the app stands

| Area | State | Evidence |
|---|---|---|
| Stores (MVI) | Done, on sample data | Each store builds its own data and waits with `delay()`, `presentation/store/` |
| Repositories | Written, not wired | Only `AuthRepository` is registered, `di/Modules.kt` |
| Data sources | Interfaces plus `Mock*` classes only | `data/datasource/` |
| Sign-in | Mock on all four platforms | `FirebaseAuthService.android.kt`, `.ios.kt`, `.desktop.kt`, `.js.kt` keep a user in memory |
| Firebase client config | Missing | No `google-services.json` or `GoogleService-Info.plist` in the repository |
| HTTP client | Dependency only | Ktor is declared; no `HttpClient` is created |
| Tests | 180 test functions: 173 in 6 store test files, 7 platform tests | `shared/src/commonTest/`, `shared/src/desktopTest/` |

- `shared/src/commonMain_backup/` holds an older copy of DI modules and repositories. It is not compiled.

## Core domain models

All in `shared/src/commonMain/kotlin/com/partygallery/domain/model/`.

| Model | Key fields | File |
|---|---|---|
| `User` | username, email, first and last name, birth date, avatar, bio, tags, follower counts, `isProfileComplete` | `User.kt` |
| `SocialLinks` | Instagram, TikTok, Twitter, Facebook, Pinterest, Spotify | `User.kt` |
| `PartyEvent` | host, co-hosts, title, venue, start and end, status, privacy, tags, music genres, max attendees | `PartyEvent.kt` |
| `Venue` | name, address, city, country, coordinates, Google place ID | `PartyEvent.kt` |
| `MediaContent` | party, uploader, type, URL, thumbnail, caption, mood, tags, metadata, social metrics | `MediaContent.kt` |
| `ChatRoom`, `ChatMessage` | event or group chat, participants, message type, reactions, read receipts, replies | `Chat.kt` |

| Enum | Values |
|---|---|
| `PartyStatus` | `PLANNED`, `LIVE`, `ENDED`, `CANCELLED` |
| `PartyPrivacy` | `PUBLIC`, `FRIENDS_ONLY`, `INVITE_ONLY`, `PRIVATE` |
| `MediaType` | `PHOTO`, `VIDEO`, `AUDIO`, `DOCUMENT` |
| `PartyMood` | `HYPE`, `CHILL`, `WILD`, `ROMANTIC`, `CRAZY`, `ELEGANT` |
| `MessageType` | `TEXT`, `IMAGE`, `VIDEO`, `AUDIO`, `SYSTEM`, `PARTY_MOMENT` |

- Lighter projections exist for lists: `UserSummary`, `PartyEventSummary`, `MediaContentThumbnail`, `ChatRoomSummary`.
- The old docs named the models `PartyMediaContent`, `PartyChatRoom` and `PartyMessage`. The code names are above.
- The server's Prisma models differ (for example `isPrivate` instead of four privacy levels). The gaps are listed in the [integration plan](../plans/PGAPP-0005-server-integration-plan.md#contract-gaps).

## Screens and navigation

**Voyager is declared but not used.** `shared/build.gradle.kts` adds `voyager-navigator` and `voyager-koin`; no source file imports them.

- Navigation is hand-written state: an enum `Screen` per entry point, and the sealed class `MainNavigation` in `ui/screens/main/MainScreen.kt`.
- `ui/navigation/MainTabs.kt` defines the four tabs (`MainTab`) used by `BottomNavBar`.

```mermaid
flowchart TD
    Login[Login<br/>SimpleLoginScreen] -->|sign up| SignUp
    Login -->|success| Main
    subgraph SignUp[Sign-up flow, 6 steps]
        S1[1 Basic info] --> S2[2 Avatar] --> S3[3 Contact sync] --> S4[4 Interest tags] --> S5[5 Social links] --> S6[6 Completion]
    end
    SignUp -->|done| Main
    subgraph Main[MainScreen with BottomNavBar]
        Home[Home feed]
        Fav[Favorites]
        Studio[Studio]
        Profile[Profile placeholder]
    end
    Home --> Detail[Party detail]
    Fav --> Detail
    Detail --> Upload[Media upload placeholder]
    Profile -->|log out| Login
```

| Screen | State | File |
|---|---|---|
| Login | `SimpleLoginScreen` inside the shared app root; the shared `LoginScreen` is not used | `ui/PartyGalleryApp.kt` |
| Forgot password | Built, not reachable from any entry point | `ui/screens/auth/ForgotPasswordScreen.kt` |
| Sign-up steps 1 to 6 | Done, driven by `SignUpStore` | `ui/screens/auth/signup/` |
| Home feed | Done, sample data, filters and refresh state | `ui/screens/main/HomeScreen.kt` |
| Favorites | Done, tabs Parties, Media, For You | `ui/screens/favorites/FavoritesScreen.kt` |
| Studio | Done, tabs My Content, Drafts, Parties | `ui/screens/studio/StudioScreen.kt` |
| Party detail | Done, sample data, RSVP toggle, media likes | `ui/screens/party/PartyDetailScreen.kt` |
| Profile, media upload | Placeholders inside `MainScreen.kt` | `ui/screens/main/MainScreen.kt` |

The old docs listed a sidebar with settings and legal pages. **Not found in the code.**

## What each platform runs

| Platform | Entry point | What it shows |
|---|---|---|
| Android | `androidApp/.../MainActivity.kt` | The full shared flow above |
| Desktop | `desktopApp/src/jvmMain/.../desktop/Main.kt` | The full shared flow above |
| iOS | `shared/src/iosMain/.../MainViewController.kt` and `iosApp/` (Xcode) | The full shared flow above |
| Web | `webApp/src/jsMain/.../web/Main.kt` | Its own Compose HTML login and home, not the shared screens |

- Android, desktop and iOS host the same root composable, `shared/src/commonMain/.../ui/PartyGalleryApp.kt` (PGAPP-0012).

- Desktop is the platform the integration plan uses to show each slice.

## Architecture: Clean Architecture with MVI

- **Presentation:** user action, then an `Intent`, then a `Store` reduces it into a `State`, then Compose recomposes.
- **Seven stores:** Login, SignUp, ForgotPassword, Home, Favorites, Studio, PartyDetail, each with its `State` and `Intent` (`presentation/`).
- **Domain:** models plus six repository interfaces: Auth, User, Party, Media, Chat, UserFollow (`domain/repository/`).
- **Data:** six repository classes, four DTOs, four mappers, data sources, the auth service and the database driver factory (`data/`).
- **DI:** Koin modules `domainModule`, `dataModule`, `presentationModule` plus one `platformModule` per platform (`di/`).
- **Local cache:** SQLDelight database `PartyGalleryDatabase` with five cache tables; not wired into DI yet (`commonMain/sqldelight/`).

## Module layout

| Module | Role | In `settings.gradle.kts` |
|---|---|---|
| `shared` | All common code: domain, data, presentation, UI, DI | Yes |
| `androidApp` | Android application | Yes |
| `desktopApp` | Desktop (JVM) application | Yes |
| `webApp` | Web (Kotlin/JS) application | Yes |
| `iosApp` | Xcode project consuming the `shared` framework | No (built with Xcode) |
| `buildSrc` | Versions (`Dependencies.kt`) and version naming (`VersionConfig.kt`) | Build logic |

- Shared source sets: `commonMain`, `androidMain`, `iosMain` (x64, arm64, simulator arm64), `desktopMain`, `jsMain`, `commonTest`, `desktopTest`.
- There is no `iosTest` or `jsTest` source set.
- `dependencies_versions.gradle` repeats the versions in `buildSrc` and no build file applies it.

## Tech stack (app)

Versions from `buildSrc/src/main/kotlin/Dependencies.kt` and `gradle/wrapper/gradle-wrapper.properties`.

| Area | Library | Version |
|---|---|---|
| Language | Kotlin Multiplatform | 1.9.20 |
| UI | Compose Multiplatform (compiler 1.5.4) | 1.5.11 |
| Build | Gradle, Android Gradle Plugin | 8.12, 8.1.4 |
| Android | compile and target SDK, min SDK | 34, 24 |
| JVM | Target and daemon toolchain | 17 |
| Networking | Ktor client (OkHttp, Darwin, CIO, JS engines) | 2.3.6 |
| Serialization, dates | kotlinx.serialization, kotlinx-datetime | 1.6.1, 0.4.1 |
| Async | kotlinx.coroutines | 1.7.3 |
| DI | Koin core, Koin Compose | 3.5.0, 1.1.0 |
| Navigation | Voyager (declared, unused) | 1.0.0 |
| Local database | SQLDelight | 2.0.0 |
| Firebase (Android only) | Auth, Firestore, Storage, Messaging | 22.3.0, 24.9.1, 20.3.0, 23.4.0 |
| Android extras | WorkManager, CameraX (declared, unused) | 2.8.1, 1.3.0 |
| Other | Okio, uuid | 3.6.0, 0.8.2 |
| Tests | kotlin-test, Turbine, Koin test, coroutines-test | 1.0.0 (Turbine), 3.5.0 (Koin) |
| Quality | ktlint plugin and rules, detekt, Kover | 12.1.0 and 1.1.1, 1.23.4, 0.7.6 |

- The old docs said Firestore was the remote database. The real backend is the Express server below.
- WorkManager and CameraX usage in code: **not found**; only the dependencies are declared.

## Tech stack (server)

Versions are the ranges declared in the server `package.json`.

| Area | Library | Version |
|---|---|---|
| Runtime | Node.js, TypeScript | 20 or later, ^5.3.3 |
| HTTP | Express, Helmet, CORS, compression, express-rate-limit | ^4.18.2, ^7.1.0, ^2.8.5, ^1.7.4, ^7.1.5 |
| Data | Prisma with PostgreSQL 15 (Docker Compose) | ^5.7.0 |
| Cache | ioredis with Redis 7 (only the health check uses it) | ^5.3.2 |
| Identity | firebase-admin (verifies ID tokens, Storage signed URLs) | ^12.0.0 |
| Validation | Zod | ^3.22.4 |
| Real time | Socket.IO (logs connections only) | ^4.7.2 |
| Tests | Vitest with v8 coverage, Supertest | ^1.1.0, ^6.3.3 |

- REST lives under `/api/v1` with routers for auth, users, parties and media (`src/index.ts`).
- The old docs described a Ktor server and a Firestore backend. **Neither exists.**

## What it means for you

- Treat every screen as a prototype: its data is generated inside its store.
- Before wiring a screen, read the [integration plan](../plans/PGAPP-0005-server-integration-plan.md); the parties list goes first.
- Do not add Voyager or Firestore code: the first is unused, the second is replaced by the server.
- Check the [roadmap](../plans/roadmap.md) for which old tickets are done, open or superseded.
