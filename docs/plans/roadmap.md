---
type: Plan
title: "Party Gallery roadmap: phases, features and ticket status"
description: "Every ticket of the original 14-sprint roadmap, grouped by phase, with a status checked against the code and git history of both repositories on 2026-12-01."
tags: [plan, roadmap, app, server]
status: draft
stale_after: 2027-03-01T00:00:00Z
---

# Party Gallery roadmap: phases, features and ticket status

## TL;DR

- **Phase 1 is mostly done on the server and half done in the app.** Auth, users, parties and media exist on the server; the app runs on sample data.
- **Phases 3 to 5 have not started**, apart from server schemas; phase 6 has only server hardening basics.
- **The [server integration plan](PGAPP-0005-server-integration-plan.md) now sets the order.** Where it differs from this roadmap, the plan wins.

---

## How to read this page

- Source: the old `PROJECT_ROADMAP.md` (v3.2, 2025-12-08) and `PROGRESS_TRACKING.md` (v3.0, 2025-12-09).
- Every status was re-checked on 2026-12-01 against `develop` of the app (`f275132`) and the server (`5c70f92`).
- **Done** needs evidence: a file, a route or a commit. Old "done" claims without evidence became `To verify` or `Not started`.
- **App** = `party-media-gallery-app`, **server** = `party-media-gallery-server`; app paths start below `shared/src/commonMain/kotlin/com/partygallery/`.
- Rows with several IDs list their items in ID order. "Sample data" means the store generates its data.

## Where each phase stands

| Phase | Server | App |
|---|---|---|
| 1 Foundation | In progress: auth, users, CI, coverage done; refresh and social links open | In progress: UI and stores done; real sign-in, Firebase config and platform tests open |
| 2 Core | In progress: party CRUD, join, media upload, likes done; tags and party favorites open | In progress: home, detail, favorites, studio on sample data; create party and profile open |
| 3 Social | Not started (schemas only) | Not started |
| 4 Content | Not started | Not started (studio shell only) |
| 5 Advanced | Not started (schemas only) | Not started |
| 6 Production | In progress: Helmet, CORS, Zod, migrations in CI | Not started |

## What the integration plan supersedes

Owner decisions of 2026-12-01: **the server owns the API contract** (OpenAPI generated from its Zod schemas); use an existing Firebase dev project or create one; **the parties list is the first screen wired to the server.**

| Old tickets | Old approach | Now |
|---|---|---|
| S2.5-001 to S2.5-005, S3-016, S3-018 | Repositories on Firestore | Ktor remote data sources against the server, plan slices 1 to 3 |
| S3-006 to S3-009 | Home feed of parties and media | Home shows the server's parties list first, slice 2 |
| S1-003, S2.7-001 to S2.7-003 | Firebase config per platform | One Firebase dev project, existing or new, slice 4 |
| S4-017 | App uploads to Firebase Storage | Server signed upload URL, slice 6 |
| B2-019, B2-021, S6-001 to S6-006 | RSVP going, maybe, not going | Server join and leave; mapping decided in slice 5 |
| S5-008, S7-002, S12-008 to S12-011 | Firestore follows, chat, listeners | New server endpoints or Socket.IO events, slice 8 |
| S14-009 | Optimise Firestore queries | No Firestore; no longer applies |
| B5-022 | Hand-written OpenAPI docs | OpenAPI generated from the server's Zod schemas |

## Phase 1: Foundation (S1 to S2.7)

### S1 Server: setup, auth, users

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| B1-001 | Node.js and TypeScript project | server | Done | commit `f5e6546`, `package.json` |
| B1-002 | ESLint, Prettier, Husky | server | Done | `.eslintrc.cjs`, `.prettierrc`, `prepare: husky` |
| B1-003 | Layered folder structure | server | Done | `src/routes`, `src/services`, `src/middleware` |
| B1-004 | PostgreSQL and Prisma | server | Done | `prisma/schema.prisma`, migration `20261201015519_init` |
| B1-005 | Redis for cache | server | In progress | Client in `src/config/redis.ts`; only the health check uses it |
| B1-006 | Docker Compose for development | server | Done | `docker-compose.yml`: Postgres 15, Redis 7, pgAdmin |
| B1-007 | GitHub Actions CI | server | Done | `.github/workflows/ci.yml` |
| B1-008 | Firebase Admin SDK | server | Done | `src/config/firebase.ts` |
| B1-009 | Auth middleware | server | Done | `src/middleware/authenticate.ts` verifies Firebase ID tokens |
| B1-010 | Verify sign-in | server | Done | Built as `POST /auth/register` and `POST /auth/login` |
| B1-011 | `POST /auth/refresh` | server | Not started | No route |
| B1-012 | Auth tests | server | Done | `tests/auth.test.ts` |
| B1-013 | User schema | server | Done | `model User` |
| B1-014 to B1-016 | `GET /users/:id`; `PUT /users/:id`; `POST /users/complete-profile` | server | Done | commit `6bf10b1`, `src/routes/users/` |
| B1-017 | Username validation | server | Done | `UserService.validateUsername`, tested in `tests/users.test.ts` |
| B1-018 | User tests | server | Done | commit `d1965ca`, `tests/users.test.ts` |

### S1 App: project, models, theme

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| S1-001 | KMP structure | app | Done | `settings.gradle.kts`, `shared/build.gradle.kts` |
| S1-002 | Central dependency versions | app | Done | `buildSrc/.../Dependencies.kt` (not a TOML version catalog) |
| S1-003 | Firebase on all platforms | app | Not started | No config files; sign-in is a mock on every platform |
| S1-004 | Koin DI | app | Done | commit `cce58dd`, `di/Modules.kt` |
| S1-005 | GitHub Actions CI | app | Done | `ci-full.yml`, `pr-check.yml` |
| S1-006 | ktlint and detekt | app | Done | commit `7851a11`, root `build.gradle.kts` |
| S1-007 to S1-010 | User; PartyEvent; MediaContent; Venue models | app | Done | commit `87e5849`, `domain/model/` |
| S1-011 | kotlinx.serialization | app | Done | Plugin and dependency in `shared/build.gradle.kts` |
| S1-012, S1-013 | Dark Mode First theme; amber palette | app | Done | `ui/theme/Color.kt` |
| S1-014 | Inter typography and spacing tokens | app | To verify | `Spacing.kt` exists; `Typography.kt` says "Inter (or system default)" |
| S1-015 | Core components | app | Done | 9 files in `ui/components/` |

### S1.5 Coverage and badges

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| B1.5-001 | Coverage reports | server | Done | Vitest v8 coverage (not Jest), `vitest.config.ts` |
| B1.5-002 | Coverage in CI | server | Done | `ci.yml` runs `test:coverage` |
| B1.5-003 | Minimum coverage | server | Done | Lines and statements 70, functions and branches 65 |
| B1.5-004 | Upload to Codecov | server | Not started | No Codecov step in `ci.yml` |
| S1.5-001, S1.5-002 | Kover; Kover in CI with Codecov upload | app | Done | `koverXmlReport` and Codecov in `ci-full.yml` |
| S1.5-003 | 70% coverage threshold | app | Not started | No Kover verify rule |
| S1.5-004 | Kotlin version badge | app | Done | `README.md` |
| S1.5-005 | Platform badges | app | In progress | Only the Android API 24+ badge |
| S1.5-006 | License badge | app | Done | Says Proprietary, not MIT as the ticket said |
| S1.5-007 | Build status badge | app | Done | CI Full and PR Check badges |
| S1.5-008 | Coverage badge | app | Not started | No coverage badge in `README.md` |

### S2 Auth and onboarding

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| B1-019 | `GET /users/check-username/:username` | server | Done | `src/routes/users/checkUsername.ts` |
| B1-020 | Social links schema | server | Done | `model SocialLink` |
| B1-021, B1-022 | `PUT /users/:id/social-links`; public profile route | server | Not started | No routes |
| B1-023 | Security review of auth endpoints | server | To verify | PGSRV-0006 updated dependencies; no review record |
| S2-001 | `FirebaseAuthService` expect/actual | app | In progress | Structure done (commit `4bf9cdf`); all four actuals are mocks |
| S2-002 to S2-004 | AuthRepository; LoginStore; LoginIntent | app | Done | commits `4a50d3b`, `8a99265` |
| S2-005 | LoginStore tests | app | Done | 13 tests, `LoginStoreTest.kt` |
| S2-006, S2-007 | LoginScreen; ForgotPasswordScreen | app | Done | Built, but no entry point shows them (see [overview](../product/overview.md)) |
| S2-008 | LoginScreen UI tests | app | Not started | No UI tests |
| S2-009 | Accessibility of auth screens | app | To verify | No audit found |
| S2-010 to S2-016 | SignUpStore; steps 1 to 6 | app | Done | `SignUpStore.kt`, `ui/screens/auth/signup/` |
| S2-017 | SignUpStore tests | app | Done | 38 tests, `SignUpStoreTest.kt` |

### S2.5 Data layer

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| S2.5-001 to S2.5-005 | User, Party, Media, Chat, UserFollow repositories | app | In progress | Classes exist; only `Mock*` data sources; not in DI; no Firestore |
| S2.5-006 | SQLDelight cache setup | app | Done | `PartyGalleryDatabase.sq`, `DatabaseDriverFactory` per platform; not wired |
| S2.5-007 | DTO and domain mappers | app | Done | 4 files in `data/mapper/` |

The old tracking said these repositories used Firestore. **They do not.**

### S2.6 Test infrastructure

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| S2.6-INFRA-001 | MockK and Turbine | app | In progress | Turbine added; MockK not declared |
| S2.6-INFRA-002, S2.6-INFRA-003 | Test fixtures; fake repositories | app | Done | `commonTest/.../fixtures`, `.../repository/Fake*.kt` |
| S2.6-INFRA-004, S2.6-INFRA-005 | Compose test rule; BaseStoreTest | app | Not started | Not found |
| S2.6-EX-001, S2.6-EX-002 | LoginStoreTest; FakeAuthRepository | app | Done | 13 tests; `FakeAuthRepository.kt` |
| S2.6-EX-003 | LoginScreenTest | app | Not started | Not found |
| S2.6-EX-004 | Test factories | app | Done | `TestFixtures.kt` |
| S2.6-EX-005 | Testing guide | app | To verify | `docs/reference/shared/testing-strategy.md` may cover it |
| S2.6-AND-001 to S2.6-AND-005 | Robolectric; Hilt testing; Firebase emulator; Compose UI test deps; instrumentation suite | app | Not started | 2 plain unit test files in `androidApp/src/test` |
| S2.6-IOS-001 to S2.6-IOS-004 | iosTest source set; Firebase emulator; Compose iOS tests; AVFoundation mocks | app | Not started | No `iosTest` source set |
| S2.6-WEB-001 to S2.6-WEB-004 | Karma and headless Chrome; jsTest; DOM utilities; Firebase JS mocks | app | Not started | No `jsTest` source set |
| S2.6-DESK-001 | desktopTest with JUnit 5 | app | To verify | `desktopTest` exists with 4 tests; JUnit 5 not confirmed |
| S2.6-DESK-002, S2.6-DESK-003 | Compose desktop test utilities; file system mocks | app | Not started | Not found |

- 180 tests pass on desktop: 173 store tests plus 7 platform tests (commit `37fd905`).
- Hilt in S2.6-AND-002 does not fit: the app uses Koin.
- Coverage targets stay as goals: 50% at S2.6, then 60, 70, 80, 90, and 95% from S7. Current app coverage: **To verify**.

### S2.7 Platform integration

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| S2.7-001 to S2.7-003 | Android, iOS, web Firebase config | app | Not started | Superseded by plan slice 4 |
| S2.7-004, S2.7-005 | CameraX; AVFoundation | app | Not started | Only the CameraX dependency |
| S2.7-006 | Permission handling expect/actual | app | Not started | Not found |

## Phase 2: Core (S3 to S5)

### S3 Navigation, home feed, parties, tags

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| B2-001 to B2-006 | Party schema; create; get; update; delete; paged list | server | Done | commit `c8a5d5c`, `src/routes/parties/index.ts` |
| B2-007 | `GET /parties/live` | server | Not started | `GET /parties` filters by status instead |
| B2-008 | Party permission checks | server | Done | Host and private checks, `partyService.ts:224` and `partyService.ts:259` |
| B2-009 | Party tests | server | Done | `tests/parties.test.ts` |
| B2-032 | Tag schemas | server | In progress | `Tag`, `PartyTag`, `MediaTag` exist; no interest tag model |
| B2-033 to B2-036 | `GET /tags`; popular tags; `PUT /users/:id/interests`; tests | server | Not started | No tag routes |
| S3-001 | Voyager TabNavigator | app | Not started | Commit `eb866fc` claims it; navigation is hand-written in `MainScreen.kt` |
| S3-002, S3-003 | MainScreen with BottomNavBar; sealed route class | app | Done | `MainScreen.kt`, `ui/navigation/MainTabs.kt` |
| S3-004 | Navigation animations | app | Not started | No transitions in `MainScreen.kt` |
| S3-005 | Deep links | app | Not started | Not found |
| S3-006 to S3-011 | HomeState; HomeIntent; HomeStore; HomeScreen; MediaCard; LiveBadge and MoodTag | app | Done | Sample data, `presentation/`, `ui/` |
| S3-012 | Pull to refresh | app | To verify | `isRefreshing` in `HomeState`; gesture not confirmed |
| S3-013 | HomeStore tests | app | Done | 23 tests, `HomeStoreTest.kt` |
| S3-014 | HomeScreen UI tests | app | Not started | No UI tests |
| S3-015 | Party repository interface | app | Done | `domain/repository/PartyRepository.kt` |
| S3-016 | Firestore party data source | app | Not started | Superseded by plan slice 2 (`PartyApi`) |
| S3-017 | SQLDelight party data source | app | Not started | Only the `CachedPartyEvent` table |
| S3-018 | Party repository with cache | app | In progress | `PartyRepositoryImpl.kt` on mock data |

### S4 Party creation and basic media

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| B2-010 | Firebase Storage | server | Done | `src/services/storageService.ts` |
| B2-011 to B2-014 | Media schema; upload URL; confirm; party media list | server | Done | `src/routes/media/index.ts`, `GET /parties/:id/media` |
| B2-015 | Image processing service | server | To verify | Only a thumbnail path is computed |
| B2-016 | Async processing webhook | server | Not started | Not found |
| B2-017 | Media tests | server | Done | `tests/media.test.ts` |
| B2-037, B2-038 | Hosted parties; attending parties | server | Done | `GET /users/:id/parties`, `/attending` |
| B2-039 | Tests for user parties | server | To verify | Not in `tests/users.test.ts` describe blocks |
| S4-001 to S4-008 | CreatePartyStore; screen; date and time; venue; tags; cover image; validation; tests | app | Not started | No create-party code |
| S4-009, S4-010 | PartyDetailStore; PartyDetailScreen | app | Done | Sample data, `ui/screens/party/` |
| S4-011, S4-012 | Venue with static map; attendee list | app | To verify | Not confirmed in `PartyDetailScreen.kt` |
| S4-013 | Join button | app | Done | `ToggleRsvp` intent, sample data |
| S4-014 | Share event | app | To verify | Not confirmed |
| S4-015 | PartyDetailStore tests | app | Done | 34 tests, `PartyDetailStoreTest.kt` |
| S4-016 | Media repository interface | app | Done | `domain/repository/MediaRepository.kt` |
| S4-017 to S4-020 | Storage upload; image picker; compression; upload progress | app | Not started | Upload is a placeholder; plan slice 6 |

Commit `1f369ec` labels party detail work "S4-001 to S4-006". That numbering does not match this roadmap.

### S5 Profile, follows, RSVP, likes

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| B2-018 | Attendee schema | server | Done | `model PartyAttendee` |
| B2-019 to B2-021 | RSVP; attendee list; cancel RSVP | server | Done | Built as `join`, `GET /:id/attendees`, `leave` |
| B2-022 | RSVP notification service | server | Not started | `Notification` model only |
| B2-023 | RSVP tests | server | Done | Join tests in `tests/parties.test.ts` |
| B2-024 | Like and party favorite schemas | server | In progress | `MediaLike`, `MediaFavorite` exist; no party favorite |
| B2-025, B2-026 | Like; unlike media | server | Done | `POST`, `DELETE /media/:id/like` |
| B2-027 | Liked media of a user | server | Not started | Only `GET /media/user/favorites` |
| B2-028 to B2-030 | Favorite party; unfavorite; list | server | Not started | No routes |
| S5-001 | ProfileStore | app | Not started | Not found |
| S5-002 | ProfileScreen | app | In progress | Placeholder in `MainScreen.kt` |
| S5-003 to S5-006 | Stats; tabs; edit profile; tests | app | Not started | Not found |
| S5-007 | Follow repository | app | Done | Interface and `UserFollowRepositoryImpl.kt`, mock data |
| S5-008 | Follow in Firestore | app | Not started | Superseded by plan slice 8 |
| S5-009 to S5-016 | Followers; following; live counters; tests; user search store; screen; debounce; results | app | Not started | Not found |

## Phase 3: Social (S6 to S7)

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| B3-001 | Follow schema | server | Done | `model UserFollow` |
| B3-002 to B3-007 | Follow; unfollow; followers; following; live counters; tests | server | Not started | No routes |
| B2-031 | Favorites tests | server | Done | Favorite tests in `tests/media.test.ts` |
| B3-008 | Socket.IO | server | In progress | Starts with the server; logs connections only |
| B3-009 | Chat schemas | server | Done | `ChatRoom`, `ChatMessage` |
| B3-010 to B3-016 | Create chat; join room; send; typing; history; Redis pub/sub; tests | server | Not started | Not found |
| B3-017 | Firebase Cloud Messaging | server | Not started | Not found |
| B3-018 | Device token schema | server | Done | `model DeviceToken` |
| B3-019 to B3-023 | Register device; notification service; notify message, RSVP, follower | server | Not started | Not found |
| S6-001 to S6-006 | Attendee repository; RSVP status; RSVP buttons; lists by status; capacity; tests | app | Not started | Plan slice 5 |
| S6-007 to S6-012 | Invite co-host; co-host permissions; show co-hosts; my events; filter; calendar | app | Not started | Not found |
| S7-001 | Chat repository | app | Done | Interface and `ChatRepositoryImpl.kt`, mock data |
| S7-002 to S7-008 | Firestore chat room; ChatStore; chat screen; bubble; images; typing; tests | app | Not started | Plan slice 8 |
| S7-009 to S7-015 | FCM; NotificationService; notify message, RSVP, upcoming, follower; preferences | app | Not started | `PartyNotificationService.kt` on Android, **To verify** |

## Phase 4: Content (S8 to S9)

The old roadmap counted 8 server tickets for S8 but never named them.

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| S8-001, S8-002 | StudioStore; StudioScreen with tabs | app | Done | Sample data, tabs My Content, Drafts, Parties |
| S8-003 | Capture tab | app | Not started | No capture tab |
| S8-004 | Gallery tab | app | To verify | "My Content" may stand for it |
| S8-005 | Drafts tab | app | Done | `StudioTab.Drafts` |
| S8-006 to S8-013 | CameraManager; CameraX; AVFoundation; preview; photo; video; switch camera; flash | app | Not started | No camera code |
| S8-014 | PartyMood enum | app | Done | `domain/model/MediaContent.kt` |
| S8-015 | Mood selector | app | Not started | Not found |
| S8-016, S8-017 | Mood on media; filter feed by mood | app | To verify | `mood` field exists; UI not confirmed |
| S9-001 to S9-006 | Editor store; editor screen; crop; filters; adjustments; trim video | app | Not started | Not found |
| S9-007 to S9-012 | Album model; auto album; album screen; contributions; event gallery; download | app | Not started | Not found |
| S9-013 to S9-016 | Tag people; search to tag; notify tagged; photos of me | app | Not started | Not found |

## Phase 5: Advanced (S10 to S12)

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| B4-001, B4-002 | Algolia; index parties | server | Not started | Not found |
| B4-007 to B4-012 | Recommendation service; endpoint; by tags; location; friends; tests | server | Not started | Not found |
| B4-003 to B4-006 | Search parties; users; by location; tests | server | Not started | Text filter on `GET /parties` only |
| B4-013 | Venue schema with coordinates | server | Done | `model Venue` |
| B4-014 to B4-019 | Venue list; detail; nearby; user submitted; Google Places; tests | server | Not started | Not found |
| B4-020 | Social link schema | server | Done | `model SocialLink` (same as B1-020) |
| B4-021 to B4-024 | Update links; get links; URL validation; tests | server | Not started | Not found |
| B4-025 to B4-029 | Analytics schema; track; party analytics; host dashboard; tests | server | Not started | Not found |
| S10-001, S10-002 | FavoritesStore; FavoritesScreen | app | Done | Sample data, 32 tests in `FavoritesStoreTest.kt` |
| S10-003 | Like and unlike media | app | In progress | Intents on sample data; plan slice 6 |
| S10-004 | Save event | app | To verify | Parties tab exists; save action not confirmed |
| S10-005, S10-006 | Show favorite media; saved events | app | Done | Media and Parties tabs, sample data |
| S10-007, S10-008 | Recommendation repository; by tags | app | Not started | Not found |
| S10-009 | "For you" section | app | To verify | A "For You" tab exists in Favorites, not in Home |
| S10-010 to S10-015 | By location; by friends; tests; trending events; trending media; Explore trending | app | Not started | Not found |
| S11-001 to S11-008 | Search store; screen; by title, tags, location, date; history; suggestions | app | Not started | Not found |
| S11-009 to S11-013 | Explore store; screen; popular grid; categories; map | app | Not started | Not found |
| S11-014 to S11-017 | Venue repository; Google Places; venue detail; past events | app | Not started | Not found |
| S12-001 | SQLDelight cache | app | In progress | Schema and drivers; not wired |
| S12-002 to S12-007 | Offline cache; recent events; profile; action queue; sync; offline banner | app | Not started | Not found |
| S12-008 to S12-011 | Firestore listeners; live events, attendees, media | app | Not started | Superseded: polling or Socket.IO |
| S12-012 to S12-015 | Optimistic updates; conflicts; conflict UI; last write wins | app | Not started | Not found |

## Phase 6: Production (S13 to S14)

| ID | Item | Repo | Status | Evidence |
|---|---|---|---|---|
| B5-001 | Rate limiting per endpoint | server | In progress | One global limiter, `src/middleware/rateLimiter.ts` |
| B5-002 to B5-004 | Zod validation; Helmet; CORS | server | Done | `middleware/validate.ts`, `src/index.ts:33-34` |
| B5-005, B5-006 | OWASP audit; SQL injection prevention | server | To verify | Prisma queries; no audit record |
| B5-007 | Redis caching | server | Not started | Client only |
| B5-008, B5-009 | Query optimisation; connection pooling | server | To verify | No evidence either way |
| B5-010 | Load testing | server | Not started | Not found |
| B5-012 | Structured logging | server | In progress | Text logger, `src/utils/logger.ts` |
| B5-013 | Error tracking | server | Not started | No Sentry dependency |
| B5-017 | Optimised Dockerfile | server | Done | Two-stage `Dockerfile` on Node 20 Alpine |
| B5-018 | Staging Compose | server | Not started | Not found |
| B5-019 | Automatic deploy | server | Not started | CI builds the image with `push: false` |
| B5-020 | Migrations in CI | server | Done | `ci.yml` runs `prisma migrate deploy` |
| B5-022 | OpenAPI documentation | server | Not started | Superseded: generated from Zod |
| S13-001 to S13-005 | Analytics repository; event views; RSVPs; media engagement; host dashboard | app | Not started | Not found |
| S13-006 to S13-012 | Firebase Analytics; screen views; actions; funnels; retention; Performance; traces | app | Not started | Not found |
| S14-001 to S14-006 | Accessibility review; animations; empty states; error states; skeletons; haptics | app | Not started | Not found |
| S14-007 to S14-011 | Compose profiling; lazy images; Firestore queries; app size; memory leaks | app | Not started | S14-009 no longer applies |
| S14-012 to S14-018 | Signing; App Store and Play metadata; screenshots; privacy and terms; beta; user docs | app | Not started | Not found |

The old roadmap skips B5-011, B5-014 to B5-016 and B5-021. No item with those IDs exists.

## Targets kept from the old roadmap

| Metric | Target | Measured |
|---|---|---|
| API response time (p95) | under 200 ms | To verify |
| API error rate | under 0.1% | To verify |
| App cold start | under 2 s | To verify |
| App frame rate | 60 fps | To verify |
| WebSocket latency | under 100 ms | To verify |
| Database query time | under 50 ms | To verify |
| Test coverage | over 85% | To verify |

## Work done outside the old tickets

Records live in `docs/tickets/` of each repository.

| ID | Item | Repo | Status |
|---|---|---|---|
| PGAPP-0005 | Server integration plan | app | Done |
| PGAPP-0006 to PGAPP-0009 | Dead Maven repository; JDK 17 daemon; untrack generated files; README and guide match the repo | app | Done |
| PGSRV-0001 to PGSRV-0003 | Test suites; ESLint passes; load `.env` | server | Done |
| PGSRV-0004 to PGSRV-0006 | Local-only Compose ports; initial migration; security updates | server | Done |

## What it means for you

- Start from the [integration plan](PGAPP-0005-server-integration-plan.md), not from sprint order: slices 1 to 3 come first.
- Treat every `Done` app screen as done on sample data; wiring it to the server is separate work.
- Before closing a `To verify` row, cite the file or commit that settles it here.
- Recent work uses `PGAPP-` and `PGSRV-` tickets; keep the old S and B IDs for history and cross-reference.
