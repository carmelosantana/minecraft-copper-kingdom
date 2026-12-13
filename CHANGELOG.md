# Changelog

All notable changes to Copper Kingdom are documented here.

## [0.4.0] - 2026-12-13

- Requires a Paper 26.3 server: built against paper-api 26.3, api-version '26.3'.

### Changed

- The grounding check (resistance and durability recharge near copper blocks) now
  skips head-only and same-block moves, scans once per move instead of twice, and runs
  at most once per player every `copper_lore.grounding.scan_interval_ticks` (new key,
  default 10). The recharge chance is scaled to the interval, so the average rate is
  unchanged. `resistance_radius` is capped at 8.
- The lightning ability looks up only entities near the strike instead of every living
  entity in the world; `lightning_radius` is capped at 16.

### Fixed

- `/copperkingdom give` and `blessed` drop the item at the recipient's feet and say so
  when their inventory is full, instead of announcing a gift that was discarded.
- Lightning cooldown and grounding-throttle entries are removed when a player quits.

## 0.2.1 - 2026-07-19

### Fixed

- SHA256SUMS.txt now records bare JAR filenames instead of the build-time
  `target/` path, so `sha256sum --check` works against downloaded release assets.

## 0.2.0 - 2026-07-13

### Changed

- Updated the build baseline to Paper 26.1.2 and Java 25.
- Updated Maven compiler and shading plugins for Java 25 bytecode.
- Added GitHub Actions for tests, release JARs, SHA-256 checksums, and tagged releases.
- Verified plugin startup and command registration on the current server stack.

### Tested

- Paper 26.1.2 build 74
- Geyser 2.11.0
- Floodgate 2.2.5 build 138
- ViaVersion 5.11.0
