---
type: Ticket Record
title: "PGAPP-0009: Documentation matches the repository"
description: "The README and the contributing guide stated things the repository contradicts: an MIT license, Kotlin 2.0.0, fixed 'build passing' badges, MVVM, a finished MVP and links to a previous owner."
tags: [ticket, app]
status: stable
ticket: PGAPP-0009
loop: LOOP-2026-12-01-030838-274b8c
authors:
  - XYLent main session
date: 2026-12-01
summary: "The README and the contributing guide stated things the repository contradicts: an MIT license, Kotlin 2.0.0, fixed 'build passing' badges, MVVM, a finished MVP and links to a previous owner. They now state the proprietary license, Kotlin 1.9.20, MVI, the prototype status and the current repository URLs."
---

# PGAPP-0009 — Documentation matches the repository

## Corrected

| Statement before | Checked against | Now |
|---|---|---|
| MIT license (badge and section) | `LICENSE.md` is a proprietary license | Proprietary |
| Kotlin 2.0.0 | `dependencies_versions.gradle` | 1.9.20 |
| Four "Build Passing" badges | Fixed text, no workflow reports them | Removed; the two workflow badges stay |
| Links to the previous repository owner | Current remote | Current owner |
| `git clone .../party-gallery.git` | Repository name | `party-media-gallery-app` |
| JDK 17+ | `gradle/gradle-daemon-jvm.properties` | JDK 17 |
| MVVM with ViewModels | `presentation/store/` | MVI with stores |
| Phase 1 MVP complete | Stores build sample data; no backend call | Screens done on sample data, the rest open |
| Firebase files under `android/`, `ios/`, `web/` | Templates in `androidApp/` and `iosApp/` | Real paths; the web entry is removed, no file reads it |
| Issue template link to a wiki | The repository has no wiki | `docs/` on `develop` |

The README gains a "Project status" section that links the integration plan, the reference
documents and the server repository. `docs/reference/README.md` links the plan.

## Not changed

- Product description, feature list and later roadmap phases: they describe the intended product.
- Contact addresses, social links and the placeholders `[your-email@domain.com]` and
  `[Your Name/Company]` in `CONTRIBUTING.md` and `LICENSE.md`. Only the owner can fill them.
- `docs/tickets/COMPOSE_MULTIPLATFORM_IOS_TICKETS.md` still links a GitHub project board of the
  previous organization.
