# 03 — Repository layout and ownership boundaries

## Required bootstrap layout

```text
karoo-endurance-guard/
├── .github/
│   └── workflows/
│       ├── engine-ci.yml
│       └── app-ci.yml
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── kotlin/io/github/initor/karoo/enduranceguard/
│       │   │   ├── MainActivity.kt
│       │   │   ├── extension/
│       │   │   │   └── EnduranceGuardExtension.kt
│       │   │   ├── karoo/
│       │   │   │   └── KarooEventAdapter.kt
│       │   │   └── ui/
│       │   └── res/
│       │       ├── values/strings.xml
│       │       └── xml/extension_info.xml
│       └── test/
├── engine/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/kotlin/io/github/initor/karoo/enduranceguard/engine/
│       │   ├── model/
│       │   └── reducer/
│       └── test/kotlin/io/github/initor/karoo/enduranceguard/engine/
├── docs/
│   ├── adr/
│   └── spec/
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── .gitignore
├── .java-version
├── BOOTSTRAP_PROMPT.md
├── CLAUDE.md
├── LICENSE
├── README.md
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── justfile
└── settings.gradle.kts
```

Exact package subfolders MAY evolve, but module boundaries may not.

## Module responsibilities

### `:engine`

Owns:

- immutable domain events;
- immutable state;
- deterministic reducer;
- validation and normalization of domain values;
- recommendation-policy interfaces, initially with no production policy;
- pure unit tests and replay fixtures.

Must not know:

- Android classes;
- Karoo SDK classes;
- Compose;
- preferences;
- files;
- logging frameworks;
- network clients;
- UI strings.

### `:app`

Owns:

- Android lifecycle;
- `KarooExtension` service;
- Karoo event subscriptions and effects;
- translation between SDK models and domain models;
- Compose configuration/about UI;
- local preferences;
- resources, manifest, and extension metadata;
- in-ride rendering and alerts in later milestones.

## Dependency direction

```text
Karoo SDK / Android / Compose
             │
             ▼
            :app
             │
             ▼
          :engine
```

No reverse edge is permitted.

## Source-file size and cohesion

There is no arbitrary hard line-count limit. A source file SHOULD represent
one cohesive concept. Claude Code MUST NOT split simple domain data classes
into dozens of files merely to imitate enterprise architecture.

## Generated and binary files

The repository MUST NOT track:

- APK or AAB files;
- Gradle caches;
- Android SDK installations;
- IDE local state;
- `local.properties`;
- keystores;
- signing passwords;
- package tokens;
- ride recordings containing personal location data.

Small, synthetic, non-personal test fixtures MAY be tracked later.
