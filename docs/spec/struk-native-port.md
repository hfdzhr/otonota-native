# Spec: Port Struk OtoNota — Flutter ke Kotlin + Jetpack Compose

Status: draft, menunggu persetujuan pemilik repo.
Rujukan perilaku: aplikasi Flutter `hfdzhr/bengkel-struk` pada commit
`b4e1db7`. Repo itu dibekukan dan hanya dipakai untuk cross-check perilaku.

Dokumen ini menggantikan `STRUK-NATIVE-PORT-SPEC.md` di root repo, yang berisi
beberapa keputusan yang bertabrakan dengan ADR (socket ditahan sepanjang sesi,
soft delete, uang diterima ikut dicetak) dan sejumlah kalimat yang rusak.

---

## 1. Ringkasan

OtoNota Native adalah port aplikasi kasir bengkel motor dari Flutter ke Kotlin +
Jetpack Compose. Yang dikejar adalah kesetaraan perilaku, bukan kesetaraan kode:
setiap perilaku yang dipakai sehari-hari di aplikasi Flutter harus punya
padanan di Kotlin, kecuali yang memang diputuskan berbeda oleh ADR.

Alur inti tetap satu: buka aplikasi → ketuk layanan dari katalog → isi data
kendaraan → cetak struk ke printer thermal Bluetooth 58 mm → struk masuk
riwayat.

## 2. Ruang lingkup

Termasuk:

- Layar kasir: katalog layanan, keranjang, data kendaraan, pratinjau struk,
  total tagihan.
- Penyusunan byte ESC/POS dan pencetakan lewat RFCOMM ke Xantri BT-58D.
- Alur izin Bluetooth dua jalur (Android 11 vs 12+).
- Penyimpanan lokal katalog, profil bengkel, printer tersimpan.
- Riwayat struk di Firestore: daftar per bulan, ringkasan bulanan, pencarian,
  cetak ulang, hapus.
- Layar sukses dengan kalkulator kembalian.
- Layar pengaturan printer.
- Splash.

Tidak termasuk:

- Login, peran pengguna, multi-akun.
- Multi-bengkel (satu perangkat, satu bengkel).
- Laporan pajak, payment gateway, diskon, program loyalitas.
- Manajemen stok sparepart.
- Printer selain Xantri BT-58D, termasuk printer jaringan.
- Versi iOS, layout khusus tablet atau Android TV.
- Ekspor struk ke aplikasi pembukuan.

## 3. Sumber kebenaran

Jangan menebak ulang keputusan ini; semuanya sudah ditetapkan:

| Dokumen | Isi |
|---|---|
| `docs/adr/0001-socket-per-print.md` | Socket RFCOMM dibuka per pencetakan, tidak pernah di-cache |
| `docs/adr/0002-bluetooth-permissions.md` | Izin diminta saat dibutuhkan, dua jalur sesuai versi Android |
| `docs/adr/0003-firestore-without-auth.md` | Firestore tanpa auth, bentuk dokumen sama dengan Flutter, hapus bersifat permanen |
| `docs/adr/0004-single-module-manual-di.md` | Satu module, satu ViewModel per layar, DI manual |
| `docs/adr/0005-reprint-timestamp.md` | Cetak ulang memakai waktu transaksi asli plus stempel cetak ulang |
| `docs/adr/0006-separate-application-id.md` | `id.otonota.native`, namespace `id.otonota.nativeapp` |
| `GLOSSARY.md` | Bahasa domain; otoritatif untuk penamaan |
| `AGENTS.md` | Perintah build, gaya kode, aturan arsitektur |

## 4. Kondisi kode saat ini

Sudah ada dan lulus test:

- `MainActivity`, `CashierScreen`, `CashierUiState`, `CashierViewModel`.
- Komponen bersama: `OtoButton`, `OtoIcon`, `OtoTextField`, `PrinterStatusPill`,
  `ReceiptEdge`, `ReceiptSheet`, `ServiceTile`.
- Tema Material 3 di `ui/theme/`.
- `Rupiah`, `PlateNumberFormatter`, beserta unit test-nya.
- Domain: `CartLine`, `CatalogItem`, `ServiceCategory`, `PrinterStatus`,
  `SampleCatalog`.

Belum ada:

- Model `Receipt`, `ShopProfile`.
- Penyusun byte ESC/POS dan adapter printer RFCOMM.
- `OtoNotaApplication` sebagai titik perakitan dependency.
- Penyimpanan DataStore untuk katalog dan profil bengkel (`CatalogStore`,
  `ShopProfileStore`).
- `ReceiptRepository` berbasis Firestore.
- Layar riwayat, layar pengaturan printer, layar sukses.
- Alur izin Bluetooth.
- Splash.

Katalog masih `SampleCatalog` yang di-hardcode. Firebase belum di-wire:
`google-services.json` tidak ada dan plugin `google-services` sengaja tidak
dipasang.

## 5. Perilaku referensi dari aplikasi Flutter

Bagian ini hasil pembacaan kode Flutter, bukan ingatan. Kalau ada perubahan
perilaku terhadap Flutter, harus tercatat di bagian 9.

### 5.1 Alur kasir

1. Kasir mengetuk kartu layanan. Ketukan pertama membuat baris baru dengan
   jumlah 1; ketukan berikutnya pada item yang sama menaikkan jumlah baris yang
   sudah ada.
2. Jumlah bisa dinaikkan dan diturunkan. Menurunkan dari 1 menghapus baris.
3. Data kendaraan: Nomor Polisi, Jenis Motor, Nama Pelanggan. Ketiganya opsional
   dan berupa teks bebas. Jenis motor bukan dropdown; di Flutter isiannya teks.
4. Nomor Polisi divalidasi sebelum cetak kalau tidak kosong. Pola yang diterima
   Flutter: `^[A-Z]{1,2}\s[0-9]{1,4}(\s[A-Z]{1,3})?$`. Kalau tidak cocok,
   pencetakan dibatalkan dengan pesan, bukan dipaksa jalan.
5. Cetak dengan keranjang kosong ditolak dengan pesan, bukan mencetak struk
   kosong.
6. Total tagihan adalah penjumlahan subtotal seluruh baris. Subtotal tiap baris
   = harga satuan × jumlah.
7. Penyimpanan ke Firestore **hanya** dilakukan setelah byte berhasil terkirim
   ke printer. Tujuannya mencegah struk tercatat di riwayat padahal kertasnya
   tidak pernah keluar.
8. Setelah struk tercetak, aplikasi pindah ke layar sukses yang menampilkan
   kalkulator kembalian.

### 5.2 Layout struk ESC/POS

Kertas 58 mm, lebar 32 kolom, font monospace. Urutan perintah dari atas:

| Baris | Isi | Gaya |
|---|---|---|
| 1 | Nama bengkel di-`uppercase` | rata tengah, bold, double-height |
| 2 | 32 tanda `-` | normal |
| 3 | `dd/MM/yyyy HH:mm` waktu transaksi | normal |
| 4 | `Cetak Ulang: dd/MM/yyyy HH:mm` | hanya saat cetak ulang (ADR-0005) |
| 5 | `Nama : {pelanggan}` | hanya kalau nama pelanggan diisi |
| 6 | `Motor: {jenis} - {nomor polisi}` | hanya kalau salah satu terisi |
| 7 | 32 tanda `-` | normal |
| 8..n | `{jumlah}x {nama layanan}` kiri, `Rp {subtotal}` kanan | rata kanan pada kolom 32 |
| n+1 | 32 tanda `-` | normal |
| n+2 | `TOTAL` kiri, `Rp {total}` kanan | bold, double-height |
| akhir | 3 kali line feed, lalu perintah partial cut | perintah cut diabaikan printer |

Catatan penting:

- Baris `Motor:` menggabungkan jenis motor dan nomor polisi dengan pemisah
  `" - "`, dan hanya bagian yang terisi yang ikut digabung.
- Double-height tetap 32 kolom, jadi perataan kanan tidak bergeser.
- Uang diterima dan kembalian **tidak** dicetak. Keduanya hanya dihitung di
  layar sukses (lihat `GLOSSARY.md`).
- BT-58D tidak punya auto-cutter. Perintah cut tetap dikirim demi kesetaraan
  byte dengan Flutter, tapi printer mengabaikannya. Jangan merancang perilaku
  yang bergantung pada kertas terpotong.

### 5.3 Format Rupiah

`Rupiah.format` menghasilkan titik sebagai pemisah ribuan, tanpa desimal, dengan
awalan `Rp` dan satu spasi: `55000` → `Rp 55.000`. Nilai negatif diberi tanda
minus sebelum `Rp`. Ini sudah diimplementasi dan dites di `util/Rupiah.kt`.

Harga disimpan sebagai bilangan bulat rupiah, tidak pernah sebagai pecahan.

### 5.4 Bentuk dokumen Firestore

Koleksi `receipts` di project `bengkel-struk`. Nama field harus identik dengan
versi Flutter supaya riwayat kedua aplikasi terbaca silang:

| Field | Tipe | Catatan |
|---|---|---|
| `id` | string | ID dokumen, disimpan di dalam dokumen juga |
| `createdAt` | string ISO 8601 | Waktu transaksi, juga dipakai untuk query rentang bulan |
| `customerName` | string atau null | Opsional |
| `plateNumber` | string atau null | Opsional, sudah dinormalisasi |
| `vehicleModel` | string atau null | Jenis motor, opsional |
| `items` | array of map | Tiap elemen `{name, price, qty}`; tanpa id dan tanpa kategori |
| `totalAmount` | number | Bilangan bulat rupiah |
| `paidAmount` | number atau null | Selalu `null` dari aplikasi ini |
| `changeAmount` | number atau null | Selalu `null` dari aplikasi ini |

Ada juga dokumen `settings/shop_profile` dengan field `shopName`. Flutter menulis
ke dokumen ini setiap kali nama bengkel diubah, dan membacanya sekali saat
aplikasi dibuka untuk mengisi nama lokal kalau kosong.

Query riwayat: filter `createdAt` dari awal bulan sampai awal bulan berikutnya,
urut menurun. Ringkasan bulanan dihitung dari omzet dan jumlah struk pada bulan
yang sedang dipilih, dan tidak terpengaruh kata kunci pencarian.

Pencarian di layar riwayat mencocokkan nomor polisi, nama pelanggan, dan jenis
motor secara tidak peka huruf besar/kecil, di sisi klien setelah data bulan itu
dimuat. Ringkasan bulanan tetap dihitung dari seluruh struk bulan tersebut,
bukan dari hasil pencarian.

### 5.5 Penyimpanan lokal

Flutter memakai `SharedPreferences` dengan kunci `catalog`, `shopName`,
`printerName`, `printerAddress`. Isi katalog adalah JSON array `{name, price}`.

Versi Kotlin memakai DataStore Preferences, jadi kunci dan bentuk JSON milik
sendiri. Katalog native punya `id` dan `category` yang tidak dimiliki Flutter,
sehingga bentuk JSON lokal tidak perlu dan tidak akan identik. Yang wajib sama
hanya bentuk dokumen Firestore, karena itu data bersama.

Nama kunci DataStore belum ditetapkan. Tetapkan sekali di ticket penyimpanan
lokal dan jangan diubah setelah data pengguna ada.

### 5.6 Percobaan cetak

Per ADR-0001:

- Socket RFCOMM dibuka baru untuk setiap pencetakan, ditutup di blok `finally`.
- Setiap percobaan dibatasi 10 detik.
- Maksimal 3 percobaan dengan jeda 700 ms antar percobaan.
- Percobaan pertama pun membuka socket baru. Tidak ada socket yang diwarisi dari
  splash atau dari pencetakan sebelumnya.
- Error Android diterjemahkan menjadi pesan yang bisa dimengerti kasir, bukan
  ditelan diam-diam.

## 6. Model domain dan kontrak

Model di `domain/`, tanpa import Android:

- `CatalogItem` — `id`, `name`, `price` (Long, rupiah utuh), `category`. Sudah ada.
- `ServiceCategory` — enum untuk pewarnaan kartu. Sudah ada.
- `CartLine` — `item: CatalogItem`, `quantity: Int`, properti `subtotal`. Sudah ada.
- `PrinterStatus` — `SELECTED` atau `NOT_SELECTED`, diturunkan dari nama printer
  tersimpan. Sudah ada.
- `Receipt` — belum ada. Cermin dari `Receipt` Firestore: `id`, `createdAt`,
  `customerName`, `plateNumber`, `vehicleModel`, `items`, `totalAmount`.
  `paidAmount` dan `changeAmount` sengaja tidak dimodelkan karena tidak pernah
  diisi.
- `ShopProfile` — belum ada. Minimal `shopName`.

Kontrak di `domain/` sebagai interface:

- `ReceiptPrinter` — `suspend fun print(receipt: Receipt): PrintResult`.
  Implementasi nyata memegang socket; implementasi palsu dipakai di test.
- `ReceiptRepository` — simpan struk, alirkan struk per bulan, hapus struk.
- `CatalogStore` — baca dan tulis `List<CatalogItem>`.
- `ShopProfileStore` — baca dan tulis `ShopProfile`.

UI dan ViewModel hanya bicara lewat empat kontrak ini. Dependency dirakit di
`OtoNotaApplication` dan diteruskan lewat factory ViewModel (ADR-0004).

Pemetaan yang perlu diperhatikan: `CartLine` native membawa `CatalogItem`
lengkap, sedangkan `items` di Firestore hanya `{name, price, qty}`. Pemetaan
kedua arah dikerjakan di lapisan `ReceiptRepository`, bukan di model domain.

## 7. Layar

| Layar | Isi | Status |
|---|---|---|
| Splash | Logo dan nama aplikasi, jeda singkat, lalu masuk ke kasir | Belum |
| Kasir | Katalog, keranjang, data kendaraan, pratinjau struk, tombol cetak | Sudah, minus cetak |
| Sukses | Konfirmasi tercetak, kalkulator kembalian | Belum |
| Riwayat | Pemilih bulan, kartu omzet, pencarian, daftar struk, cetak ulang, hapus | Belum |
| Pengaturan printer | Pilih printer dari perangkat yang sudah dipasangkan | Belum |

Setiap layar punya satu ViewModel dengan `StateFlow<UiState>`. Tidak ada
navigasi bercabang di dalam alur transaksi.

Splash tidak menyambungkan printer. Di Flutter splash hanya jeda 1,8 detik;
perilaku "auto-connect" di `PRODUCT.md` sudah tidak berlaku karena ADR-0001.

Semua teks yang terlihat pengguna lewat `res/values/strings.xml`, dalam bahasa
Indonesia. Placeholder `message_print_not_ready`, `message_history_not_ready`,
dan `message_printer_settings_not_ready` dipakai sampai layarnya jadi, lalu
dihapus di ticket yang mengisi layar tersebut.

## 8. Urutan pekerjaan

Tracer bullet, tiap ticket harus bisa diuji sendiri:

1. **Model dan byte ESC/POS** — `Receipt` model, penyusun byte ESC/POS,
   assertion byte untuk struk normal, struk tanpa data kendaraan, dan struk
   cetak ulang. Murni JVM, tanpa hardware.
2. **Adapter printer** — `ReceiptPrinter` dengan socket RFCOMM per pencetakan,
   timeout 10 detik, retry 3 kali jeda 700 ms, penutupan socket di `finally`.
3. **Penyimpanan lokal** — `CatalogStore` dan `ShopProfileStore` di atas
   DataStore Preferences, menggantikan `SampleCatalog` dan nama bengkel
   placeholder.
4. **Izin Bluetooth** — jalur Android 11 dan 12+, diminta saat dibutuhkan.
5. **Layar sukses dan kalkulator kembalian** — murni UI dan state, bisa
   dikerjakan paralel dengan 2–4.
6. **Firestore** — hanya setelah aplikasi Android didaftarkan di Firebase
   Console dan `app/google-services.json` tersedia. `ReceiptRepository`, plugin
   `google-services`, dan penulisan struk setelah cetak sukses.
7. **Riwayat** — daftar per bulan, ringkasan bulanan, pencarian, cetak ulang,
   hapus dengan dialog konfirmasi.
8. **Pengaturan printer dan splash**.
9. **Perakitan `OtoNotaApplication`** — boleh dicicil di sepanjang ticket di
   atas, tapi harus selesai sebelum aplikasi bisa dijalankan utuh.

Ticket 1 dan 2 tidak bergantung pada Firebase maupun perangkat, jadi dikerjakan
lebih dulu. Ticket 6 dan 7 diblokir sampai langkah Firebase Console selesai;
langkah itu hanya bisa dilakukan pemilik repo.

## 9. Perilaku yang sengaja berbeda dari Flutter

Semua sudah tercatat di ADR; daftar ini untuk memudahkan pembacaan saat review:

- Socket printer tidak dipertahankan antar pencetakan (ADR-0001). Status printer
  hanya berarti "sudah dipilih", bukan "sedang tersambung".
- Izin Bluetooth diminta saat dibutuhkan, bukan saat aplikasi dibuka (ADR-0002).
- Cetak ulang memakai waktu transaksi asli dan menambahkan baris stempel cetak
  ulang (ADR-0005). Di Flutter, struk cetak ulang tercetak dengan jam cetak
  ulang.
- `applicationId` dan namespace berbeda dari aplikasi Flutter (ADR-0006).
- Baris bold — nama bengkel dan TOTAL — memakai `GS ! 0x01`, tinggi dobel saja.
  Flutter memakai `GS ! 0x11` yang juga melebarkan karakter, sehingga baris TOTAL
  yang dipadatkan 32 kolom terlipat jadi dua baris di kertas. Jumlah feed sebelum
  cut tetap 9 newline seperti Flutter.

## 10. Kriteria selesai

- `./gradlew test assembleDebug lint` hijau tanpa error.
- Byte struk untuk kasus normal, tanpa data kendaraan, dan cetak ulang punya
  test yang mengunci hasilnya.
- Nomor polisi yang formatnya tidak valid membatalkan cetak dengan pesan.
- Struk tersimpan di Firestore hanya setelah pencetakan berhasil.
- Dokumen baru di koleksi `receipts` bisa dibuka oleh aplikasi Flutter, dan
  dokumen lama buatan Flutter tampil benar di aplikasi native.
- Cetak ulang tidak membuat dokumen baru dan tidak mengubah `createdAt`.
- Hapus struk memakai dialog konfirmasi dan benar-benar menghapus dokumen
  (ADR-0003).
- Penolakan izin Bluetooth berakhir dengan pesan yang bisa dibaca kasir, bukan
  proses menggantung.
- Semua teks yang terlihat pengguna ada di `strings.xml`.

## 11. Konflik dokumen yang perlu dibereskan

Ditemukan saat menyusun spec ini. Tiga item pertama sudah dibereskan, item 4
masih terbuka:

1. ~~`PRODUCT.md` menyebut "soft-delete past transactions"~~. Sekarang menyebut
   hard delete sesuai ADR-0003.
2. ~~`PRODUCT.md` menyebut "printer auto-connect on splash" dan "disconnect →
   reconnect before every print"~~. Sekarang menyebut socket baru per
   pencetakan sesuai ADR-0001.
3. ~~`PRODUCT.md` menyebut `CONTEXT.md` sebagai glosarium~~. Sekarang
   `GLOSSARY.md`.
4. **Masih terbuka.** `PlateNumberFormatter` native belum punya padanan
   validasi pola nomor polisi yang dipakai Flutter. Perlu ditambahkan di ticket
   cetak.

## 12. Pertanyaan terbuka

1. Arah redesign visual (warna kategori layanan, `ReceiptSheet`, tepi kertas
   sobek) dibangun sebelum paritas perilaku selesai. Handoff meminta konfirmasi
   apakah ini arah resmi; kalau ya, perlu ADR karena rencana awal menyebut
   paritas dulu baru satu kali pass desain.
2. `targetSdk` masih 36, sedangkan lint menyarankan 37. Perlu keputusan sebelum
   dinaikkan, karena 37 membawa perubahan perilaku runtime.
