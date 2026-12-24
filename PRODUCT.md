# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

**Cashier / small motorcycle repair shop owner.** Uses the app on an Android phone or tablet placed at the service counter. Single user per session — no multi-account roles. Typical profile: middle-aged or older, familiar with Android but not a tech-savvy user, working in a noisy, brightly lit shop environment where hands may be greasy.

## Product Purpose

OtoNota is a lightweight digital point-of-sale app for small motorcycle repair shops in Indonesia. Core flow: select services/parts from a catalog → fill in customer vehicle info → print a receipt on a Bluetooth thermal printer (Xantri BT-58D, 58 mm) → transaction saved automatically to history.

**Success** = a physical receipt is printed and handed to the customer; the transaction is recorded in history without any extra manual step.

## Positioning

The only flow the user needs: tap an item → enter plate number → print. No multi-step checkout, no per-session login, no mandatory internet connection. The printer stays paired in Android system settings; the app opens a fresh Bluetooth connection for each print and closes it afterwards (ADR-0001), so there is nothing to auto-connect on launch. Built for shops that have never used a digital POS system before.

## Operating Context

- **Hardware:** Android phone/tablet (screen ~5–10 inches), Xantri BT-58D Bluetooth thermal printer (58 mm, no auto-cutter), already paired via Android system Bluetooth settings before the app opens.
- **Environment:** Motorcycle repair shop service counter — bright/harsh lighting, potentially greasy hands, noisy background, operator may be standing or seated.
- **Per-visit flow:** Open app (splash does not connect the printer) → select service items from catalog → add/edit items → fill in vehicle data (plate number, bike type, optional customer name) → print receipt → calculate change on the success screen → done.
- **History:** View, search, reprint, or permanently delete past transactions via the History tab — offline-first with Firestore sync. Deletion is a hard delete: the document is removed, there is no soft-delete flag (ADR-0003).
- **Monthly summary:** Revenue total and transaction count per calendar month, available on the History screen.
- **Settings:** Shop name configured once in Shop Profile; appears on every printed receipt.

## Capabilities and Constraints

- **Service catalog:** List of service/spare part items with name and price, managed by the shop owner.
- **Thermal receipt:** 32-column plain-text layout, printed to a 58 mm printer via Bluetooth.
- **Bluetooth:** The printer is not scanned for or connected ahead of time; each print opens a fresh RFCOMM socket, writes, and closes it in `finally` (ADR-0001). Every attempt is bounded by a 10 s timeout and retried at most 3×, 700 ms apart. Permissions are requested when needed, on two paths for Android 11 vs 12+ (ADR-0002). The app does not scan for Bluetooth devices — the printer must already be paired in Android system settings.
- **Persistence:** Local via DataStore Preferences (catalog, shop profile, printer settings); cloud via Firestore (receipt history, shop profile sync).
- **Offline-first:** History is accessible without internet; sync happens when connectivity is restored.
- **Local QRIS voice announcement (Notifikasi Suara QRIS):** Reads incoming Android notifications from `balé merchant` (`com.btnto.merchant`) on the same device via `NotificationListenerService` and speaks the Indonesian nominal aloud via local `TextToSpeech` (strictly filtered to avoid promos, queued sequentially, decoupled from **Struk** creation; ADR-0007).
- **Out of scope:** User login/authentication, multi-shop support, tax reports, online payment gateway/bank API integration, iOS version.
- **Canonical terminology:** Struk, Rincian Layanan, Cetak Ulang, Ringkasan Bulanan, Profil Bengkel, Notifikasi Suara QRIS (see `GLOSSARY.md`).

## Brand Commitments

- **App name:** OtoNota (shown in the app bar and on printed receipts).
- **Shop name:** Configured by each shop owner — no globally hardcoded shop name.
- **Assets:** `res/drawable/ic_launcher_foreground.xml` — the launcher icon; not an in-screen UI ornament.
- **UI language:** Bahasa Indonesia — all user-visible text (labels, buttons, error messages, snackbars, dialogs).
- **Code language:** English — all variable names, function names, class names, file names, and code comments.

## Evidence on Hand

- Kotlin + Compose source in `app/src/main/java/id/otonota/nativeapp/` with JVM unit tests under `app/src/test/java/id/otonota/nativeapp/`:
  - Screens wired in `MainActivity.kt` and assembled in `OtoNotaApplication.kt`: Splash (`ui/splash/`), Cashier with catalog editor (`ui/cashier/`), Success with change calculator (`ui/success/`), Receipt History (`ui/history/`), and Printer Settings (`ui/settings/`).
  - Printing and permissions: ESC/POS byte builder (`EscPosReceiptBuilder`), RFCOMM print adapter (`RfcommReceiptPrinter`, `BluetoothRfcommTransport`), and two-path Bluetooth permission policy (`permission/`).
  - Persistence and sync: DataStore Preferences stores (`store/`) and Firestore receipt/shop-profile integration (`firestore/`, with `google-services` and `firebase-firestore` configured in `app/build.gradle.kts`).
- Port specification in `docs/spec/struk-native-port.md` and the frozen Flutter original in the sibling repo `otonota/`, kept as a reference for behaviour only.
- Confirmed domain glossary in `GLOSSARY.md`.
- `DESIGN.md` — incumbent visual design system (workshop POS aesthetic, Safety Amber accent, Industrial Charcoal).
- `docs/adr/` (ADR-0001 through ADR-0006) — locked decisions on socket-per-print, Bluetooth permissions, Firestore without auth, single-module manual DI, reprint timestamps, and separate application id.
- **Absent:** UI screenshots or golden fixtures from a running build, instrumented UI tests (`androidTest`), real user testimonials, revenue data, or marketing materials.

## Product Principles

1. **One tap, one action.** Every screen has one clear purpose; the transaction flow completes without branching navigation.
2. **Physical first.** The printed receipt in the customer's hand is the real output — digital storage is the backup, not the goal.
3. **Field-ready.** The UI must be operable with greasy hands, under harsh lighting, by non-tech-savvy operators — fault tolerance on taps matters more than visual refinement.
4. **Auto-save, never manual.** Users must not lose data because they forgot to press a save button.
5. **Local-first, light.** Core operations (build receipt, print) must not depend on an internet connection; cloud is sync, not a gate.

## Accessibility & Inclusion

Minimum 48×48 dp touch targets (preferred 56 dp+ for primary POS actions), high contrast (Industrial Charcoal `#0F172A` on Workshop Canvas `#F8FAFC`), and large base font size (minimum 16 sp body) — sufficient for the established user profile. No TalkBack or formal low-vision requirement has been set.
