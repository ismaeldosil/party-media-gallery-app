# Changelog

## [Unreleased]

### Added

- docs: `docs/` is an OKF v0.2 bundle: reading guide, style guide, product overview, roadmap,
  brand identity, design system, GitFlow, testing strategy, data layer and manual testing,
  migrated from the old documentation and checked against the code; `scripts/okf-bundle.py`
  generates the indexes and checks the bundle (PGAPP-0010)
- docs: plan to connect the app to the server (PGAPP-0005)

### Changed

- chore: `gradle.properties` enables `org.gradle.tooling.parallel` for the IDE sync; Gradle 9.4 and
  later read it, the current 8.12 wrapper ignores it (PGAPP-0013)
- docs: `LICENSE.md` and `CONTRIBUTING.md` name the copyright holder and point contact to the
  owner's GitHub profile (PGAPP-0011)
- chore: `fix/*` replaces `bugfix/*` in `pr-check.yml`; the README and `CONTRIBUTING.md` name the
  real iOS test task `:shared:iosSimulatorArm64Test` (PGAPP-0010)
- chore: Gradle caches, Xcode user state and `local.properties` are no longer tracked (PGAPP-0008)

### Fixed

- fix: Android opens the shared app (sign-in, sign-up, main tabs) instead of a template greeting;
  the app root lives once in `commonMain` and Android, desktop and iOS call it (PGAPP-0012)
- docs: README, contributing guide and reference index state the real license, versions,
  repository URLs, architecture pattern and project status (PGAPP-0009)
- fix: removed the Compose dev Maven repository whose host no longer exists; `allTests` resolves
  its dependencies again (PGAPP-0006)
- fix: the Gradle daemon is pinned to JDK 17, so the build no longer fails when started with
  JDK 21 (PGAPP-0007)
