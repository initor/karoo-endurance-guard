# 04 — Build toolchain, dependencies, and credentials

## Canonical build system

Gradle Wrapper is the canonical build system. Build scripts MUST use Gradle
Kotlin DSL.

Allowed:

```text
build.gradle.kts
settings.gradle.kts
gradle/libs.versions.toml
```

Not allowed:

```text
build.gradle
settings.gradle
Java source files
```

`just` is a human-facing command facade, not a replacement build system.

## First-device-build baseline

Preserve the official template baseline for the first physical-device build:

| Component | Required bootstrap value |
|---|---:|
| Gradle Wrapper | `8.6` |
| Android Gradle Plugin | `8.2.2` |
| Kotlin plugin | `2.0.0` |
| Gradle runtime JDK | `17` |
| Android `compileSdk` | `34` |
| Android `targetSdk` | `34` |
| Android `minSdk` | `23` |
| App Java/Kotlin bytecode target | `1.8` |
| Karoo extension SDK | `1.1.9` |

The bootstrap task MUST update `karoo-ext` from the template's older version
to `1.1.9` and MUST NOT combine that change with an AGP, Kotlin, Gradle,
Compose, or Android SDK migration.

A later, isolated ADR and pull request may modernize the toolchain after a
debug APK runs on a physical Karoo.

## Version catalog

All third-party dependency and plugin versions SHOULD remain in
`gradle/libs.versions.toml`.

Add a Kotlin/JVM plugin alias for `:engine`. Do not duplicate the Kotlin
version in the module build file.

The Karoo dependency MUST appear only in `:app`.

## Initial dependency policy

### Required

- `io.hammerhead:karoo-ext:1.1.9` in `:app`;
- existing template AndroidX and Compose dependencies;
- Kotlin test support in `:engine`.

### Deferred

Do not add these during bootstrap:

- coroutines solely for architecture preference;
- JSON serialization;
- DataStore;
- Room;
- Hilt or Koin;
- Retrofit or OkHttp;
- Firebase;
- a logging framework;
- a mocking framework;
- charting libraries;
- nutrition or weather APIs.

A dependency requires a concrete use case, a license check, and placement in
the smallest possible module.

## GitHub Packages authentication

The Karoo SDK is public, but its GitHub Packages Maven registry requires
authentication.

Local developers SHOULD put credentials in the user-level file:

```properties
# ~/.gradle/gradle.properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_CLASSIC_PAT_WITH_READ_PACKAGES
```

The token SHOULD be a GitHub personal access token (classic) with only
`read:packages` unless GitHub requires an additional scope for the account's
specific policy.

Environment-variable fallback is allowed:

```bash
export USERNAME="$GITHUB_USER"
export TOKEN="$GITHUB_PACKAGES_READ_TOKEN"
```

Credentials MUST NOT be stored in:

- repository `gradle.properties`;
- `settings.gradle.kts`;
- `local.properties`;
- shell scripts;
- CI logs;
- issue comments.

The existing repository setup must use lazy Gradle providers so
credential-independent tasks can still run when the token is absent.

## `justfile` contract

Required recipes:

```make
default:
    @just --list

test:
    ./gradlew --no-daemon :engine:test

lint:
    ./gradlew --no-daemon :app:lintDebug

apk:
    ./gradlew --no-daemon :app:assembleDebug

check:
    ./gradlew --no-daemon :engine:test :app:lintDebug :app:assembleDebug

clean:
    ./gradlew --no-daemon clean
```

An `install` recipe MAY be added only if it uses the standard Android install
task and does not assume that a device is connected.

## Reproducibility

- Always invoke `./gradlew`, not `gradle`.
- Check in the Gradle Wrapper JAR and properties from the trusted template.
- Keep dependency repositories in `settings.gradle.kts`.
- Do not use dynamic versions such as `1.+`, `latest.release`, or unpinned Git
  dependencies.
- CI MUST use JDK 17.
