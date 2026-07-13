# ADR 0005 — Secure CI around GitHub Packages

- Status: Accepted
- Date: 2026-07-13

## Context

`karoo-ext` is public but fetched from GitHub Packages, which requires
authentication. Fork pull requests do not receive repository secrets.
`pull_request_target` can expose secrets if it runs untrusted code.

## Decision

Split CI:

- credential-free `:engine` checks run for every PR;
- Android/Karoo checks run only for trusted repository code or explicit
  maintainer dispatch;
- never execute fork code with secrets through `pull_request_target`.

Try `GITHUB_TOKEN` with `packages: read`; use a minimally scoped classic PAT
secret only if required.

## Consequences

- external fork PRs do not automatically receive a full Android build;
- core logic remains continuously validated;
- package credentials remain protected;
- maintainers must explicitly validate external Android changes.
