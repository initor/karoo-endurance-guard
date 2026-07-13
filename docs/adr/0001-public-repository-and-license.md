# ADR 0001 — Public repository and Apache-2.0

- Status: Accepted
- Date: 2026-07-13

## Context

The project is intended to be open source and to distribute test APKs and
metadata through GitHub. Creating a private repository and later changing
visibility risks exposing a history that was not maintained as public.

## Decision

Create `karoo-endurance-guard` as public from the first commit. Retain the
official template's Apache License 2.0.

Mark the project pre-alpha until device validation passes.

## Consequences

- all commits and issues are public;
- secrets and private ride data must never enter history;
- users and Hammerhead can inspect source and releases;
- the project receives a permissive license with an explicit patent grant.
