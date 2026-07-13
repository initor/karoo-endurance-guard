# Claude Code bootstrap task

Implement the repository bootstrap defined by this repository's
specifications.

## Required procedure

1. Read `CLAUDE.md`.
2. Read all files under `docs/spec/` in numeric order.
3. Read all files under `docs/adr/`.
4. Inspect the current repository and confirm that it originated from
   `hammerheadnav/karoo-ext-template`.
5. Verify that the `origin` remote points to
   `https://github.com/initor/karoo-endurance-guard` (SSH form is also
   acceptable). Use the fixed namespace and application ID
   `io.github.initor.karoo.enduranceguard` from
   `docs/spec/01-project-identity.md`. Stop and report a mismatch rather
   than silently choosing a different identifier.
6. Present a concise implementation plan in the terminal before editing.
7. Implement only Milestone 0 and Milestone 1 from
   `docs/spec/12-implementation-plan.md`.
8. Run all required checks.
9. Inspect `git diff --check`.
10. Present the completion report required by `CLAUDE.md`.

## Hard constraints

- Kotlin only.
- Gradle Kotlin DSL only.
- Do not upgrade the official template's Gradle Wrapper, Android Gradle
  Plugin, Kotlin plugin, Android SDK levels, Compose dependencies, or JVM
  bytecode target in this task.
- Update `io.hammerhead:karoo-ext` to `1.1.9`.
- Add `:engine` as a pure Kotlin/JVM module.
- Do not implement nutrition or physiology algorithms.
- Do not add networking, telemetry, analytics, accounts, databases, DI
  frameworks, or Google Play Services.
- Do not add release signing or publish a release.
- Do not push to GitHub.
- Never expose package credentials in output.

## Required acceptance checks

```bash
./gradlew --no-daemon :engine:test
./gradlew --no-daemon :app:lintDebug :app:assembleDebug
git diff --check
```

If the app build cannot resolve `karoo-ext` because GitHub Packages
credentials are absent, do not weaken security or commit credentials. Report
the exact setup step from `docs/spec/04-build-toolchain.md`, verify every
credential-independent check, and stop there.
