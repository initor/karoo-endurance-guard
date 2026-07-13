# ADR 0002 — Gradle Wrapper and Kotlin DSL

- Status: Accepted
- Date: 2026-07-13

## Context

Karoo extensions are Android applications and the official SDK/template use
Gradle. Alternative Android build systems would add integration and IDE cost
without value at this project scale.

## Decision

Use the checked-in Gradle Wrapper as the canonical build system. Use Kotlin
DSL and Kotlin source only. Use `just` only as a command facade.

Preserve the official template toolchain for the first physical-device build,
except for updating `karoo-ext` to `1.1.9`.

## Consequences

- standard Android/Karoo compatibility;
- reproducible local and CI commands;
- no Java or Groovy source/build files;
- toolchain modernization occurs later in an isolated change.
