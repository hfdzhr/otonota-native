---
status: accepted
---

# Satu module Gradle, MVVM, dependency dirakit manual

Aplikasi ini punya lima layar dan tiga adapter (printer, riwayat, penyimpanan
lokal), jadi struktur build-nya dibuat sesederhana mungkin: satu module `:app`,
satu `ViewModel` per layar yang mengekspos `StateFlow<UiState>`, dan dependency
dirakit manual di `OtoNotaApplication` beserta factory `ViewModel`.

Tidak ada Hilt, tidak ada multi-module, tidak ada Room. Alasan: Hilt menambah
anotasi processing dan waktu build untuk menggantikan sekitar dua puluh baris
perakitan manual, sementara DataStore cukup untuk katalog yang jumlahnya
belasan item.

Batas yang tetap dijaga adalah kontraknya: `ReceiptPrinter`, `ReceiptRepository`,
`CatalogStore`, dan `ShopProfileStore`. UI dan ViewModel hanya boleh bicara lewat
kontrak itu, sehingga test bisa memakai implementasi palsu tanpa perangkat
Android. Kalau nanti jumlah layar atau waktu build menuntut, module bisa dipecah
tanpa mengubah kontrak ini.
