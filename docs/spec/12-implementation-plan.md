# 12 — Phased implementation plan

## Milestone 0 — Repository creation and governance

Owner action:

- keep `initor/karoo-endurance-guard` public;
- copy the specification package into the repository;
- rename the initial `master` branch to `main` before enabling CI;
- ensure no secrets exist before the next push.

Claude Code implementation:

- verify the remote owner is `initor`;
- use `io.github.initor.karoo.enduranceguard` for namespace and application ID;
- change default project name and template strings;
- use stable identifiers from `01-project-identity.md`;
- retain Apache-2.0;
- create a concise project README marked pre-alpha;
- add disclaimer and local credential instructions;
- add `.java-version` with `17`;
- add `justfile`;
- ensure `main` is the intended branch but do not alter remote settings.

Acceptance:

- no `template` product identifiers remain except in historical attribution;
- no secrets are tracked;
- `git diff --check` passes.

## Milestone 1 — Build and pure engine bootstrap

- retain template build baseline;
- update `karoo-ext` to `1.1.9`;
- add Kotlin/JVM plugin alias;
- add `:engine`;
- make `:app` depend on `:engine`;
- implement the domain contracts in `06-domain-model.md`;
- implement deterministic reducer behavior, with no real recommendation;
- add required tests;
- rename extension service and metadata;
- provide a minimal renamed Compose activity;
- add `engine-ci.yml` and secure `app-ci.yml`.

Acceptance:

```bash
./gradlew --no-daemon :engine:test
./gradlew --no-daemon :app:lintDebug :app:assembleDebug
git diff --check
```

All pass when valid GitHub Packages credentials are available. Credential-free
engine tests must pass without them.

## Milestone 2 — Physical Karoo vertical slice

Not part of the bootstrap implementation request.

Goals:

- install debug APK;
- confirm extension registration;
- render `fuel-status`;
- subscribe to documented ride/power/HR/cadence events;
- adapt events into engine samples;
- record a sanitized device test report;
- test pause/resume and service lifecycle;
- perform a 90–120 minute stability/battery ride.

No adaptive nutrition algorithm is required.

## Milestone 3 — Baseline fuel-plan MVP

Separate specification required.

Expected capability:

```text
configured carbohydrate target
+ active ride time
+ manually logged intake
= planned intake, consumed intake, estimated plan debt, next intake countdown
```

Must remain explainable and offline.

## Milestone 4 — Sensor-aware estimator

Separate evidence/algorithm specification required.

Potential inputs:

- sustained relative power;
- accumulated work;
- HR-to-power drift;
- cadence context;
- missing/stale sensor confidence.

Adjustments must be slow, capped, and bounded by user-configured tolerance.

## Milestone 5 — Release pipeline and beta

- release signing;
- generated Karoo manifest;
- signed GitHub pre-release;
- Companion App update-path test;
- privacy and security docs;
- Hammerhead onboarding inquiry.

## Definition of done for the current request

Only Milestones 0 and 1 are implemented. Device validation and production
algorithms remain explicitly open.
