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
| Real Room / authentication / migration Android tests | 17 passed per variant, zero skips/failures/errors |
| Protected destination registration and sign-in redirect | All 14 protected screens exercised in each variant |
| Android lint | Passed; warnings remain, primarily hardcoded text, localization, and autofill |
| GitHub Actions | [Source verification passed](https://github.com/Khey3m/BHDorm_Management/actions/runs/49959991264) for code commit `d0edc4fbf541c34a1271c00d1300ff433b2a9ea7` |

JVM reports are under `app/build/reports/tests/`; Android reports are under `app/build/reports/androidTests/`; lint reports are under `app/build/reports/`. The migration test opens the original version-one schema, upgrades it through Room, verifies retained rows, and signs in with a legacy password that is then hashed. Persistence tests close and reopen a real SQLite database.

## Native acceptance

The final demo APK was installed on the API 36 emulator and exercised through its native controls:

1. Signed in with the fictional demo account and verified tenant, available-room, and payment counts.
2. Opened the actual rent record, verified ₱4,500 total minus ₱1,500 initial payments equals ₱3,000 due, then recorded ₱100 and observed ₱2,900 remaining.
3. Opened L101 from the room list and verified its two assigned pillows. This exposed and fixed the original missing activity registration; the final navigation succeeded.
4. Created a reservation and a two-day S202 check-in at ₱350 per day with ₱100 paid.
5. Force-stopped the application, relaunched, signed in, and verified the saved reservation, stay, room occupancy, and ₱2,900 rent balance.
6. Checked the short-stay guest out, verified room availability was restored, and confirmed the ₱600 outstanding stay balance remained.
7. Signed out, used Back, and relaunched; the app remained at sign-in.

Direct emulator captures are in `docs/screenshots/` and in the portfolio. Only fictional data was captured. A host-load-related System UI interruption during the first walkthrough was dismissed; the final native acceptance completed after the build daemons were stopped.

## Local APK

From the repository root, `../BHDorm-demo.apk` is the local developer-signed portfolio debug build, version `1.1-demo-debug` (version code 2), minimum API 24 and target API 35. Package: `com.example.appdevbhdormmanagementsystem.portfolio.debug`.

SHA-256: `7AED4567B85A073D1E976AAF5B8408EA1EC478B4593C85C82AFC6627B02D1AF4`. The archive passed its ZIP integrity check. Build it from source with `assemblePortfolioDebug`; the APK is also attached to the successful GitHub Actions run as a workflow artifact.

## Review boundaries

The app is a local shared-workspace academic prototype. Accounts are not separate customer databases. Payment entries do not transfer funds. Demo data is fictional. Tests use disposable databases and debug application IDs; the original application package is not cleared or overwritten. No backend, cloud synchronization, physical-device acceptance, or Play Store release is claimed.

The migration retains original records. Historic short-term rows lack a saved original rate and reliable stay identifiers; these require source-record reconciliation. There is no automatic charge reconstruction or destructive reset. Reconcile real records and complete physical-device acceptance before an operational release.
