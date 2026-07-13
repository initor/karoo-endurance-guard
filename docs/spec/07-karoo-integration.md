# 07 — Karoo and Android integration

## SDK boundary

Only `:app` may import `io.hammerhead.karooext.*`.

All SDK models must be translated into `RideEvent` or immutable configuration
values before crossing into `:engine`.

Do not leak SDK event objects into domain state.

## Extension service

Rename the template extension service to:

```text
EnduranceGuardExtension
```

It must derive from `KarooExtension` using the stable extension ID:

```text
endurance-guard
```

The extension version should be derived from the app build version rather than
duplicated as an unrelated literal, when practical with the SDK API.

## Android manifest

The manifest MUST:

- register the extension service;
- retain the required
  `io.hammerhead.karooext.KAROO_EXTENSION` intent action;
- reference `@xml/extension_info`;
- expose only components required by Android/Karoo;
- omit network permissions in bootstrap;
- omit location, Bluetooth, storage, and health permissions unless the SDK
  integration demonstrably requires them.

Do not add a `MANIFEST_URL` until release infrastructure exists.

## Extension metadata

`extension_info.xml` MUST use:

```text
id          = endurance-guard
displayName = Endurance Guard
```

The bootstrap may define one non-graphical placeholder data type:

```text
typeId      = fuel-status
displayName = Fuel Status
```

It must not claim that the field provides a working nutrition recommendation.
A placeholder value such as `SETUP` or `NO PLAN` is acceptable for a device
spike.

Do not add a Bonus Action during bootstrap. `log-intake` is reserved for a
later milestone after the button interaction is validated on Wayne's Karoo
and SRAM controller setup.

## Sensor subscriptions

The intended later inputs are power, heart rate, and cadence. Bootstrap code
MAY scaffold an adapter but MUST NOT guess undocumented data-type identifiers.

Claude Code must inspect SDK `1.1.9` source/docs and use only exported,
documented model identifiers. If cadence cannot be confirmed from the SDK,
mark it as a physical/device-spike open question instead of fabricating an ID.

## App UI

The bootstrap activity should be a minimal Compose screen that communicates:

- Endurance Guard is installed;
- build version;
- pre-alpha status;
- no recommendation plan is active;
- a concise independent-project disclaimer.

Remove unrelated template demo copy. Do not build full settings screens yet.

## Process and lifecycle

- Connect to `KarooSystemService` only where lifecycle ownership is clear.
- Disconnect and remove consumers when their owner stops.
- Do not create duplicate consumers on recomposition.
- Keep the extension service thin; delegate translation and state handling.
- Never perform blocking I/O on the main thread.

## Physical validation checklist

The following cannot be proven by laptop CI and must remain unchecked until a
real device test:

- APK installs on the target Karoo;
- extension appears in the extensions/app UI;
- `fuel-status` is available as a ride data field;
- field renders at supported tile sizes;
- extension service starts and reconnects after app/device restart;
- power stream is received from the SRAM Force AXS power meter;
- HR stream is received from the paired HR sensor;
- cadence stream and identifier are confirmed;
- pause/resume events behave as expected;
- no obvious ride-app instability or battery regression occurs.

No completion report may mark these as passed without actual device evidence.
