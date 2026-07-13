# 00 — Specification index and precedence

## Purpose

These documents define the bootstrap contract for the open-source
**Endurance Guard** Karoo extension.

## Precedence

When documents conflict, use this order:

1. Explicit user instruction in the current session.
2. `CLAUDE.md`.
3. Accepted ADRs in `docs/adr/`.
4. Numbered specifications in this directory, lower number first.
5. Existing template code.
6. Claude Code's default preferences.

A conflict MUST be reported rather than silently resolved.

## Scope boundary

This specification package covers:

- repository identity and visibility;
- build system and dependency baseline;
- code and module layout;
- initial pure Kotlin domain contracts;
- minimal Karoo extension integration;
- test strategy;
- CI security;
- future release/publication contract;
- phased implementation.

It deliberately does **not** specify the production fueling, hydration,
electrolyte, cardiac-drift, or durability algorithms. Those require a
separate evidence and calibration specification after the bootstrap and
physical-device spike.

## Vocabulary

- **App**: the Android application installed on a Karoo.
- **Extension**: the `KarooExtension` service and Karoo-visible capabilities.
- **Engine**: deterministic pure Kotlin domain logic.
- **Adapter**: code translating Karoo/Android events into engine events.
- **Bootstrap**: repository and architecture foundation, not a usable coaching
  product.
- **Physical validation**: testing on Wayne's Hammerhead Karoo with the paired
  SRAM Force AXS power meter and normal cycling sensors.
