# New or Edited Plugin Checklist

- Plugin name: `Copper Kingdom`
- Slug: `copper-kingdom`
- Repository: `carmelosantana/minecraft-copper-kingdom`
- Owner: `Carmelo Santana`
- Target version: `0.2.1` (released; no new version is proposed by this file)
- Paper version: `26.1.2 build 74`
- Java version: `25`
- Updater destination: `copper-kingdom.jar`
- External services: `none`
- Status: `active`

Maven `groupId`/`artifactId`: `org.xpfarm` / `copper-kingdom`. `plugin.yml` name: `CopperKingdom`.
Releasable JAR: `copper-kingdom-<version>.jar`. Latest tag in this clone: `v0.2.1`.

---

## READ THIS FIRST — this is a backfill, written 2026-07-21

This plugin **predates the checklist process**. It has never had a `docs/PLUGIN_CHECKLIST.md`,
and gates 1–6 and 8–12 were **never formally run or recorded** for it. This file is written after
the fact to record what is *actually known*, not to reconstruct a history that does not exist.

Accordingly:

- **Gate 7a carries real evidence**, produced by the docker-rig-consolidation effort's shared test
  rig. It is quoted verbatim below from
  `xpfarm-plugin-toolkit/.superpowers/sdd/task-6-report.md`.
- **Gate 7b cites a real recorded run** (the 2026-07-19 ecosystem matrix) that lives in
  `xpfarm-plugin-toolkit/CURRENT_STATE.md`. It was not re-run for this backfill.
- Everything else is either an **observed fact** (something readable in the repo or manifest today,
  with the place it was read stated) or is marked **NOT RECORDED / NOT RUN / UNKNOWN**.
- An **observed fact is not a passed gate**. A checkbox is ticked only where a gate criterion is
  genuinely satisfied by evidence quoted here. Where a gate was never run, the box is left
  unchecked and says so. Nothing on this page is inferred from "it probably happened."

---

## Change: `give`/`blessed` accept an optional player target — 2026-07-28 (v0.3.0)

Merged to `main` from branch `claude/angry-pare-34f213` and released as **`v0.3.0`** (minor bump
from `0.2.1` for a backward-compatible feature). `pom.xml` is `0.3.0`; the releasable JAR is
`copper-kingdom-0.3.0.jar`.

**What changed.** `/copperkingdom give <item> [player]` and `/copperkingdom blessed <weapon>
[player]` now accept an optional target. With a target present the sender may be the console (or
another plugin dispatching as console); without one, a player sender still self-gives and a console
sender gets a friendly "Console must specify a target player!" instruction instead of the old
"This command can only be used by players!" dead end. This mirrors the sibling pattern
(`/curse trigger <mechanic> [player]`, `/gfbread give <type> <player> <amount>`). New
`org.xpfarm.copperkingdom.util.PlayerLookup` is a per-plugin duplicate of the ecosystem helper
(Floodgate-prefix-aware resolution + who-is-online failure message). Tab-completion now suggests
online player names at the target position for `give` and `blessed`.

- **Gate 4 (compatibility).** Compiles Java 25 / Paper 26.1.2 build 74 (`[debug release 25]`; the
  dead `<source>/<target>21</target>` in `pom.xml` is overridden by `<maven.compiler.release>25`).
  No new dependency, no `plugin.yml` `depend`/`softdepend` change. `api-version` left at `'1.21'`
  — **not** raised in this change; it remains the follow-up the backfill already records. Geyser
  relevance: `PlayerLookup` exists specifically because Bedrock/Floodgate accounts carry a `.`
  username prefix and Bedrock clients get no tab-completion, so console/operator resolution of a
  Bedrock target is handled and its failure names who is online.
- **Gate 5 (external services).** Not applicable — no external integration added.
- **Gate 6 (tests + build).** `mvn --batch-mode --no-transfer-progress clean verify` → **BUILD
  SUCCESS, 15 tests, 0 failures**. This repo previously had **no `src/test` and no Surefire**;
  `maven-surefire-plugin 3.1.2` was added (without it JUnit 5 is silently skipped and the build is
  a false green) and three test classes added: `PlayerLookupTest` (candidate list + failure
  message), `CopperKingdomCommandTest` (the four recipient-routing cases: self-give, give-to-other,
  console-with-target, console-without-target), and `PluginDescriptorTest` (SnakeYAML parse +
  every declared command/permission the code looks up). Shaded JAR inspected:
  `target/copper-kingdom-0.3.0.jar` embeds a correct `plugin.yml` (version resolved, `api-version`
  a quoted string, all five permissions), contains the new `PlayerLookup`/`CopperKingdomCommand`
  classes, and bundles no server API or SnakeYAML.
- **Gate 7a (single-plugin runtime).** Booted via `scripts/test-stack.sh up` on a fresh disposable
  Legendary stack: Paper `Done (19.080s)`, real handshake `Paper 26.1.2 | protocol 775`,
  `CopperKingdom` **green/enabled** alongside floodgate, Geyser-Spigot, ViaVersion. Exercised the
  new console paths over RCON — all clean, no exceptions in logs:
  - `copperkingdom give copper_sword` (console, no target) → `Console must specify a target player!`
    + usage. **This is the bug the change fixes.**
  - `copperkingdom give copper_sword Notch` (console, target, nobody online) → `No player matches
    'Notch'; no players are online.` (resolve path runs cleanly).
  - `copperkingdom blessed copper_axe Notch` → same resolve path for `blessed`.
  - `copperkingdom give bogus_item Notch` → resolve runs first; friendly no-player message.

  **Not reached here (needs a real client — gate 12 play-test obligation):** the self-give and
  give-to-an-*online*-player success paths (item actually created and added to a live inventory),
  the cross-player received-a-gift notification, and tab-completion of online names — no client
  joins this headless stack by design. These are the only behaviors this change adds that a client
  is required to observe.
- **Gate 8b/9 (CI + release).** Merged to `main` (fast-forward `7309bcf..87a4b9d`); the main-branch
  Actions run for that commit was **green before tagging** (`completed/success`, run 30381575631).
  Tagged `v0.3.0` on that exact commit; the tag run built and published the release
  (`completed/success`, run 30381673210). Release `v0.3.0` is non-draft, non-prerelease, with
  exactly two assets — `copper-kingdom-0.3.0.jar` (matches updater regex
  `^copper-kingdom-[0-9].*\.jar$`) and `SHA256SUMS.txt`, **no `original-*` JAR** — and
  `sha256sum --check SHA256SUMS.txt` reported `copper-kingdom-0.3.0.jar: OK`.
- **Known pre-existing gap carried forward (NOT introduced by this change):** the full
  plugin-wide Geyser/Floodgate/ViaVersion Bedrock-safety review (§4, third box) was never done for
  `0.2.1` and is still not done — only the new give/blessed target path was reviewed (hence
  `PlayerLookup`). This release does not close that gap; it remains a gate-4/gate-12 follow-up.

## 1. Scope — NOT RECORDED

- [ ] Status is explicitly recorded as active, experimental, or excluded. **NOT RECORDED at the
      time.** `active` is asserted here from the plugin's presence in the updater manifest
      (`minecraft-plugin-updater/plugins.json`) and in the Active Plugin Releases table of
      `xpfarm-plugin-toolkit/CURRENT_STATE.md`. No scoping decision was ever written down.
- [ ] Purpose, commands, events, permissions, configuration, persistence, and acceptance checks are
      defined. **NOT RECORDED — predates the checklist process.** No requirements interview was
      run and no acceptance checks were ever defined for any released version. The command and
      permission surface below is **read out of `src/main/resources/plugin.yml` today**; it is a
      description of what shipped, not a specification anyone wrote or signed off.
- [ ] Known limitations and any intentionally withheld gates are recorded. **NOT RECORDED** for
      any released version. The gaps known *as of this backfill* are listed under Known gaps.

### Commands and permissions — observed from `src/main/resources/plugin.yml`

| Command | Usage | Permission | Aliases |
| --- | --- | --- | --- |
| `/copperkingdom` | `/copperkingdom <give\|blessed\|test\|reload\|help> [args]` | `copperkingdom.use` | `ck` |

Permissions declared: `copperkingdom.use`, `copperkingdom.give`, `copperkingdom.blessed`,
`copperkingdom.test`, `copperkingdom.reload` — all `default: op`.

`description:` reads "Copper-based weapons with mythic lore mechanics including healing, grounding,
and storm interactions". Events, persistence, and configuration semantics are **not documented
anywhere in this repository** beyond `src/main/resources/config.yml` itself and were not audited
here.

### Known gaps (as of this backfill)

- No unit tests exist in the released tree: `src/test` is **absent**.
- No acceptance criteria exist against which any release could be judged.
- Runtime evidence covers **load and enable only** (gate 7a) — no command, event, permission,
  persistence, or reload behavior has ever been exercised on a stack for this plugin.

## 2. Repository — PARTIAL (observed)

- [x] Repository is `carmelosantana/minecraft-copper-kingdom` with an SSH `origin` and `main`
      branch. **Observed** via `git remote -v`:
      `origin git@github.com:carmelosantana/minecraft-copper-kingdom.git`. Local branches include
      `main`; this file is committed on `test/docker-rig-consolidation`, branched off `main`.
- [ ] Existing user-owned worktree changes were identified and preserved. **NOT RECORDED as a
      gate.** Observed today: `git status --short --branch` reports a clean tree on
      `test/docker-rig-consolidation`. Also observed: a **nested, git-ignored worktree** at
      `.claude/worktrees/jolly-clarke-6b8c39/` containing its own `src/`, `docker-compose.yml`, and
      a `src/test/java/.../NearbyBlockCacheTest.java` that the tracked tree does **not** have. That
      worktree belongs to some other session and was **not inspected, evaluated, or touched** by
      this backfill.
- [ ] No `herobrinesystems` references remain in source, metadata, workflows, remotes, or
      documentation. **PARTIALLY CHECKED, not a formal audit.** A case-insensitive grep of the
      working tree run on 2026-07-21 returned **zero hits**. Scope limits: it excluded `target/`,
      `.git/`, `releases/`, and `server/`, and it therefore says **nothing about git history**.

## 3. Metadata — PARTIAL (observed)

- [x] AGPL-3.0-or-later `LICENSE` and Maven license metadata are present and consistent.
      **Observed:** `LICENSE` begins "GNU AFFERO GENERAL PUBLIC LICENSE / Version 3, 19 November
      2007"; `pom.xml` declares `<name>GNU Affero General Public License v3.0 or later</name>`.
- [x] `https://xpfarm.org` metadata and Carmelo Santana author metadata are present. **Observed:**
      `pom.xml` `<url>https://xpfarm.org</url>`; `plugin.yml` `author: Carmelo Santana` and
      `website: https://xpfarm.org`.
- [ ] `play.xpfarm.org` is recorded as the public Minecraft server hostname where server identity
      is documented. **NOT PRESENT.** A grep of the working tree on 2026-07-21 found **no**
      `play.xpfarm.org` reference anywhere in this repository.
- [x] New work uses the `org.xpfarm` Maven group. **Observed:** `<groupId>org.xpfarm</groupId>`,
      and the main class is `org.xpfarm.copperkingdom.CopperKingdom`. Group and package agree.
- [x] Repository slug, artifact, releasable JAR, updater destination, and `plugin.yml` names are
      consistent. **Observed:** slug `copper-kingdom`, artifact `copper-kingdom`, JAR
      `copper-kingdom-0.2.1.jar`, updater destination `copper-kingdom.jar`, `plugin.yml` name
      `CopperKingdom`. The manifest `asset_regex` `^copper-kingdom-[0-9].*\.jar$` matches the JAR
      name.
- [ ] No secrets committed in source, defaults, tests, logs, history, or documentation.
      **NOT AUDITED.** No secret scan was run for this backfill. The plugin declares no external
      service, so there is no credential it would need — but that is an argument, not a scan.

**Observed drift note:** `pom.xml` sets `<maven.compiler.release>25</maven.compiler.release>` but
the `maven-compiler-plugin` block also carries `<source>21</source>`. Both are present in the same
POM. Which one wins was **not investigated** here.

## 4. Compatibility — PARTIAL

- [x] Java 25/Paper 26.1.2 build 74 compile succeeds and `plugin.yml` uses `api-version: '1.21'`.
      **Real evidence.** The shared-rig migration ran `mvn clean verify` on this repo: "Maven
      `clean verify` → BUILD SUCCESS, produced `target/copper-kingdom-0.2.1.jar`"
      (`xpfarm-plugin-toolkit/.superpowers/sdd/task-6-report.md`). `pom.xml` depends on
      `io.papermc.paper:paper-api:26.1.2.build.74-stable` (`provided`); `plugin.yml` declares
      `api-version: '1.21'`.
- [x] Hard dependencies, soft dependencies, optional APIs, and load ordering were reviewed and
      declared. **Observed:** `plugin.yml` declares no `depend`, `softdepend`, `loadbefore`, or
      `libraries`. Non-test POM dependencies are exactly `paper-api` at `provided` scope. Nothing
      is bundled at runtime.
- [ ] Geyser/Floodgate/ViaVersion review covers Bedrock-safe input, UI, inventory, identity, and
      protocol behavior. **NEVER PERFORMED — NOT RECORDED.** No Bedrock-safety review of this
      plugin's input handling, inventory/UI surface, or identity handling exists. The gate 7a boot
      shows CopperKingdom *coexisting* with Geyser, Floodgate, and ViaVersion on one server; that
      is not a review and proves nothing about Bedrock behavior.

## 5. External services — NOT APPLICABLE

- [x] External integrations are disabled by default or require explicit configuration and have
      bounded timeouts. **Not applicable** — no external integration. `pom.xml` has no HTTP client
      dependency; `plugin.yml` declares no soft dependency.
- [x] Ollama/Umami-style external endpoints are optional and failure-tolerant. **Not applicable.**
- [x] Endpoint failure cannot fail server/plugin startup, and diagnostics redact secrets.
      **Not applicable.**

## 6. Tests and build — PARTIAL

- [ ] Unit tests cover separable logic, configuration, serialization, permissions, and failure
      paths. **NONE EXIST.** `src/test` is absent from the tracked tree; `mvn verify` therefore
      runs zero tests. (A test file exists inside the unrelated ignored worktree noted in gate 2;
      it is not part of this repository's tracked source and does not count.)
- [x] `mvn --batch-mode --no-transfer-progress clean verify` succeeds. **Real evidence**, quoted
      from `task-6-report.md`: "Maven `clean verify` → BUILD SUCCESS, produced
      `target/copper-kingdom-0.2.1.jar`". Note this is a build success with **no test coverage
      behind it**.
- [ ] The releasable JAR and embedded `plugin.yml` were inspected; `original-*` JARs are excluded.
      **NOT RECORDED.** No one has ever unzipped and inspected this plugin's built JAR or its
      embedded `plugin.yml`, and no bytecode-version check exists. What *is* observed: `pom.xml`
      configures `maven-shade-plugin`, and `.github/workflows/build.yml` filters
      `! -name 'original-*'` on the checksum, artifact-upload, and release-upload steps — so an
      `original-*` JAR cannot reach a release, though one may exist on disk after a local build.

## 7. Matrix

### 7a — single-plugin runtime verification — PARTIAL (real evidence, narrow scope)

Evidence source: **this effort's shared test rig** (`xpfarm-plugin-toolkit/bin/xpfarm-test-stack`),
a disposable fresh-volume Legendary stack, recorded verbatim in
`xpfarm-plugin-toolkit/.superpowers/sdd/task-6-report.md`. That report does not state its own date;
the sibling `task-4-report.md` dates the same consolidation effort **2026-07-20**.

- [x] Paper, Geyser, Floodgate, and ViaVersion start successfully together, with the plugin loaded
      **and enabled**. **VERIFIED.** Three independent observations, quoted exactly:

      Paper's own completion line:

      ```
      minecraft-1  | >....[K[17:00:59 INFO]: Done (19.232s)! For help, type "help"
      ```

      A **real Minecraft protocol handshake** against the Java port — not a bare TCP connect:

      ```
      verifying the Java port actually serves Minecraft...
      MOTD: "A Minecraft Server"
      VERSION: Paper 26.1.2 | protocol 775
      PLAYERS: 0 / 20
      ```

      RCON `plugins`, captured raw with `cat -v` so the `§` colour bytes are visible as `M-BM-'`:

      ```
      AUTH OK
      $ plugins
      M-BM-'xM-BM-'3M-BM-'4M-BM-'9M-BM-'fM-BM-'dM-BM-'aM-bM-^DM-9 M-BM-'fServer Plugins (4):
      M-BM-'xM-BM-'eM-BM-'dM-BM-'8M-BM-'1M-BM-'0M-BM-'6Bukkit Plugins:
       M-BM-'8- M-BM-'aCopperKingdomM-BM-'r, M-BM-'afloodgateM-BM-'r, M-BM-'aGeyser-SpigotM-BM-'r, M-BM-'aViaVersion
      ```

      `CopperKingdom` is prefixed `M-BM-'a` = `§a` = **green = enabled**, not merely listed. The
      header count `(4)` matches the four names listed (CopperKingdom, floodgate, Geyser-Spigot,
      ViaVersion), so no line was dropped from the capture. The report's own conclusion: "Despite
      ~12 months broken by the compose typo, CopperKingdom 0.2.1 loads and enables cleanly on a
      real stack — its onEnable() does not throw."

      Companion component versions were **not** recorded per-plugin in this report beyond what the
      `plugins` line shows; no Geyser/Floodgate/ViaVersion version strings are available for this
      specific run.

- [ ] Java and Bedrock smoke tests cover joins plus commands, events, permissions, persistence, and
      reloads. **NOT DONE — neither side.** No client ever joined. No `/copperkingdom` subcommand
      was ever dispatched, on this run or any other. Load-and-enable is the entire behavioral
      claim; nothing about what the plugin *does* has been observed.
- [ ] Public deployment smoke tests verify `play.xpfarm.org` reaches the intended entry points.
      Belongs to gate 11; **NOT DONE**.
- [x] Ollama and Umami unavailable-endpoint tests. **Not applicable** — no external integrations.

**Why this gate previously had no evidence at all.** This repository's former
`docker-compose.yml` bind-mounted `./target/copper-kingdom-0.1.1 .jar` — with a **space before
`.jar`**. Docker silently creates an empty *directory* at a missing bind-mount source, so the
plugin was never delivered and the stack still came up looking healthy. Per
`xpfarm-plugin-toolkit/CURRENT_STATE.md` that typo dates to **2025-07-18** and "survived roughly
twelve months". Any local "it works" impression formed from that compose file between then and the
2026-07-20 rig migration was worthless. The compose file has since been deleted in favour of
`scripts/test-stack.sh`, which mounts the newest `target/*.jar` and **asserts** the plugin is
enabled.

### 7b — ten-plugin ecosystem matrix — PASSED, but recorded elsewhere and not re-run here

Not run by this backfill. `xpfarm-plugin-toolkit/CURRENT_STATE.md` records an
**Ecosystem Matrix Run (2026-07-19) — PASSED 11/11** on a fresh-volume Legendary stack, installing
every plugin through the one-shot updater from published release assets. Its row for this plugin:

| Plugin | Installed | Enabled in log | Result |
|---|---|---|---|
| Copper Kingdom | 0.2.1 | CopperKingdom | PASS |

That run reported `Done (18.076s)`, zero SEVERE or exception lines, and that each installed JAR's
SHA-256 matched its published `SHA256SUMS.txt` digest. It is cited, not reproduced; the primary
record is `CURRENT_STATE.md`. That document also states the matrix involved **no client join**, so
it too proves coexistence, not correct in-game behavior.

### 7b — ecosystem matrix (12 plugins) — PASSED 2026-07-21

Trigger: the updater manifest changed — Timber Blast `v1.0.0` was enrolled
(`carmelosantana/minecraft-plugin-updater` commit `6065b03`), taking the roster from 11 to 12.

- [x] Fresh-volume Legendary stack test covers all updater-managed plugins. **12/12 PRESENT.**
      Run via the shared rig (`xpfarm-test-stack matrix up --from-releases`) on a fresh volume,
      roster read from the live `plugins.json` rather than a hardcoded list. The rig cross-checks
      the plugin count the server announces against what it parsed, and asserts each plugin is
      **enabled**, not merely listed.
- [x] Each updater-managed plugin's manifest `enabled` value, default state, and expected
      fresh-volume behavior are recorded separately. All 12 entries have `enabled` absent
      (equivalent to `true`) and no `pin`; every one was therefore expected to install and enable,
      and every one did. No entry was disabled, so there is no intentional-absence row this run.
- [x] Paper, Geyser, Floodgate, and ViaVersion start successfully together.
      Paper reached `Done (15.543s)! For help, type "help"`; the Java port answered a real
      protocol handshake reporting `Paper 26.1.2 | protocol 775`, `PLAYERS: 0 / 20`. Companions:
      Geyser-Spigot 2.11.0-SNAPSHOT, floodgate 2.2.5-SNAPSHOT, ViaVersion 5.11.0.
- [ ] Java and Bedrock smoke tests cover joins. **Not performed — no client attaches to this
      stack by design.** Per `PLUGIN_LIFECYCLE.md` §7 this is not a blocker; client behavior is a
      tracked gate-12 play-test obligation, not a matrix result.
- [x] `play.xpfarm.org` reaches the intended Java and Bedrock entry points.
      Read-only production check, separate from the disposable stack: DNS `168.231.74.113`;
      Java `25565` answered a real handshake (`Paper 26.1.2 | protocol 775`, 1 player online);
      Bedrock UDP `19132` reachable.
- [x] Ollama and Umami unavailable-endpoint tests keep the server and plugins available.
      Neither service exists in this stack, so this is the negative path by construction. Both
      self-disabled cleanly: `Ollama integration is disabled; no API client or listeners were
      started.` and `Umami analytics is disabled; no tracking listeners or network clients were
      started.` Server stayed healthy (`list` responded) with all 12 enabled.

This plugin's row: the updater reported `CopperKingdom: installed v0.2.1` from the published release
asset and Paper enabled it alongside the other 11. `--from-releases` was used deliberately — it
installs the real published assets through the real updater, so this is what production installs.

Co-resident: AguaDeFlorida 2.0.0, TheCurse 0.2.2, DeathDepot 1.1.1, ElectricFurnace 0.2.1, GlutenFreeBread 1.1.3, Ollama 0.2.1, StarterPack 1.1.2, TimberBlast 1.0.0, Umami 1.1.1, WildWeatherUpdate 1.0.2, WorldCRUD 1.1.2.

Zero exceptions, SEVERE lines, or enable failures attributable to any plugin. No secrets in any
log line. Stack torn down with `matrix down`; lease released, no orphaned containers.

## 8. CI/CD — PARTIAL (observed)

- [x] Identical standard plugin Actions workflow is installed. **Observed:**
      `.github/workflows/build.yml` is **byte-identical** to the workflow in `death-depot`,
      `ollama`, `umami`, and `curse` — md5 `df37a4e433a45b4cc999e14bb5997184` on all five, checked
      2026-07-21. It triggers on `push` to `main`, `push` of `v*` tags, `pull_request` to `main`,
      and `workflow_dispatch`; builds with `temurin` Java `25`; runs
      `mvn --batch-mode --no-transfer-progress clean verify`; writes bare-filename `SHA256SUMS.txt`;
      and uploads release assets only for `refs/tags/v`.
- [x] Successful main Actions run is recorded before tagging. **RECORDED for `v0.3.0`
      (2026-07-28).** The main-branch run for commit `87a4b9d` completed `success` (run
      30381575631) and was confirmed green via `gh run list` **before** the `v0.3.0` tag was
      created and pushed — the ordering the box requires. (For `v0.2.1` and earlier this ordering
      was never recorded; only the `v0.3.0` release carries this evidence.)
- [x] Workflow permissions contain no broader access than the documented contract. **Observed:**
      the workflow declares exactly `permissions: contents: write` at the top level, with no
      job-level escalation, and the only token used is `GH_TOKEN: ${{ github.token }}` for
      `gh release`. This is the same block as every sibling repo (identical file).

## 9. Release — `v0.3.0` published and fully verified 2026-07-28

- [x] Semantic version matches the POM, plugin metadata, and `v<version>` tag. **Verified for
      `v0.3.0`:** `pom.xml` `<version>0.3.0</version>`; tag `v0.3.0` created on commit `87a4b9d`;
      `plugin.yml` uses `version: '${project.version}'`, and the release JAR's embedded `plugin.yml`
      resolves to `0.3.0`. Tags present: `v0.1.1`, `v0.2.0`, `v0.2.1`, `v0.3.0`.
- [x] Successful tag Actions run and GitHub release are recorded. **Verified via GitHub:** tag run
      30381673210 completed `success`; release `v0.3.0` is non-draft, non-prerelease, authored by
      `github-actions[bot]`.
- [x] Release contains exactly one updater-matching JAR plus `SHA256SUMS.txt` and no `original-*`
      JAR. **Verified:** `gh release download v0.3.0` produced exactly `copper-kingdom-0.3.0.jar`
      (matches `^copper-kingdom-[0-9].*\.jar$`) and `SHA256SUMS.txt` — no `original-*` present.
- [x] Downloaded release assets pass `sha256sum --check SHA256SUMS.txt`. **Verified:**
      `copper-kingdom-0.3.0.jar: OK`.

## 10. Updater — enrolled; v0.3.0 pickup dry-run verified 2026-07-28

- [x] Updater manifest covers repository, destination, anchored asset regex, legacy globs, enabled
      state, and optional pin. **Observed** in `minecraft-plugin-updater/plugins.json`:

      ```json
      {"name": "Copper Kingdom", "repo": "carmelosantana/minecraft-copper-kingdom", "destination": "copper-kingdom.jar", "asset_regex": "^copper-kingdom-[0-9].*\\.jar$", "legacy_globs": ["copper-kingdom-[0-9]*.jar"]}
      ```

      The regex is anchored at both ends. `enabled` is **absent, which means true**. There is **no
      version pin** — the entry follows the latest non-prerelease release, so **`v0.3.0` is picked
      up with no manifest change**. `plugins.json` re-validated (`python3 -m json.tool`) and the
      updater's own suite passed (`python3 -m unittest discover -s tests` → 11 tests OK). No
      manifest commit was made or needed this pass.
- [ ] Fresh install, upgrade, no-op, legacy archival, endpoint failure, and checksum failure
      behaviors pass. **PARTIAL.** *Fresh install* confirmed for this entry via the disposable
      dry-run below — `[plugin-updater] Copper Kingdom: would install v0.3.0`, no checksum/download
      error. The install/no-op/backup/legacy-archival/checksum branches are covered generically by
      the updater's 11 passing unit tests, but the five non-fresh-install behaviors were **not
      injected per-plugin** for this entry this pass.
- [x] Updater dry-run uses a disposable directory and never a production plugin directory.
      **DONE.** `python3 updater.py --manifest plugins.json --plugins-dir
      /tmp/minecraft-plugin-updater-dry-run --dry-run`; the production `/minecraft` volume was never
      referenced. Result: Copper Kingdom would install `v0.3.0`; run ended `all managed plugins are
      current`.
- [ ] Failure retains the installed JAR and default fail-open behavior permits Minecraft startup.
      **NOT re-run per-plugin.** Fail-open is a documented updater property and is exercised by the
      updater's unit suite, not injected against this specific entry this pass.

## 11. Deployment — NOT RECORDED

- [ ] Dokploy redeployment notes identify the full recreation used to rerun the one-shot updater.
      **NOT RECORDED.**
- [ ] Updater completion, Minecraft startup, destination JAR, and stack/plugin logs were inspected.
      **NOT RECORDED.**
- [ ] No production plugin hot reload was used. **UNKNOWN** — no deployment record exists for this
      plugin at any version.

No deployment was performed by this backfill, and this workstation has no Dokploy access, so no
production log could be inspected even in principle. Whether `v0.2.1` is live on `play.xpfarm.org`
is **not established by anything in this repository**.

**Rollback:** untested. The prior tags are `v0.2.0` and `v0.1.1`; reverting the updater to a pin on
either is the mechanical path, but no rollback has ever been rehearsed for this plugin.

## 12. Handoff — PARTIAL

- [ ] Current-state documentation refreshed with release, CI, updater, deployment, and local
      pending state. **NOT DONE by this backfill** — `xpfarm-plugin-toolkit/CURRENT_STATE.md` was
      deliberately left untouched. It already flags this repo as one of four carrying no gate 7a
      checklist record; that flag is now stale in this repo's favour and should be updated by
      whoever owns that document.
- [x] Known limitations, skipped checks, migration notes, rollback guidance, and follow-up owner
      are recorded. This file is that record. Owner: Carmelo Santana.
- [x] Evidence distinguishes source commit, published tag/release, updater state, and deployed
      state without exposing secrets. Source: `test/docker-rig-consolidation`, **local and
      unpushed**. Published: `v0.2.1`. Updater: enrolled, unpinned, enabled. Deployed: **unknown**.

**Follow-ups, in priority order:**

1. Exercise the plugin's actual behavior on a stack — `/copperkingdom` subcommands, permissions,
   config reload. Gate 7a currently proves only that `onEnable()` does not throw.
2. Add unit tests; the repository has none.
3. Perform the Geyser/Floodgate/ViaVersion Bedrock-safety review (gate 4), which has never been
   done.
4. Inspect the published `v0.2.1` release assets directly (gate 9) and run a secrets scan (gate 3).
5. Establish and record the deployed state (gate 11).

## Release log — v0.4.0 (2026-12-13, Paper 26.3 security and CPU pass)

- **Scope.** Retarget to Paper 26.3 (paper-api `26.3.build.273-stable`, `api-version: '26.3'`;
  26.1.2 unsupported since 2026-07-26), fixes from the Codex Sol 5.6 / Daybreak Blue security
  review (see this repo's commit log), and workflow actions pinned to commit SHAs.
- **Gate 6.** `mvn clean verify` on Java 25.0.3: Tests run: 21, Failures: 0, Errors: 0, Skipped: 0, BUILD SUCCESS.
- **Gate 7a/7b.** Full-roster `xpfarm-test-stack matrix up --from-local` on Paper 26.3
  (protocol 777): 23/23 PRESENT, no plugin errors in the boot log. Idle and synthetic-load
  JFR profiles via `tools/xpfarm-cpu-profile`; tick time 0.1 ms. No client join was performed.
- **Gate 8b/9.** Main run `49170940930` completed/success; tag run
  `49171449037` completed/success; assets are exactly one JAR plus `SHA256SUMS.txt`, no
  `original-*`; `sha256sum --check`: `copper-kingdom-0.4.0.jar: OK`.
- **Published as a prerelease on purpose.** Production reported Paper 26.2 on 2026-12-13, and a
  26.3 `api-version` will not load there. The updater follows the latest *stable* release, so
  production keeps the previous version until the operator moves the server to 26.3 and the
  release is flipped with `gh release edit v0.4.0 --prerelease=false --latest`.
