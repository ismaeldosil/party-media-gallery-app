# Changelog

## [Unreleased]

### Added

- docs: plan to connect the app to the server (PGAPP-0005)

### Changed

- chore: Gradle caches, Xcode user state and `local.properties` are no longer tracked (PGAPP-0008)

### Fixed

- docs: README, contributing guide and reference index state the real license, versions,
  repository URLs, architecture pattern and project status (PGAPP-0009)
- fix: removed the Compose dev Maven repository whose host no longer exists; `allTests` resolves
  its dependencies again (PGAPP-0006)
- fix: the Gradle daemon is pinned to JDK 17, so the build no longer fails when started with
  JDK 21 (PGAPP-0007)
