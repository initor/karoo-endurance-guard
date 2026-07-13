# Endurance Guard for Karoo

> **Status: pre-alpha.** Nothing here has been validated on a physical Karoo
> yet. There is no fueling, hydration, or electrolyte guidance in this build.

Open-source, offline-first fueling, hydration, and durability guidance for
Hammerhead Karoo.

Endurance Guard is an independent open-source project and is not affiliated
with or endorsed by Hammerhead, SRAM, or Cervélo.

## What exists today

- `:engine` — pure Kotlin/JVM domain core: immutable ride events, a
  deterministic `reduce(state, event)` transition, explicit missing-sensor
  handling, and an exact intake ledger. No Android, no Karoo SDK, no I/O,
  no clocks. Recorded events replay to identical state.
- `:app` — a minimal Android/Karoo extension shell: the
  `EnduranceGuardExtension` service, a placeholder `fuel-status` ride field
  (reports "not available"; it makes no recommendation), and a small Compose
  status screen.

The production recommendation algorithms are intentionally absent; they
require a separate evidence and calibration specification. See
`docs/spec/00-index.md` for the full contract and `docs/adr/` for accepted
decisions.

## Building

Prerequisites:

- JDK 17 (see `.java-version`)
- GitHub Packages credentials for the Karoo SDK (below)
- optionally [`just`](https://github.com/casey/just) as a command facade

```bash
just check     # engine tests + app lint + debug APK
just test      # ./gradlew --no-daemon :engine:test
just lint      # ./gradlew --no-daemon :app:lintDebug
just apk       # ./gradlew --no-daemon :app:assembleDebug
just clean
```

The canonical commands behind the facade:

```bash
./gradlew --no-daemon :engine:test
./gradlew --no-daemon :app:lintDebug :app:assembleDebug
```

`:engine:test` needs no credentials.

### Karoo SDK credentials

`karoo-ext` is public but served from GitHub Packages, which always requires
authentication. Put a GitHub username and a personal access token (classic)
with only `read:packages` scope in your **user-level** Gradle properties —
never in files tracked by this repository:

```properties
# ~/.gradle/gradle.properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_CLASSIC_PAT_WITH_READ_PACKAGES
```

Environment variables `USERNAME` and `TOKEN` work as a fallback.

## Architecture

```text
Karoo event stream → KarooEventAdapter (:app) → reduce(state, event) (:engine)
```

The engine owns meaning; the app owns I/O. Karoo SDK types never cross into
the engine, and the engine never reads a clock, file, preference, or network.

## Privacy

Offline-first, by contract: no telemetry, no analytics, no accounts, no
network permission. Ride and health data never leave the device.

## License

[Apache-2.0](LICENSE). Based on the official
[karoo-ext-template](https://github.com/hammerheadnav/karoo-ext-template)
from Hammerhead.
