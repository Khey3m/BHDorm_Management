# BHDorm portfolio review

Date: 17 December 2026. Base: original main commit `f74e5dfe26febbb3c0b58c40eb0f2243ec0434ab`. Work is isolated on `portfolio/refinement`.

## Implemented

- Room-backed list and detail screens for stays, reservations, payments, and room supplies replace temporary global caches.
- Password hashing, duplicate-account checks, guarded navigation, sign-out, and removal of the hardcoded administrator fallback.
- Atomic check-in/check-out, tenant room changes, payments, and inventory assignments/returns. Remaining balances and history survive check-out.
- Exact centavo calculations, saved daily rate snapshots, initial-payment deduplication, repeat-request checks, and overpayment rejection.
- Additive database migration, with incomplete historic short stays explicitly marked for review instead of inventing a daily rate.
- Explicit fictional portfolio flavor, separate debug application IDs, reproducible build documentation, exported Room schema, and CI.
- Native form labels, system-bar insets, usable icon touch areas, visible empty states, and working confirmation actions.

## Executed verification

Environment: Windows, Microsoft OpenJDK 21.0.13.1, Gradle 8.13, Android SDK 35, headless Pixel 8 emulator running Android API 36 (1080 × 2400, density 420).

| Check | Result |
| --- | --- |
| Standard and portfolio debug APK builds | Passed |
| JVM password and payment tests | 10 passed per variant, zero failures/errors |
| Instrumented-test APK compilation | Passed |

Connected tests, lint, and native UI acceptance are being executed; their final results will be recorded before handoff. JVM reports are under `app/build/reports/tests/`; Android reports are under `app/build/reports/androidTests/`; lint reports are under `app/build/reports/`.

## Review boundaries

The app is a local shared-workspace academic prototype. Accounts are not separate customer databases. Payment entries do not transfer funds. Demo data is fictional. Tests use disposable databases and debug application IDs; the original application package is not cleared or overwritten. No backend, cloud synchronization, physical-device acceptance, or Play Store release is claimed.

The migration retains original records. Historic short-term rows lack a saved original rate and reliable stay identifiers; these require source-record reconciliation. There is no automatic charge reconstruction or destructive reset. Reconcile real records and complete physical-device acceptance before an operational release.
