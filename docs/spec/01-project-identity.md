# 01 — Project identity, repository, and visibility

## Chosen names

| Concept | Value |
|---|---|
| GitHub repository | `initor/karoo-endurance-guard` |
| GitHub URL | `https://github.com/initor/karoo-endurance-guard` |
| Product/app display name | `Endurance Guard` |
| Long-form name | `Endurance Guard for Karoo` |
| Extension ID | `endurance-guard` |
| Initial data-type ID | `fuel-status` |
| Future intake action ID | `log-intake` |
| Initial version | `0.0.1` |
| Repository description | `Open-source, offline-first fueling, hydration, and durability guidance for Hammerhead Karoo.` |

The repository name includes `karoo` for discoverability in the extension
ecosystem. The app display name remains platform-neutral.

## Visibility decision

The repository MUST be public from the first project commit.

Reasons:

- open source is a primary project objective, not an eventual afterthought;
- public source and GitHub Releases support transparent beta distribution;
- Hammerhead reviewers and community users can inspect issues and code;
- starting public avoids accidentally exposing a previously private commit
  history later;
- the official SDK and template are public.

The README MUST mark the project **pre-alpha** until the physical-device spike
passes. Public does not mean production-ready.

## License

The repository MUST retain the Apache License 2.0 from the official Hammerhead
template.

Do not replace it with a proprietary license or a copyleft license during the
bootstrap. Apache-2.0 is permissive and includes an explicit patent grant,
which is useful for an algorithm-oriented open-source project.

No contributor license agreement is required initially. Contributions are
accepted under the repository license through normal GitHub contribution.

## Stable Android identifiers

The repository owner is fixed as `initor`. The normalized owner package is
also `initor`.

Use these exact identifiers:

```text
namespace     = io.github.initor.karoo.enduranceguard
applicationId = io.github.initor.karoo.enduranceguard
```

Do not derive a different identifier from the local machine username or a
different authenticated GitHub account. Stop and report an error if the Git
remote does not resolve to `initor/karoo-endurance-guard`.

These identifiers become effectively immutable once a signed public build is
distributed. They MUST be confirmed in the completion report.

## Branding and affiliation

The README and eventual store metadata MUST include a concise disclaimer:

> Endurance Guard is an independent open-source project and is not affiliated
> with or endorsed by Hammerhead, SRAM, or Cervélo.

Do not place SRAM, Hammerhead, Karoo, Cervélo, or AXS logos in project artwork
without explicit permission. Platform and hardware names MAY be used
descriptively in text.

## Repository state

The public repository already exists at:

```text
https://github.com/initor/karoo-endurance-guard
```

It was created from `hammerheadnav/karoo-ext-template`. The bootstrap MUST
verify this provenance from the current files and history, but it MUST NOT
re-create the repository.

Repository settings target:

- use `main` as the default branch;
- enable Issues;
- disable Wiki;
- enable automatic deletion of merged branches;
- prefer squash merge;
- do not enable GitHub Discussions until there is a public beta;
- do not create a release during bootstrap.
