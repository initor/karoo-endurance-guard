# Claude Code instructions — Karoo Endurance Guard

Read `docs/spec/00-index.md` and every linked specification before editing
code. Specifications are authoritative. ADRs are immutable unless the user
explicitly requests a replacement ADR.

## Project identity

- Repository: `initor/karoo-endurance-guard`
- Repository URL: `https://github.com/initor/karoo-endurance-guard`
- Namespace/application ID: `io.github.initor.karoo.enduranceguard`
- App display name: `Endurance Guard`
- Extension ID: `endurance-guard`
- License: Apache-2.0
- Status: pre-alpha
- Platform: Hammerhead Karoo
- Language: Kotlin only
- Build files: Gradle Kotlin DSL only

## Non-negotiable architecture rules

1. `:engine` MUST be pure Kotlin/JVM.
2. `:engine` MUST NOT import Android, Compose, `karoo-ext`, DataStore, or a
   networking library.
3. `:app` MAY depend on `:engine`; `:engine` MUST NOT depend on `:app`.
4. All Karoo SDK types MUST be translated at the adapter boundary before they
   reach the engine.
5. The engine MUST be deterministic. It MUST NOT read wall-clock time, system
   time, locale, sensors, files, preferences, or the network.
6. Missing sensor values MUST be represented explicitly and handled without
   crashing.
7. The bootstrap MUST NOT implement physiological, fueling, hydration, or
   electrolyte recommendation algorithms.
8. The bootstrap MUST NOT add a backend, account system, analytics, telemetry,
   crash reporting, advertising, or Google Play Services.
9. Do not add Hilt, Koin, Room, Retrofit, Firebase, or another framework unless
   a later specification explicitly requires it.
10. Do not change `applicationId`, namespace, extension ID, data-type IDs,
    signing identity, or version-code scheme after they are established
    without an ADR.

## Toolchain rules

- Use the checked-in Gradle Wrapper; never require a system Gradle install.
- Use JDK 17 to run Gradle.
- Preserve the official template's Gradle, AGP, Kotlin, compile SDK, target SDK,
  minimum SDK, and bytecode target for the first physical-device build.
- Update only `karoo-ext` to the version required by the specification.
- Use Kotlin source files and `.gradle.kts`; do not add Java or Groovy files.
- Never write credentials into a tracked file.
- Never print secret values in command output.

## Required commands

Prefer the `justfile` facade for humans:

```bash
just check
just test
just apk
just clean
```

The canonical CI commands remain Gradle commands:

```bash
./gradlew --no-daemon :engine:test
./gradlew --no-daemon :app:lintDebug :app:assembleDebug
```

Run the narrowest relevant command after each logical change, then run
`just check` before presenting the final result.

## Git and remote-safety rules

- Do not run `git push`, create a release, create or rotate secrets, change
  repository settings, or publish an APK unless the user explicitly asks.
- Do not use `git push --force`.
- Do not rewrite history.
- Do not use `pull_request_target` to execute pull-request code with secrets.
- Do not commit generated APKs, local SDK paths, keystores, tokens, or
  `local.properties`.
- Keep commits small and conceptually coherent if the user asks for commits.

## Scope for the bootstrap task

Implement only Milestone 0 and Milestone 1 from
`docs/spec/12-implementation-plan.md`:

- rename the official template safely;
- resolve stable identifiers;
- update `karoo-ext` to `1.1.9`;
- add the pure Kotlin `:engine` module;
- add initial domain contracts and deterministic reducer tests;
- add developer commands and CI;
- keep the Android/Karoo extension behavior minimal and compilable.

Do not implement real-time recommendations yet.

## Completion report

At the end, report:

1. every file added, removed, or materially changed;
2. commands run and whether they passed;
3. identifiers chosen;
4. assumptions made;
5. items that still require a physical Karoo;
6. any deviation from the specifications, with a reason.

Do not claim that device behavior works unless it was tested on a physical
Karoo.
