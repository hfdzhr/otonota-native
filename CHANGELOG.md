# Changelog

Semua perubahan penting pada proyek **OtoNota Native** dicatat di file ini.

Format mengikuti [Keep a Changelog](https://keepachangelog.com/id-ID/1.1.0/) dan
penomoran versi mengikuti [Semantic Versioning](https://semver.org/lang/id/):
`MAJOR.MINOR.PATCH[-stage.N]` (`alpha` → `beta` → stabil `1.0.0`).

## [Unreleased]

## [0.1.0-alpha.1] - 2026-12-20

### Added
- Alur lengkap kasir bengkel: `Splash`, `Kasir`, `Pembayaran`, `Struk Tercetak`, `Riwayat Struk`, dan `Pengaturan`.
- Pencatatan kendaraan (Nomor Polisi, Pelanggan, Jenis Motor, Nomor HP opsional) dan katalog layanan (`Pilihan Kasir` + `Semua Layanan` + pencarian + tambah/ubah/hapus entri + ubah harga per struk).
- Tiga metode pembayaran (`Tunai` dengan kalkulator kembalian otomatis, `QRIS`, dan `Transfer` dengan kartu rekening bengkel & tombol salin detail rekening).
- Pencetakan thermal ESC/POS 58 mm (32 kolom) lewat socket RFCOMM per cetak serta cetak ulang dengan stempel waktu asli (`ADR-0001`, `ADR-0005`).
- Ekspor struk digital sebagai gambar PNG bergaya perbankan ke Galeri (`Pictures/OtoNota`) dan bagikan langsung ke WhatsApp/aplikasi lain.
- Pengaturan Profil Bengkel, Rekening Transfer, perangkat Printer Bluetooth terpasang, serta 4 pilihan **Ukuran tampilan** (`Kecil`, `Sedang`, `Besar`, `Ekstra Besar`).
- Sinkronisasi riwayat struk dan profil bengkel ke Cloud Firestore tanpa auth (`ADR-0003`) serta penyimpanan lokal lewat DataStore Preferences.
- Tampilkan versi aplikasi di halaman Pengaturan.

### Changed
- Pembaruan sistem desain ke gaya pill-floating (Oranye `#F08131`, Hitam `#141518`, Abu `#F5F6F8`) dengan font **Lexend** dan **JetBrains Mono** untuk keterbacaan pengguna usia 50+.
