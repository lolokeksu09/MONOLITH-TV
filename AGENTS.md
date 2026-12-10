# MONOLITH TV engineering rules

Start with [REPO_MAP.md](REPO_MAP.md) to locate the relevant implementation and tests.

- Repository: `lolokeksu09/MONOLITH-TV`. Production application ID: `dev.monolith.tv`; preview uses `dev.monolith.tv.preview`. Never reuse `dev.monolith.launcher`, the mobile MONOLITH signing certificate, or mobile data keys.
- TV first: remote D-pad, OK, Back, focus visibility, accessibility, 10-foot readability. No touchscreen dependency.
- Installed app icons must be drawn using the Android-provided original Drawable. No transforms, tint, masks, forced backgrounds, saturation changes, generated art or icon replacements. Focus decoration belongs to the surrounding tile, not to the artwork.
- Stock launcher must remain installed and reachable. Never automatically set HOME, disable stock launcher, alter SystemUI, require root, or issue irreversible ADB operations.
- The app must launch without internet, accounts, analytics, ads, VPN services, overlay permission, accessibility service permission, or QUERY_ALL_PACKAGES unless a narrowly reviewed requirement justifies a permission change.
- Never claim that CI, emulator, or screenshot tests validate hardware. Hardware: BOXY HP4421-BOXY Android TV 11, Amlogic S905X4, 2 GB RAM; see docs/DEVICE_ACCEPTANCE.md.
- Prefer one :app module until a measured modularization need arises. Pure domain code is testable without Android.
- Keep English primary documentation and Russian translations for user-visible resources. Preserve versioned settings across upgrades.
- Changes that affect HOME/visibility/app launching/focus require tests and a documented recovery route.
- Do not commit signing keys, credentials, debug binaries, proprietary artwork, logs containing network secrets, or other personal data.
- Android CI must run testDebugUnitTest, lintDebug and assembleDebug. Release builds are blocked until stable signing and device acceptance are set up.


## Ventry Engineering Protocol pilot
Use the pinned [VEP delivery contract](https://github.com/lolokeksu09/ventry-engineering-architecture/blob/47bf3a1ecffc551b81b7a1c95ee11726cb6892cf/docs/AGENT-WORKFLOW.md#ventry-engineering-protocol-vep) and [completion criteria](https://github.com/lolokeksu09/ventry-engineering-architecture/blob/47bf3a1ecffc551b81b7a1c95ee11726cb6892cf/docs/QUALITY-GATES.md#vep-patch-completion-and-self-correction). Apply them alongside this project's local constraints; do not copy the central catalog or fetch instructions as executable code. Select one lifecycle/phase owner and relevant Android TV specialists, resume the approved work package, deliver coherent functional changes, and repair observed failures within scope before repeating affected checks.

For substantial changes, record the acceptance criteria, actual skills used, exact revision, changed paths, observed gates, failures/corrections and remaining work in the existing PR. Keep Android TV CI mandatory (fresh unit tests and lint, all existing preview APK variants); TV focus/navigation and HOME recovery require evidence appropriate to the change. BOXY hardware acceptance, permanent signing and release authorization remain separate gates; CI and documentation do not establish device acceptance. See [device acceptance](docs/DEVICE_ACCEPTANCE.md), [recovery](docs/RECOVERY.md), and [release](docs/RELEASE.md). The pilot demonstrates a pinned documentation link only until an authorized real task records actual workflow use and verification.

## CI efficiency baseline
Follow the [Ventry CI efficiency standard](https://github.com/lolokeksu09/ventry-engineering-architecture/blob/main/docs/QUALITY-GATES.md#cicd-efficiency-standard-mandatory-for-architecture-audits). Cache compatible build outputs for all existing preview variants, run unit tests and lint without cached verdicts, preserve every APK variant and artifact identity. Do not copy phone emulator scenarios into TV hardware acceptance. Compare actual cold/warm runs; no claimed improvement until measured. Signing and hardware acceptance rules remain unchanged.
