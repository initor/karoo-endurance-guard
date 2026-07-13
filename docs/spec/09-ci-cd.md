# 09 — Continuous integration and delivery

## Security premise

The Karoo SDK dependency is hosted in GitHub Packages and requires
authentication. Public pull requests from forks do not receive repository
secrets.

CI MUST NOT solve this by executing untrusted pull-request code in
`pull_request_target` with secrets.

## Bootstrap workflows

### `engine-ci.yml`

Runs on:

- every pull request;
- pushes to `main`;
- manual dispatch.

Requirements:

- `permissions: contents: read`;
- JDK 17;
- official Gradle Wrapper;
- Gradle cache;
- `./gradlew --no-daemon :engine:test`;
- no package token secret;
- concurrency cancellation for superseded branch runs.

This is the required branch-protection check for all PRs.

### `app-ci.yml`

Runs on:

- pushes to `main`;
- pull requests;
- manual dispatch.

The workflow must always publish a clear job result, but the authenticated
build steps run only for trusted code:

- push to the base repository;
- pull request whose head repository equals the base repository;
- explicit manual dispatch by a maintainer.

For a fork PR, the job reports that Android/Karoo build validation was skipped
because package credentials are intentionally unavailable. It must not fail
mysteriously or request that a contributor paste a token into code.

Authenticated commands:

```bash
./gradlew --no-daemon :app:lintDebug :app:assembleDebug
```

The debug APK may be uploaded as a short-retention workflow artifact on
trusted runs. It must not be published as a GitHub Release.

## Package credentials in CI

Preferred experiment:

```text
USERNAME = github.actor
TOKEN    = GITHUB_TOKEN
permissions.packages = read
```

If the public Hammerhead package does not authorize that token, configure:

```text
KAROO_GPR_USER
KAROO_GPR_READ_TOKEN
```

as repository Actions secrets. The fallback token must be a classic PAT with
the minimum practical `read:packages` permission.

The workflow must never echo either secret.

## Workflow hygiene

- Grant minimum permissions explicitly.
- Use only reputable actions.
- Pin third-party actions to immutable commit SHAs before the first public
  release.
- Do not run shell code assembled from untrusted PR title/body text.
- Do not download and execute arbitrary artifacts from fork workflows.
- Set a reasonable timeout.
- Use `git diff --check` or equivalent whitespace validation.
- Do not sign release artifacts in pull-request workflows.

## Branch protection

After the first green run on `main`, configure:

- default branch `main`;
- pull requests required for changes;
- `engine-ci` required;
- linear history;
- conversations resolved;
- force pushes disabled;
- branch deletion disabled for `main`;
- merged feature branches automatically deleted.

For a single maintainer, do not require an approval from a second person.
The maintainer should still use PRs for non-trivial changes.

## Future release workflow

A release workflow is specified in `11-release-publication.md` but MUST NOT be
implemented in the bootstrap unless explicitly requested.
