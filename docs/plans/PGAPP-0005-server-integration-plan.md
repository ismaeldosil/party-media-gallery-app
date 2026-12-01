---
type: Plan
title: "PGAPP-0005: Plan to connect the app to the server"
description: "The app does not call party-media-gallery-server."
tags: [plan, app]
status: stable
ticket: PGAPP-0005
loop: LOOP-2026-12-01-020036-6fce1d
authors:
  - XYLent main session
date: 2026-11-30
summary: "The app does not call party-media-gallery-server. Its stores generate sample data, its repositories are not wired, and its data contracts were written for Firestore. This plan records the verified state of both sides, the contract gaps, the three decisions the owner must take, and the slices to connect them in order."
---

# PGAPP-0005 — Plan to connect the app to the server

Read from `develop` of both repositories on 2026-11-30. The server facts were also checked against
a server running locally on a migrated database.

## Where the app is today

The app is a working UI prototype. It compiles for desktop, and its 180 desktop tests pass. It
has no data connection:

| Layer | State | Where |
|---|---|---|
| Screens and stores | Each store builds its own sample data and waits with `delay()` | `presentation/store/HomeStore.kt` and the other stores |
| Dependency injection | Only authentication, `LoginStore` and `SignUpStore` are registered | `di/Modules.kt` |
| Repositories | Implemented, but registered nowhere and used by no screen | `data/repository/` |
| Data sources | Interfaces plus `Mock*` implementations; no remote implementation | `data/datasource/` |
| Authentication | A mock on every platform (Android, desktop, iOS, web): it keeps a user in memory; the Firebase calls are commented out until a project is configured | `data/auth/FirebaseAuthService.*.kt` |
| HTTP client | Ktor is a dependency on every platform; no `HttpClient` is created | `shared/build.gradle.kts` |
| Server address | Not configured anywhere | |

`shared/src/commonMain_backup/` holds an older copy of the dependency modules. It is not compiled.

## What the server offers

REST under `/api/v1`, PostgreSQL through Prisma, Firebase Admin to verify identity tokens.
Responses use one envelope: `success`, then `data` or `message`, plus `meta` on lists.

| Area | Public | Needs a signed-in user |
|---|---|---|
| Auth | `POST /auth/register`, `POST /auth/login` (both take a Firebase ID token) | `GET /auth/me` |
| Users | `GET /users/check-username/:username`, `GET /users/:id/parties`, `/attending`, `/media` | `GET /users/:id`, `PUT /users/:id`, `POST /users/complete-profile` |
| Parties | `GET /parties`, `GET /parties/:id`, `GET /parties/:id/attendees`, `GET /parties/:id/media` | create, update, delete, `join`, `leave`, `join-by-code` |
| Media | `GET /media/:id` | upload URL, confirm, delete, like, favorite, `GET /media/user/favorites` |

A Socket.IO server starts with the HTTP server and only logs connections.

## How they connect

```mermaid
flowchart LR
    subgraph App
        UI[Screens and stores]
        Repo[Repositories]
        Remote[Remote data sources<br/>Ktor]
        Auth[FirebaseAuthService]
    end
    subgraph Server
        API[REST /api/v1]
        DB[(PostgreSQL)]
    end
    Firebase[(Firebase Auth)]

    UI --> Repo --> Remote -->|HTTPS + Bearer ID token| API --> DB
    UI --> Auth -->|sign in| Firebase
    Auth -->|ID token| Remote
    API -->|verify ID token| Firebase
```

The app signs in with Firebase, sends the ID token as a Bearer token, and the server verifies it.
The server never sees a password.

## Contract gaps

The app contracts say what the screens were designed to do. The server implements a smaller set.

| Area | The app expects | The server has | Gap |
|---|---|---|---|
| Field format | snake_case, times as epoch milliseconds | camelCase, times as ISO 8601 | The app needs DTOs for the server responses |
| Party privacy | `PUBLIC`, `FRIENDS_ONLY`, `INVITE_ONLY`, `PRIVATE` | `isPrivate` and an access code | Two of the four levels do not exist |
| Attendance | RSVP `GOING`, `MAYBE`, `NOT_GOING`, and check-in | join and leave | No "maybe", no check-in |
| Party extras | co-hosts, music genres, nearby search, search by tags | none of them | Missing on the server |
| Home feed | one feed mixing parties and media posts, with filters Live, Trending, Following, Nearby | a party list filtered by status, host, text and upcoming | No media feed, no trending, following or nearby |
| Media | comments count, tagged users, upload progress | like, favorite, signed upload URL | No comments, no tags |
| Follows | 14 operations | nothing | Missing on the server |
| Chat | 27 operations | a Socket.IO server with no events | Missing on the server |
| Live updates | every data source has `observe*` flows | none | Needs polling or Socket.IO events |
| Desktop sign-in | email, Google and Apple | Firebase ID token only | Desktop needs a real Firebase sign-in |

## Decisions for the owner

1. **Which side owns the contract.** Recommended: the server. The server is the store of record,
   the app gets DTOs that match the server responses, and a screen feature that the server lacks
   stays hidden until its slice adds it. The alternative, growing the server to the Firestore-shaped
   contracts first, delays any working screen by weeks.
2. **Firebase project for development.** Sign-in needs a real Firebase project: a service account
   for the server and the client configuration for the app. The alternative for local work is the
   Firebase Auth emulator. Until one exists, only the public routes can be exercised.
3. **What the home screen shows first.** Recommended: live and upcoming parties from
   `GET /parties`. The mixed feed with media posts needs a new server endpoint.

## Slices, in order

Each slice ends with something visible in the desktop app against a local server.

| # | Slice | App | Server | Needs |
|---|---|---|---|---|
| 1 | Network base | Server address as configuration per platform, one `HttpClient`, the response envelope, typed errors | Seed script with sample parties (`prisma/seed.ts` is missing) | Decision 1 |
| 2 | Home shows real parties | `PartyApi`, mapping to `FeedItem.PartyCard`, `HomeStore` reads from a repository, loading and error states | none | Decision 3 |
| 3 | Party detail | Party, attendees and media from the server | none | |
| 4 | Sign-in | Bearer token on requests, register and login against the server, real desktop sign-in | none | Decision 2 |
| 5 | Join and leave, create a party | Attendance and the create form | Decide how RSVP maps to join | |
| 6 | Media upload, like, favorite | Studio and favorites screens | none | Firebase Storage in the project |
| 7 | Feed with media posts | Feed filters | New feed endpoint | |
| 8 | Follows, chat, live updates | Their screens | New endpoints and Socket.IO events | Separate plans |

Slices 1 to 3 need no credentials and can start once decisions 1 and 3 are taken.

## Risks

- Kotlin 1.9.20, Compose Multiplatform and Ktor 2.3.6 are old releases. No upgrade is part of this
  plan.
- The build rewrites the tracked file `webApp/src/jsMain/resources/version.js`, so a build shows
  one changed file.
