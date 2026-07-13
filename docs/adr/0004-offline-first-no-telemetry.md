# ADR 0004 — Offline first and no telemetry

- Status: Accepted
- Date: 2026-07-13

## Context

The app processes exercise and potentially health-adjacent data during rides.
Network dependence and hidden telemetry would increase reliability, privacy,
and maintenance costs.

## Decision

Bootstrap and MVP are offline-first. Do not request network permission, add
analytics, create accounts, or upload ride/profile data.

## Consequences

- reliable operation without phone/data connectivity;
- smaller privacy and security surface;
- no remote observability by default;
- diagnostics rely on local, user-controlled logs and reproducible fixtures.
