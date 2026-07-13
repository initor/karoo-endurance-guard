# 08 — Test strategy

## Test pyramid

Bootstrap tests are primarily pure JVM tests:

```text
many:  :engine unit tests
some:  :app adapter/unit tests where practical
few:   physical Karoo checks
```

Do not add emulator infrastructure solely to satisfy a diagram.

## Required engine tests

At minimum:

1. **Determinism**
   - replay the same event list twice from initial state;
   - assert structurally equal final state.

2. **Lifecycle**
   - start, pause, resume, stop transitions are valid;
   - samples during pause follow the documented policy.

3. **Missing power**
   - sample accepted without crash;
   - power remains absent.

4. **Missing heart rate**
   - sample accepted without crash;
   - HR remains absent.

5. **Missing cadence**
   - sample accepted without crash;
   - cadence remains absent.

6. **Zero cadence**
   - zero is preserved as a valid coasting observation.

7. **Intake ledger**
   - valid carbohydrate, fluid, and sodium amounts accumulate exactly enough
     for the chosen numeric representation.

8. **Invalid intake**
   - negative amounts are rejected;
   - diagnostics change according to policy.

9. **Out-of-order event**
   - normal state does not regress;
   - diagnostics record the rejection.

10. **No recommendation**
    - bootstrap does not emit a physiological or nutrition recommendation.

## Numeric policy

Do not use floating-point equality carelessly.

For bootstrap, one of these is acceptable:

- store nutrition amounts as integer base units; or
- use `Double` and compare with a documented tolerance.

Integer base units are preferred where they remain readable.

## Test naming

Test names should describe behavior, not implementation. Example:

```kotlin
@Test
fun `out of order sensor sample is rejected without changing latest sensors`() {
    ...
}
```

## No mocks by default

The pure engine should not need a mocking framework. Use plain objects and
event lists.

## Adapter tests

If `KarooEventAdapter` has non-trivial mapping logic, add tests around
conversion using the smallest possible SDK-facing fixtures. Do not force SDK
types into engine tests.

## Physical test record

After device testing begins, create a versioned checklist under:

```text
docs/device-tests/YYYY-MM-DD-kos-VERSION.md
```

Record:

- app commit SHA;
- APK checksum;
- Karoo model and KOS version;
- sensors paired;
- test route or indoor setup, without publishing private location;
- pass/fail observations;
- battery start/end and ride duration where relevant;
- logs sanitized of personal data.
