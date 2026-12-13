# OtoNota Native

Aplikasi kasir bengkel motor dengan cetak struk thermal Bluetooth, ditulis ulang
dari versi Flutter ke **Kotlin + Jetpack Compose (Material 3)**.

- Target: Android 11+ (`minSdk 30`), sideload APK
- Printer: Xantri BT-58D, 58 mm, ESC/POS 32 kolom, tanpa auto-cutter
- Data: Firestore (project `bengkel-struk`) + DataStore untuk data lokal
- Arsitektur: satu module, MVVM, `StateFlow`, DI manual

## Build

`google-services.json` untuk paket `id.otonota.native` belum ada, jadi build
saat ini belum menyertakan Firebase (plugin `google-services` dipasang pada
ticket Firestore).

```bash
./gradlew assembleDebug      # APK debug
./gradlew test               # unit test
./gradlew lint               # lint
```

## Dokumen

- `docs/architecture-explainer.html` — penjelasan arsitektur & alur cetak
- `GLOSSARY.md` — istilah domain
- `DESIGN.md`, `PRODUCT.md` — acuan visual & produk
- `docs/adr/` — keputusan arsitektur

## Status

Layar kasir dan design system-nya sudah jalan (katalog, keranjang, data
kendaraan, preview struk) beserta unit test untuk formatter dan ViewModel.
Printer Bluetooth, riwayat, pengaturan, dan Firestore menyusul per ticket di
tracker repo ini.
