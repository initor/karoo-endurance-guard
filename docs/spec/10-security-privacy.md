# 10 — Security, privacy, and safety

## Data minimization

Bootstrap and MVP are offline-first.

The application MUST NOT:

- send ride, location, power, HR, cadence, intake, weight, FTP, or profile data
  to a server;
- include analytics or advertising SDKs;
- include crash reporting that uploads data;
- create user accounts;
- request network permission during bootstrap;
- persist raw sensor streams by default.

## Local persistence

Bootstrap does not require persistence beyond what the template needs.

When settings are introduced later:

- store only configuration and explicit intake defaults;
- use Android-supported local preferences/DataStore;
- do not persist precise route/location;
- define a clear reset/delete path;
- document every persisted field.

## Health and nutrition language

The project provides estimates and reminders, not medical advice.

User-facing text MUST avoid statements such as:

- "you are dehydrated";
- "your glycogen is X%";
- "you need exactly N mg sodium";
- "this prevents bonking";
- "this is medically safe."

Prefer:

- "planned intake due";
- "estimated fuel debt";
- "sensor confidence low";
- "based on your configured target";
- "adjust for tolerance and conditions."

## Secret handling

Never commit or log:

- GitHub package tokens;
- Android signing keys;
- keystore passwords;
- API keys;
- private user data;
- Claude credentials.

Required ignore coverage includes:

```text
local.properties
*.jks
*.keystore
keystore.properties
.env
.env.*
```

Do not ignore example files that contain no secrets, such as
`.env.example`, if one is introduced later.

## Android permissions

Every permission requires a documented feature and threat review.

Bootstrap should require no network, location, storage, camera, microphone, or
contact permissions. Do not add broad permissions preemptively.

## Dependency security

- minimize dependencies;
- pin versions;
- review licenses;
- use GitHub dependency alerts;
- do not automatically merge major dependency updates;
- isolate toolchain upgrades from product changes.

## Vulnerability reporting

Before public beta, add `SECURITY.md` with a private reporting method. During
pre-alpha, GitHub private vulnerability reporting MAY be enabled if available
for the repository.

## Ride safety

In-ride alerts must eventually be:

- brief;
- rate-limited;
- non-blocking;
- useful without prolonged visual interaction;
- suppressed or degraded when confidence is inadequate.

No alert behavior is implemented in bootstrap.
