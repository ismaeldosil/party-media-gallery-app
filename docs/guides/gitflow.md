---
type: Guide
title: "GitFlow in the Party Gallery repositories"
description: "Which branch to start from, how to name it, how a change reaches develop and main, and what the branch ruleset enforces."
tags: [git, gitflow, workflow, pull-requests]
status: draft
---
# GitFlow in the Party Gallery repositories

## TL;DR

- **Start from `develop`, open a PR back to `develop`.** Name the branch `<type>/<TICKET>-<slug>`.
- **`main`, `develop` and `release/*` accept changes only through a PR**, with linear history: squash or rebase, never a merge commit.
- **Same rules in both repositories**: the app (`PGAPP-xxxx` tickets) and the server (`PGSRV-xxxx` tickets).

---

## The branches and what they are for

```mermaid
gitGraph
    commit id: "v1.0.0-beta.4"
    branch develop
    checkout develop
    commit id: "integration"
    branch feature
    checkout feature
    commit id: "PGAPP-0001 work"
    checkout develop
    commit id: "squash of feature PR"
    branch release
    checkout release
    commit id: "version bump"
    checkout main
    commit id: "squash of release PR" tag: "v1.0.0"
```

| Branch | Starts from | Ends in | Purpose |
|---|---|---|---|
| `main` | - | - | Released code. Tagged `vX.Y.Z` |
| `develop` | `main` | `main` through a release | Integration branch. Every PR targets it |
| `feature/<TICKET>-<slug>` | `develop` | `develop` | New behaviour |
| `fix/<TICKET>-<slug>` | `develop` | `develop` | Bug fix |
| `docs/<TICKET>-<slug>` | `develop` | `develop` | Documentation only |
| `release/vX.Y.Z` | `develop` | `main`, then `develop` | Version bump and last fixes |

- **Ticket prefixes:** `PGAPP-xxxx` in the app, `PGSRV-xxxx` in the server.
- **Examples:** `feature/PGSRV-0004-local-database`, `fix/PGAPP-0006-build-health`, `docs/PGAPP-0010-okf-documentation`.
- **Release names:** `release/v1.0.0-beta.4` exists in the app; tags `v1.0.0-alpha.1` and `v1.0.0-beta.4` exist.
- **Hotfixes:** no `hotfix/*` branch has been used yet. Proposed shape: `hotfix/<TICKET>-<slug>` from `main`. `To verify` with the owner.

## What the ruleset enforces

Read from the GitHub rulesets of both repositories on 2026-12-01. `Verified`.

| Rule | App | Server |
|---|---|---|
| Branches covered | `main`, `develop`, `release/*` | `main`, `develop`, `release/*` |
| Changes only through a pull request | Yes | Yes |
| Linear history | Yes | Yes |
| Approvals required | 0 | 0 |
| Required status checks | None | Rule present, no check listed |
| Bypass actors | None | None |

- **Linear history blocks merge commits.** Use **Squash and merge** or **Rebase and merge** in the PR.
- **Direct pushes to the protected branches fail**, for everyone.
- **A green CI run is a team rule, not a ruleset rule.** Wait for it before merging.
- **Force-push only your own feature, fix or docs branch**, with `--force-with-lease`.

## Day-to-day: a feature, fix or docs change

1. Update `develop`: `git fetch origin && git switch develop && git pull --ff-only`.
   **Check:** `git status` says your branch is up to date with `origin/develop`.
2. Create the branch: `git switch -c feature/PGAPP-0123-short-slug`.
   **Check:** `git branch --show-current` prints the new name.
3. Commit with a Conventional Commit message (see below).
   **Check:** `git log --oneline -1` shows `type(scope): ...`.
4. Rebase on the latest `develop` before opening the PR: `git fetch origin && git rebase origin/develop`.
   **Check:** `git log origin/develop..HEAD` lists only your commits.
5. Push and open the PR against `develop`: `git push -u origin HEAD`, then `gh pr create --base develop`.
   **Check:** the PR page shows `base: develop`.
6. Wait for CI, then **Squash and merge**.
   **Check:** `develop` gains one commit; the PR shows "Merged".

## Releasing

1. Branch from `develop`: `git switch -c release/vX.Y.Z origin/develop`.
   **Check:** the branch exists on the remote after `git push -u origin HEAD`.
2. Bump the version in `version.properties` (`major`, `minor`, `patch`) and fix only release blockers.
   **Check:** `./gradlew versionInfo` prints the new version (debug builds add `-SNAPSHOT`).
3. Open a PR from `release/vX.Y.Z` to `main` and merge it with squash or rebase.
   **Check:** the PR to `main` builds all platforms (`pr-check.yml` does this for PRs to `main`).
4. Tag the release commit on `main`: `git tag -a vX.Y.Z -m "Release vX.Y.Z"` and push the tag.
   **Check:** `release.yml` runs on the `v*` tag and creates a GitHub release.
5. Bring `main` back into `develop` through a PR.
   **Check:** `git log origin/develop..origin/main` is empty.

- **Step 5 under linear history:** whether a squash or a rebase keeps `develop` and `main` aligned is `To verify`.
- **Server releases:** the server has no release workflow. On a push to `main`, `ci.yml` also builds a Docker image without pushing it. `Verified`.

## Commit messages

Format: `type(scope): description`, then an optional body and footer.

| Type | Use it for |
|---|---|
| `feat` | New behaviour |
| `fix` | Bug fix |
| `docs` | Documentation |
| `style` | Formatting only |
| `refactor` | Code change with no behaviour change |
| `perf` | Performance |
| `test` | Tests |
| `chore` | Maintenance, dependencies |
| `ci` | Workflows |

- **Common scopes:** `android`, `ios`, `web`, `desktop`, `shared`, `ui`, `data`, `domain`, `build`, `deps`.
- **Ticket at the end of the squash title:** `fix(build): repair the build [PGAPP-0005..0009] (#161)` is the form in history.
- **Write commits and PRs in English.**

## Pull requests

- **Target:** `develop`; only release PRs target `main`.
- **Title:** a Conventional Commit line with the ticket.
- **Body:** what changed, why, how it was tested, screenshots for UI changes.
- **Template:** the checklist in [CONTRIBUTING.md](../../CONTRIBUTING.md) applies.

## What CI runs for each branch (app)

| Event | Workflow | What it does |
|---|---|---|
| PR to `main` or `develop` | `pr-check.yml` | ktlint, detekt, shared build and coverage, then platforms |
| Push to `develop`, `feature/*`, `fix/*`, `android/*`, `ios/*`, `desktop/*`, `web/*` | `pr-check.yml` | Same as above |
| Push to `main`, `release/*`, `fix/*` | `ci-full.yml` | All platforms, test reports, coverage |
| Push to `main` | `deploy-web.yml` | Web build to GitHub Pages |
| Tag `v*` | `release.yml` | Android debug APK, desktop JAR, web zip |

- **Platform prefixes:** a push from `android/*`, `ios/*`, `desktop/*` or `web/*` builds only that platform.
- **Other branches:** platforms come from `.github/ci-config.yml`, or all of them when it is missing.
- **PRs to `main`** always build every platform.
- **`docs/*` pushes** trigger no workflow; the PR run covers them.
- **Server:** `ci.yml` runs lint, type check, tests and build on pushes and PRs to `main` and `develop`.

## Drift found while migrating

- **Fixed in PGAPP-0010:** `CONTRIBUTING.md` and `pr-check.yml` used `bugfix/`; both now use `fix/`, like the branches in use.
- **Old guides required one approval and `--no-ff` merges.** The ruleset requires neither and forbids merge commits.

## What it means for you

- Branch from `develop`, name it `<type>/<TICKET>-<slug>`, and open the PR against `develop`.
- Merge with squash or rebase; a merge commit will be refused.
- Releases are the only PRs to `main`; tag them `vX.Y.Z` to publish artifacts.
