# BHDorm

A native Android academic project for managing a boarding house: tenants, room occupancy, short stays, reservations, rent records, and assigned supplies. Built by Kheirt Michael Sumael with Kotlin, Android XML views, and Room / SQLite.

<img src="docs/screenshots/dashboard.png" width="240" alt="BHDorm running on Android with a fictional boarding house dashboard"> <img src="docs/screenshots/payment.png" width="240" alt="Actual rent balance and initial payment history using fictional records"> <img src="docs/screenshots/room.png" width="240" alt="Room L101 and its persisted assigned inventory">

## Run the app

Use JDK 21, Android SDK platform 35, and build tools 35.0.0. Android Studio can install the SDK. Set its Gradle JDK to 21, or set `JAVA_HOME` in the terminal. The checked-in wrapper downloads Gradle 8.13 and verifies its SHA-256 checksum. Create an ignored `local.properties` with `sdk.dir` pointing to your Android SDK.

```powershell
.\gradlew.bat assemblePortfolioDebug
adb install -r app\build\outputs\apk\portfolio\debug\app-portfolio-debug.apk
```

On macOS/Linux use `bash gradlew` instead of `gradlew.bat`.

Launch **BHDorm Demo**, select **Fill fictional demo login**, then **Sign in**. Demo credentials: `demo` / `PortfolioDemo!42`. Demo initialization runs only in the portfolio variant, only when its workspace is empty, and never resets changes on later launches.

| Variant | Debug application ID | Initial workspace |
| --- | --- | --- |
| Standard | `com.example.appdevbhdormmanagementsystem.debug` | Empty; register a local account |
| Portfolio | `com.example.appdevbhdormmanagementsystem.portfolio.debug` | Fictional tenants, rooms, payments, and inventory |

Debug variants install alongside the original app. Standard release keeps the original application ID. These APKs are developer-signed review builds; they are not a Play Store release.

## Workflows

- Add rooms with unique numbers and monthly or daily rates. Occupied rooms and records with history have guarded edits and deletion.
- Assign long-term tenants to available rooms. Moves update the old and new room together.
- Check short-term guests in for 1–30 days. The room, stay, saved daily rate, payment, and initial ledger are committed together.
- Check guests out while retaining their payment history and outstanding balances.
- Record rent and additional payments. Amounts are calculated in integer centavos, overpayments are rejected, and initial ledger entries are not counted twice.
- Add stock, assign it to rooms, and return it with transactional quantity checks.
- Save reservations and mark them completed. Completion is a review status; assigning a short-term room is a separate check-in.

The dashboard and detail screens read persisted Room records. The app uses one shared workspace on a device; local accounts are sign-in gates, not separate tenant databases or cloud roles. Payments are records only and do not move money. There is no backend or cloud synchronization.

## Authentication and upgrades

New passwords use randomly salted PBKDF2-HMAC-SHA256 with 600,000 iterations. The Bouncy Castle lightweight implementation supports the app's Android API 24 minimum. Existing plaintext passwords are replaced with a hash after a successful login. The previous `admin` / `1234` fallback is removed. Signing out clears the in-process session and navigation task; process recreation requires signing in again.

Database version 2 adds saved daily rates and stay identifiers through an additive Room migration. Existing records are retained. Older short stays without an original saved rate are marked **Needs review**; the app does not invent a historic charge or accept more payments on that incomplete record. Older stay rows without reliable identifiers cannot be automatically checked out. Reconcile those records against their original source before using the upgraded app for real operations. There is no destructive migration fallback.

## Verification

```powershell
.\gradlew.bat testStandardDebugUnitTest testPortfolioDebugUnitTest
.\gradlew.bat connectedStandardDebugAndroidTest connectedPortfolioDebugAndroidTest
.\gradlew.bat lintStandardDebug lintPortfolioDebug
```

Connected tests require an Android emulator or test device. Tests use isolated in-memory or uniquely named databases. They cover registration and legacy password upgrades, transaction rollback, repeated payment requests, balances, inventory, actual database reopen, migration from the original schema, demo isolation, and protected navigation. See [the review record](docs/PORTFOLIO_REVIEW.md) for executed results and release limits.

GitHub Actions builds both debug variants, runs JVM tests and Android lint, compiles the instrumented tests, and publishes the fictional demo APK as a workflow artifact. Connected emulator tests run locally as recorded in the review.

## Layout

- `app/src/main/java/.../database/`: Room entities, DAOs, migration, workflow repository, and explicit demo seed.
- `app/src/main/java/.../domain/`: exact money parsing and ledger calculations.
- `app/src/main/java/.../security/`: password hashing and account operations.
- `app/src/main/res/layout/`: native XML screens.
- `app/src/test/`, `app/src/androidTest/`: JVM and actual Android database tests.
- `app/schemas/`: exported Room schema.

Password references: [OWASP password storage guidance](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html), [Android SecretKeyFactory API availability](https://developer.android.com/reference/javax/crypto/SecretKeyFactory), and [Bouncy Castle release information](https://www.bouncycastle.org/resources/new-release-bouncy-castle-java-1-87/).
