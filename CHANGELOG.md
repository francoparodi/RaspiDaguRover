# Changelog

All notable changes to this project are documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/)
and the project adheres to [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Security
- PrimeFaces upgraded from 6.2 to 8.0, which fixes a cross-site scripting
  vulnerability.

### Changed
- The pages no longer use PrimeFaces Mobile, which PrimeFaces 8 dropped: they
  are plain PrimeFaces pages with the Nova Light theme, PrimeIcons and a
  responsive layout for phones. The README screenshots were retaken.
- A failed login now stays on the login view, so the error message is shown.

### Fixed
- The login redirect script no longer throws on the cockpit page when the
  user is signed in.

## [1.0.0] - 2026-12-12

### Added
- `RoverHardware` interface with a Pi4J implementation and a simulated one,
  replacing the `isPiExists()` checks spread across the controller.
- `CockpitLock`: in-memory, exact-match lock replacing the lock files in
  `/tmp`.
- `EngineWatchdog`: single-shot timer restarted by every poll.
- Notification when the engines are stopped by the watchdog.
- JUnit 5 tests for driving rules, cockpit lock, watchdog and configuration.
- Wiring diagram (`docs/img/connection_schema.svg`) replacing the hand-drawn
  sketch.
- Tooling: Spotless (google-java-format), JaCoCo, pre-commit hooks,
  EditorConfig, GitHub Actions CI and Dependabot.

### Changed
- Standard Maven layout (`src/main/java`, `src/main/webapp`, `src/test/java`).
- Driving rules moved from `DaguController` to `Engines`; speeds are clamped
  to the configured upper limit (it was hard-coded to 100).
- Configuration validated at start-up (numbers, `enginesTimeout` greater than
  `pollingTime`) and parsed with sensible defaults.
- Passwords compared in constant time and no longer kept in the session.
- `java.util.logging` instead of `System.out` and `printStackTrace`; bounded
  activity log.
- Network lookups use timeouts and try-with-resources.
- Dependencies: Pi4J 1.2 release instead of a snapshot; Java EE API declared as
  `provided`; Maven plugins updated.

### Fixed
- A user could keep driving after another user with a longer name containing
  theirs (e.g. `pi` and `pi2`) took the cockpit.
- Any `*.lck` file in `/tmp`, even of other programs, locked the cockpit.
- Reversing direction while the engines were off could fail.

### Removed
- Unused dependencies (`all-themes`, `commons-fileupload`) and repositories.
- Unused resource bundle and dead code.

## [0.1.0] - 2020-07-31

First public version.

[Unreleased]: https://github.com/francoparodi/RaspiDaguRover/compare/v1.0.0...develop
[1.0.0]: https://github.com/francoparodi/RaspiDaguRover/compare/v0.1.0...v1.0.0
[0.1.0]: https://github.com/francoparodi/RaspiDaguRover/releases/tag/v0.1.0
