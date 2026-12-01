---
type: Current State
title: "Where the app keeps its data today"
description: "What data the app stores and where: the SQLDelight cache schema, the Firebase pieces actually in the code, and how they map to the server's Prisma models."
tags: [architecture, data, sqldelight, firebase, prisma]
status: draft
stale_after: 2027-03-01T00:00:00Z
---
# Where the app keeps its data today

## TL;DR

- **The app persists no real data today.** Stores build sample data in memory; repositories and the SQLDelight cache are written but not wired.
- **No Firestore collection or Storage path is used in the app code.** Every `FirebaseAuthService` is a mock that keeps the user in memory.
- **The server's PostgreSQL schema is the store of record to come.** The [server integration plan](../plans/PGAPP-0005-server-integration-plan.md) replaces the Firestore design.

---

## Where each kind of data lives at runtime

Read from `develop` of both repositories on 2026-12-01. `Verified` unless marked otherwise.

| Data | Where it lives today | Source |
|---|---|---|
| Signed-in user | A variable inside `FirebaseAuthService` | `shared/src/*Main/.../data/auth/FirebaseAuthService.*.kt` |
| Feed, party detail, favorites, studio | Sample data built by each store | `presentation/store/*Store.kt` |
| Sign-up form | `SignUpState` in memory | `presentation/state/SignUpState.kt` |
| Local cache | Schema only; no driver is created | `data/cache/DatabaseDriverFactory.kt` |
| Users, parties, media, follows, chat | `Mock*DataSource` classes, not instantiated | `data/datasource/` |

```mermaid
flowchart LR
    subgraph Today
        S[Stores] --> SD[(Sample data in memory)]
        A[FirebaseAuthService] --> M[(Mock user in memory)]
        R[Repositories] -. not wired .-> MDS[Mock data sources]
        C[(SQLDelight schema)] -. no driver created .-> R
    end
    subgraph Planned
        R2[Repositories] --> API[Server REST API] --> PG[(PostgreSQL)]
        A2[Firebase Auth] -->|ID token| API
    end
```

## The local cache: SQLDelight

- **Schema file:** `shared/src/commonMain/sqldelight/com/partygallery/database/PartyGalleryDatabase.sq`.
- **Database:** `PartyGalleryDatabase`, package `com.partygallery.database`, file name `party_gallery.db`.
- **Status:** `Pending`. `DatabaseDriverFactory` exists per platform but nothing calls it.
- **Purpose:** a cache. Every table has `cachedAt` and `expiresAt`, and `deleteExpired*` queries.

| Platform | Driver | Where the file would be |
|---|---|---|
| Android | `AndroidSqliteDriver` | App database directory |
| iOS | `NativeSqliteDriver` | App sandbox |
| Desktop | `JdbcSqliteDriver` | `~/.partygallery/party_gallery.db` |
| Web | `WebWorkerDriver` with sql.js | In the browser worker; persistence `To verify` |

### Tables

| Table | Key | What it caches | Indexes |
|---|---|---|---|
| `CachedUser` | `id` | Full profile, with `firebaseId` | `firebaseId`, `username`, `email` |
| `CachedPartyEvent` | `id` | Party, with host and venue as JSON | `hostId`, `status`, `startsAt` |
| `CachedMediaContent` | `id` | Photo or video of a party | `partyEventId`, `uploaderId`, `type`, `mood` |
| `CachedUserSummary` | `id` | Name and avatar for follower lists | `username` |
| `CachedFollowRelation` | `followerId` + `followedId` | Who follows whom | both columns |

- **Nested data is stored as JSON text:** social links, tags, venue, host, co-hosts, music genres, media metadata and social metrics.
- **Times are `INTEGER` columns**; booleans are `INTEGER` 0 or 1.
- **Defaults:** party `status` is `PLANNED`, `privacy` is `PUBLIC`; user `notificationsEnabled` is 1.
- **Queries per table:** select by key and by indexed columns, `INSERT OR REPLACE`, delete by key, delete expired, delete all.
- **Users, parties and media also have** a `selectNonExpired*` query.
- **Parties also have:** `selectLiveParties`, `selectUpcomingParties`, `selectRecentParties`.
- **Media also has:** `selectHighlightedMedia`, `selectFeaturedMedia`, `selectRecentMedia`, `deleteMediaByParty`.
- **No chat table and no offline-action queue exist.** The old design listed both.

## Firebase in the app: what is actually there

| Piece | State | Source |
|---|---|---|
| Firebase Auth, Firestore, Storage, Messaging SDKs | On the Android classpath of `shared` only | `shared/build.gradle.kts` |
| `google-services` Gradle plugin | Commented out in the Android app | `androidApp/build.gradle.kts` |
| Authentication | Mock on Android, iOS, desktop and web | `FirebaseAuthService.*.kt` |
| Push notifications | `PartyNotificationService` is a plain `Service` placeholder | `androidApp/.../service/` |
| Client configuration | Templates only | `webApp/.../firebase-config.js.template`, `iosApp/GoogleService-Info.plist.template` |

- **Firestore collections used in code:** none. No `collection(...)` call exists.
- **Storage paths used in code:** none.
- **Data shapes written for Firestore:** the DTOs in `data/dto/` use snake_case names, for example `firebase_id` and `media_count`.
- **Designed collections, never implemented:** `users`, `party_events` with `attendees`, `media_content`, `user_follows`, `chat_rooms` with `messages`.
- **Status of the Firestore design:** `Superseded by PGAPP-0005`. It stays here only to explain the DTO shapes.

## The server: PostgreSQL through Prisma

Read from `prisma/schema.prisma` and `src/services/storageService.ts` in the server repository.

| Area | Prisma models |
|---|---|
| Users | `User`, `UserFollow`, `SocialLink`, `DeviceToken` |
| Parties | `PartyEvent`, `Venue`, `PartyAttendee` |
| Tags | `Tag`, `PartyTag`, `MediaTag` |
| Media | `MediaContent`, `MediaLike`, `MediaFavorite` |
| Chat | `ChatRoom`, `ChatMessage` |
| Notifications | `Notification` |

- **Ids** are `cuid()` strings; times are `DateTime`.
- **Users keep `firebaseId`**, unique, to link a Firebase identity to a server user.
- **Media files** go to Firebase Storage through a signed upload URL.
- **Storage path:** `parties/{partyId}/media/{photo|video|audio}/{uuid}.{ext}`; the bucket comes from server configuration.

## How the app data maps to the server

| App cache table | App DTO | Prisma model | Main differences |
|---|---|---|---|
| `CachedUser` | `UserDto` | `User`, `SocialLink` | App adds birth date, cover photo, phone, tags, verified, profile-complete, notifications |
| `CachedPartyEvent` | `PartyEventDto` | `PartyEvent`, `Venue`, `PartyAttendee`, `PartyTag` | Venue, co-hosts and tags are JSON in the app, rows on the server |
| `CachedMediaContent` | `MediaContentDto` | `MediaContent`, `MediaLike`, `MediaTag` | Metadata and metrics are JSON in the app, columns on the server |
| `CachedUserSummary` | `UserSummaryDto` | `User` (subset) | No table on the server |
| `CachedFollowRelation` | none | `UserFollow` | `followedId` in the app, `followingId` on the server |
| none | `ChatRoomDto`, `ChatMessageDto` | `ChatRoom`, `ChatMessage` | No cache table in the app |
| none | none | `Notification`, `DeviceToken`, `Tag` | Server only |

### Value differences

| Field | App | Server |
|---|---|---|
| Party status | `PLANNED`, `LIVE`, `ENDED`, `CANCELLED` | Same, plus `DRAFT` |
| Party privacy | `PUBLIC`, `FRIENDS_ONLY`, `INVITE_ONLY`, `PRIVATE` | `isPrivate` and `accessCode` |
| Media type | `PHOTO`, `VIDEO`, `AUDIO`, `DOCUMENT` | `PHOTO`, `VIDEO`, `AUDIO` |
| Mood | `HYPE`, `CHILL`, `WILD`, `ROMANTIC`, `CRAZY`, `ELEGANT` | Same |
| Message type | `TEXT`, `IMAGE`, `VIDEO`, `AUDIO`, `SYSTEM`, `PARTY_MOMENT` | `TEXT`, `IMAGE`, `SYSTEM` |
| Party foreign key in media | `partyEventId` | `partyId` |
| Field names, times | snake_case, epoch milliseconds | camelCase, ISO 8601 |

- **Fields only in the app cache:** `mediaCount`, `isUserAttending`, `isUserHost`, `isHighlight`, `isFeatured`, `capturedAt`, `musicGenresJson`.
- **The full contract gap list** (feed, follows, chat, live updates) is in the [integration plan](../plans/PGAPP-0005-server-integration-plan.md#contract-gaps).

## What replaces the current state

- **Slice 1 of the plan** adds the server address, one `HttpClient` and the response envelope.
- **Slices 2 to 6** move home, party detail, sign-in, attendance and media to the server.
- **Firebase stays for sign-in only:** the app sends the Firebase ID token; the server verifies it.
- **Whether the SQLDelight cache is kept** in front of the server is not decided. `To verify`.
- **The cache schema will need changes** to follow the server shapes above. `To verify` once slice 2 lands.

## Known drift

- **The plan says authentication is "Firebase on Android".** The Android `FirebaseAuthService` is also a mock; the real calls are commented out.
- **The old database guide listed `UserEntity`, `PartyEventEntity`, `PartyTagEntity`, `ChatMessageEntity` and `OfflineActionEntity`.** None exists; the real tables are above.
- **`shared/src/commonMain_backup/`** holds older data sources and DI modules. It is not compiled.

## What it means for you

- Do not expect any data to survive a restart: nothing is persisted yet.
- Design new data code against the Prisma models, not the Firestore DTOs.
- Before wiring the SQLDelight cache, agree its role in the integration plan.
- Treat Firebase as the identity provider only; data and files go through the server.
