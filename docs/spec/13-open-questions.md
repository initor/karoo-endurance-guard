# 13 — Open questions and validation register

Do not silently convert an open question into an assumption.

## Must resolve during repository bootstrap

- [x] Exact GitHub owner: `initor`.
- [x] Normalized owner package: `initor`.
- [x] Final `applicationId` and namespace:
      `io.github.initor.karoo.enduranceguard`.
- [ ] Whether CI's `GITHUB_TOKEN` can resolve the Hammerhead public GitHub
      Package.
- [ ] If not, whether `KAROO_GPR_READ_TOKEN` is configured for trusted jobs.

## Must resolve on a physical Karoo

- [ ] Target Karoo model and exact KOS version.
- [ ] Extension service discovery.
- [ ] Data-field availability and rendering.
- [ ] Power stream mapping.
- [ ] Heart-rate stream mapping.
- [ ] Cadence stream mapping and semantics.
- [ ] Ride pause/resume event behavior.
- [ ] Behavior when a sensor disconnects or reports stale data.
- [ ] Process restart behavior.
- [ ] Battery and UI responsiveness over a long ride.
- [ ] SRAM controller/Bonus Action availability for later intake logging.

## Must resolve before nutrition implementation

- [ ] User configuration schema and defaults.
- [ ] Target carbohydrate range policy.
- [ ] Definition of active ride time.
- [ ] Treatment of stops and auto-pause.
- [ ] Intake item model and edit/undo behavior.
- [ ] Confidence model.
- [ ] Alert rate limits.
- [ ] Numeric integration method for work and rolling windows.
- [ ] Evidence and disclaimers for every adaptive rule.

## Must resolve before hydration/electrolyte implementation

- [ ] Whether the feature is a schedule, estimate, or personalized sweat model.
- [ ] Environment inputs and offline behavior.
- [ ] Fluid and sodium user calibration workflow.
- [ ] Avoiding false claims of measured dehydration.
- [ ] How bottle consumption is logged.

## Must resolve before publication

- [ ] Signing-key backup and recovery procedure.
- [ ] Stable GitHub Release URL behavior.
- [ ] Karoo manifest schema validation.
- [ ] Hammerhead Library onboarding requirements.
- [ ] Store update and rollback contract.
- [ ] Public privacy policy.
- [ ] Security reporting contact.
