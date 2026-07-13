# 11 — Release, signing, and publication contract

This document defines future behavior. Bootstrap MUST NOT create a production
keystore or release workflow.

## Versioning

Use semantic versions:

```text
vMAJOR.MINOR.PATCH
```

Pre-1.0 releases may change behavior, but stable identifiers and persisted
data still require care.

Suggested early sequence:

```text
v0.0.1  repository/device bootstrap
v0.1.0  baseline fuel-plan MVP
v0.2.0  sensor-aware load adjustment
v0.3.0  intake action and FIT metadata
v1.0.0  stable public contract
```

## Android version code

Derive a deterministic positive integer:

```text
versionCode = major * 1_000_000 + minor * 1_000 + patch
```

Constraints:

- `0 <= minor < 1000`;
- `0 < patch < 1000` when major and minor are both zero, so `v0.0.1` maps to
  `1`;
- no version code may be reused.

If pre-release identifiers are needed, create a new ADR before changing this
scheme.

## Signing

Before the first distributable release:

- create one dedicated Android release keystore;
- store two encrypted backups in separate secure locations;
- store CI values in a protected GitHub Environment;
- never commit the keystore or passwords;
- verify signatures after building;
- document key rotation limitations.

Once users install a signed APK, losing the key may prevent in-place updates.

## Release assets

Use stable asset names so the latest-release URL remains constant:

```text
endurance-guard.apk
manifest.json
SHA256SUMS
icon.png                 # when artwork exists
screenshot-01.png        # when store assets exist
```

The release workflow should:

1. validate the protected tag;
2. derive version name and code;
3. run tests and lint;
4. build a signed release APK;
5. verify its signature;
6. calculate SHA-256;
7. generate and validate `manifest.json`;
8. create a GitHub Release;
9. upload assets;
10. perform a non-installing URL/metadata smoke test.

## Karoo app manifest

When publication work begins, add the Android manifest metadata pointing to a
stable URL similar to:

```text
https://github.com/initor/karoo-endurance-guard/releases/latest/download/manifest.json
```

The generated Karoo app manifest should include:

- display label;
- package name;
- latest APK URL;
- latest version name;
- latest version code;
- developer;
- description;
- release notes;
- icon URL;
- screenshot URLs;
- appropriate tags.

Generate the JSON from the same release inputs used for Gradle; do not
hand-maintain duplicate version values.

## Distribution channels

Order:

1. local ADB/install task during development;
2. GitHub Actions debug artifact for trusted testing;
3. signed GitHub pre-release;
4. Companion App sideloading via GitHub URL;
5. Hammerhead Extension Library onboarding.

Do not block early physical validation on store approval.

## Store onboarding unknowns

Before claiming automated store delivery, confirm with Hammerhead:

- initial review requirements;
- whether updates follow `MANIFEST_URL` automatically;
- review requirements per update;
- rollback behavior;
- minimum KOS declaration;
- privacy, icon, screenshot, and permission requirements.

These are external contracts and must not be guessed in CI code.
