# Karoo Endurance Guard — bootstrap specification

This specification package is checked into
`initor/karoo-endurance-guard` and is intended to be consumed by Claude
Code from the repository root.

## Decision summary

| Item | Decision |
|---|---|
| Repository name | `karoo-endurance-guard` |
| Repository visibility | Public from the first commit |
| Product display name | `Endurance Guard` |
| License | Apache License 2.0 |
| Source template | `hammerheadnav/karoo-ext-template` |
| Language | Kotlin only |
| Build system | Gradle Wrapper with Gradle Kotlin DSL |
| Modules at bootstrap | `:app` and `:engine` |
| Network behavior | Offline-first; no network permission in the bootstrap |
| Telemetry | None |
| Initial SDK | `io.hammerhead:karoo-ext:1.1.9` |
| Initial release maturity | Pre-alpha |

## How to use this package

1. Keep these files under version control in the repository.
2. Confirm that the default branch is `main`.
3. Start Claude Code in the repository root.
4. Give it `BOOTSTRAP_PROMPT.md`.
5. Review the resulting diff before permitting any commit or push.

The specifications use the terms **MUST**, **MUST NOT**, **SHOULD**, and
**MAY** normatively.

## Reading order

1. `docs/spec/00-index.md`
2. `docs/spec/01-project-identity.md`
3. `docs/spec/02-product-charter.md`
4. `docs/spec/03-repository-layout.md`
5. `docs/spec/04-build-toolchain.md`
6. `docs/spec/05-architecture.md`
7. `docs/spec/06-domain-model.md`
8. `docs/spec/07-karoo-integration.md`
9. `docs/spec/08-testing.md`
10. `docs/spec/09-ci-cd.md`
11. `docs/spec/10-security-privacy.md`
12. `docs/spec/11-release-publication.md`
13. `docs/spec/12-implementation-plan.md`
14. `docs/spec/13-open-questions.md`

The ADRs under `docs/adr/` record decisions that Claude Code must not reverse
without an explicit new ADR.
