# ADR 0003 — Two modules and a functional core

- Status: Accepted
- Date: 2026-07-13

## Context

Most product logic should be testable without a Karoo, Android emulator, or
SDK process. Directly coupling recommendation logic to Karoo events would make
replay and regression testing difficult.

## Decision

Bootstrap with two modules:

- `:app` for Android/Karoo/UI/persistence;
- `:engine` for pure deterministic Kotlin domain logic.

Use an event reducer with explicit time and immutable state.

## Consequences

- fast JVM tests;
- deterministic ride replay;
- clear SDK boundary;
- slightly more mapping code in `:app`;
- no framework-heavy domain architecture.
