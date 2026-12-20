# AGENTS.md

A README for coding agents. `README.md` is for humans; this file holds the extra
context an agent needs to build, test, and change OtoNota safely.

## Project overview

OtoNota Native is a point-of-sale app for small motorcycle repair shops in
Indonesia, rewritten from Flutter to **Kotlin + Jetpack Compose (Material 3)**.
The one flow that matters: tap services from the catalog → enter the plate
number → print a receipt on a Bluetooth thermal printer → the transaction lands
in history.

- **App id**: `applicationId` `id.otonota.native`, Kotlin namespace `id.otonota.nativeapp`
  (ADR-0006 — `native` is a Java keyword, so it cannot be a package segment)
- **SDK levels**: `minSdk` 30, `targetSdk` 36, `compileSdk` 37.2 — written as
  `compileSdk { version = release(37) { minorApiLevel = 2 } }`, and it needs the
  `platforms;android-37.2` SDK platform installed
- **Toolchain**: AGP 9.5.3, Gradle 9.9.4 (wrapper), JVM 17, Kotlin 2.4.21
- **Kotlin plugin**: AGP 9 compiles Kotlin itself (built-in Kotlin), so no module
  applies `org.jetbrains.kotlin.android` — AGP rejects it with "no longer
  required since AGP 9.0". The KGP bundled with AGP 9.5 (2.2.10) cannot read
  Kotlin 2.4 metadata (Compose 1.13, kotlinx 1.13), so the root
  `build.gradle.kts` pins `org.jetbrains.kotlin.android` at `2.4.21` with
  `apply false`. The catalog's `kotlin` version drives the compose and
  serialization compiler plugins and must stay identical to that pin — a
  compiler plugin on a different version compiles today and breaks later
- **Shape**: one Gradle module `:app`, MVVM, `StateFlow`, manual DI (ADR-0004)

## Setup commands

- JDK 17 is required (`jvmToolchain(17)`); `local.properties` must point at the Android SDK
- Linux/macOS shell: `./gradlew <task>`
- Windows: `gradlew.bat <task>` (PowerShell) or `./gradlew <task>` (Git Bash)
- There is no CI yet (`.github/` does not exist), so the local wrapper is the only build path

## Build and test commands

```bash
./gradlew assembleDebug   # debug APK -> app/build/outputs/apk/debug/
./gradlew test            # JVM unit tests
./gradlew lint            # Android lint
./gradlew :app:testDebugUnitTest --tests "id.otonota.nativeapp.util.RupiahTest"   # single class
```

Always run `./gradlew test` after touching `domain/`, `util/`, or any ViewModel,
and `./gradlew lint` before claiming a UI change is done. Fix failures rather
than working around them.

**Firebase is not wired yet.** `app/google-services.json` is gitignored and does
not exist, so the `google-services` plugin is deliberately not applied in
`app/build.gradle.kts`. `firebase-bom` and `firebase-firestore` are already
declared in `gradle/libs.versions.toml` but are not in any `dependencies` block;
add them only in the ticket that registers the Firebase app. Do not create or
invent a `google-services.json`, and do not apply the plugin early — the build
will fail.

## Code style

- Kotlin, 4-space indent, Android Studio defaults, trailing commas in multi-line
  argument lists (the existing code uses them everywhere)
- **Identifiers and comments in English.** **User-facing text in Indonesian**, and
  always through `res/values/strings.xml` — never hardcode a visible string in a
  composable
- **Domain vocabulary comes from `GLOSSARY.md`** (Indonesian terms: Struk,
  Rincian Layanan, Nomor Polisi, Cetak Ulang, …). Use those words in code names,
  tests, and commit subjects, and avoid the synonyms the glossary marks
  _Hindari_
- Preview/placeholder UI copy already exists as `message_*_not_ready` strings for
  the print, history, and printer-settings screens that are not built yet; reuse
  them instead of adding new "coming soon" text
- No dependency may be added without the repo owner's permission, and new
  versions go in `gradle/libs.versions.toml`, not as inline coordinates

## Architecture rules

- One module, one `ViewModel` per screen, exposing `StateFlow<UiState>`; no Hilt,
  no multi-module, no Room (ADR-0004)
- Dependencies are assembled by hand in `OtoNotaApplication` plus ViewModel
  factories. That class does not exist yet — when you add it, keep the assembly
  there rather than in a DI framework
- UI and ViewModel may only talk to each other through the contracts
  `ReceiptPrinter`, `ReceiptRepository`, `CatalogStore`, and `ShopProfileStore`.
  Keep new code behind those seams
- Package layout under `app/src/main/java/id/otonota/nativeapp/`:
  - `domain/` — plain Kotlin models, no Android imports (`CartLine`, `CatalogItem`,
    `PrinterStatus`, `SampleCatalog`, `Receipt`, `ReceiptItem`, `ShopProfile`)
  - `printer/` — ESC/POS byte building and, later, the RFCOMM adapter; the byte
    builder is pure JVM (`EscPosReceiptBuilder`)
  - `permission/` — runtime permission handling: `BluetoothPermissionPolicy`,
    `BluetoothPermission`, and related tests (ticket #4)
  - `ui/<feature>/` — `XxxScreen.kt`, `XxxUiState.kt`, `XxxViewModel.kt`
    (today only `ui/cashier/`)
  - `ui/components/` — shared design-system primitives (`OtoButton`, `OtoTextField`,
    `ReceiptSheet`, `PrinterStatusPill`, …)
  - `ui/theme/` — Material 3 tokens, mirrored from `DESIGN.md`
  - `util/` — pure formatters with unit tests (`Rupiah`, `PlateNumberFormatter`)

## Printing and data gotchas

- **Printer**: Xantri BT-58D, 58 mm paper, ESC/POS, 32 columns, no auto-cutter
- **Open a fresh RFCOMM socket per print** — open, write bytes, close in `finally`;
  never cache the socket across prints (ADR-0001). Each attempt is bounded by a
  10 s timeout and retried at most 3 times, 700 ms apart
- **The printer pill has two states only**: `PrinterStatus.SELECTED` and
  `PrinterStatus.NOT_SELECTED`, derived from the saved printer name. There is no
  "connected" or "disconnected" state to report, because the app holds no socket
  between prints
- **History lives in Firestore** project `bengkel-struk`, collection `receipts`,
  with offline persistence and **no authentication** (ADR-0003). Document shape
  must stay identical to the Flutter version, so the two apps share one history
- **Reprint keeps the original transaction timestamp** and appends the reprint
  time as an extra line; it creates no new history record (ADR-0005)
- Local storage is `DataStore Preferences` — enough for the catalog and the shop
  profile, which is why there is no database layer

## Testing instructions

- JUnit 4 plus `kotlinx-coroutines-test`, all under `app/src/test/`; there are no
  instrumented or Robolectric tests yet
- Test names are backticked English sentences describing behaviour, e.g.
  `` `tapping the same tile twice bumps the existing line` ``
- Cover ViewModel state transitions and pure formatters; a bug fix should add the
  regression test that would have caught it
- `Rupiah` formats as `Rp 55.000` (dot thousands separator, no decimals) and
  `PlateNumberFormatter` normalises plate input — both are already tested, keep
  them green

## Documentation map

- `PRODUCT.md` — product schema: users, operating context, positioning
- `DESIGN.md` — visual tokens (colors, typography) that `ui/theme/` mirrors
- `GLOSSARY.md` — the domain language; authoritative for naming
- `docs/adr/` — accepted decisions (socket per print, Bluetooth permissions,
  Firestore without auth, single module manual DI, reprint timestamp, separate
  application id). Read the relevant one before changing the area it covers, and
  say so out loud if your change contradicts it
- `docs/architecture-explainer.html` — architecture and print flow walkthrough
- `CHANGELOG.md` — release history and stage progression (`alpha` → `beta` → `1.0.0`)
- `docs/agents/` — how the engineering skills should use this repo's tracker,
  triage labels, and domain docs

## Commit and PR instructions

- Conventional Commits, with the type and scope in English and the subject in
  Indonesian, matching the existing history:
  `chore(project): scaffold aplikasi Kotlin + Jetpack Compose`
- Keep commits single-purpose; the default branch is `main`
- Do not commit `local.properties`, `app/google-services.json`, `key.properties`,
  or any keystore — all already gitignored
- Run `./gradlew test` before every commit, and repeat the result in the summary

## Release stage and versioning

OtoNota Native uses **Semantic Versioning with pre-release stage tags**
(`MAJOR.MINOR.PATCH[-stage.N]`), configured in `app/build.gradle.kts` (`defaultConfig`):

- **Release stages:**
  - **Alpha (`0.x.0-alpha.N`)**: active development and dev/unit-test verification before physical workshop trials (current stage: `0.1.0-alpha.1`).
  - **Beta (`0.x.0-beta.N`)**: sideloaded APK trials on the shop phone with the physical Xantri BT-58D printer.
  - **Stable (`1.0.0`+)**: verified daily counter operation (`PATCH` for bug fixes, `MINOR` for backward-compatible features, `MAJOR` for breaking data/schema changes).
- **`versionCode` rule (Android requirement):** `versionCode` is a strictly increasing integer (`1`, `2`, `3`, ...). Bump `versionCode` by `+1` on every APK build distributed for testing or release — never reset or decrease it, even when changing `versionName` pre-release suffixes.
- **Release hygiene:** Update `CHANGELOG.md` under the new version heading, display the active version in Settings (`BuildConfig.VERSION_NAME` / `BuildConfig.VERSION_CODE`), and tag the release commit as `v<versionName>` (e.g., `v0.1.0-alpha.1`).

## Agent skills

### Issue tracker

Issues live as GitHub Issues in `hfdzhr/otonota-native`, driven through the `gh`
CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Five canonical triage roles, using their default label strings. See
`docs/agents/triage-labels.md`.

### Domain docs

Single-context: `GLOSSARY.md` and `docs/adr/` at the repo root. See
`docs/agents/domain.md`.
