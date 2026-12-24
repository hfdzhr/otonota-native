# Glosarium: OtoNota

Istilah domain aplikasi kasir bengkel motor. Dokumen ini hanya berisi bahasa
domain, bukan keputusan teknis.

## Inti

**Struk**:
Catatan final dari satu sesi layanan bengkel untuk pelanggan, yang dicetak ke
kertas thermal 58 mm.
_Hindari_: nota, invoice, bill

**Waktu Transaksi**:
Waktu saat struk pertama kali berhasil dicetak dan tercatat. Dipakai sebagai
penanda struk, termasuk saat struk itu dicetak ulang.
_Hindari_: tanggal cetak, timestamp

**Rincian Layanan**:
Daftar pekerjaan dan sparepart pada satu struk, masing-masing dengan nama,
jumlah, dan harga satuan. Harga satuan pada struk dapat berbeda dari harga
bawaan di Katalog Layanan tanpa mengubah harga bawaan tersebut.
_Hindari_: item, line item, detail

**Nomor Polisi**:
Plat kendaraan pelanggan, ditulis dengan format huruf wilayah, angka, dan seri
huruf. Boleh kosong kalau pelanggan tidak mau menyebutkannya.
_Hindari_: plat, plate, nopol

**Pelanggan**:
Pemilik kendaraan yang dilayani. Nama pelanggan bersifat opsional; struk bisa
tercetak tanpa nama.
_Hindari_: customer, klien

**Total Tagihan**:
Jumlah yang harus dibayar pelanggan, yaitu penjumlahan seluruh rincian layanan.

**Uang Diterima** dan **Kembalian**:
Jumlah uang tunai yang diserahkan pelanggan dan selisihnya terhadap total
tagihan. Keduanya hanya dihitung di layar, tidak disimpan ke riwayat.

## Riwayat & Laporan

**Riwayat Struk**:
Kumpulan struk yang sudah tercetak, dilihat per bulan kalender. Struk dalam
riwayat bisa dicari berdasarkan nomor polisi, nama pelanggan, atau jenis motor,
dicetak ulang, dan dihapus.

**Cetak Ulang**:
Mencetak kembali struk yang sudah ada dengan **waktu transaksi aslinya**, lalu
menambahkan satu baris berisi waktu cetak ulang tersebut. Cetak ulang tidak
membuat catatan baru di riwayat dan tidak mengubah struk aslinya.
_Hindari_: reprint struk baru, duplikat

**Ringkasan Bulanan**:
Omzet dan jumlah struk pada satu bulan kalender yang sedang dipilih. Pencarian
di riwayat tidak mempengaruhi ringkasan ini.
_Hindari_: laporan, rekap omzet

## Pengaturan

**Profil Bengkel**:
Nama bengkel yang tampil di bagian atas setiap struk. Tersimpan di perangkat
dan ikut tersalin ke penyimpanan cloud agar tidak perlu diketik ulang.

**Katalog Layanan**:
Daftar pekerjaan bengkel dan sparepart dengan nama serta harga bawaan, yang
tersedia untuk dipilih saat membuat struk. Entri bisa ditambah, diubah, dan
dihapus sesuai kebutuhan bengkel.

**Pilihan Kasir**:
Bagian dari Katalog Layanan yang dipilih dan diurutkan oleh pemilik bengkel
agar mudah diakses saat membuat struk. Entri lain tetap ada di katalog.
_Hindari_: favorit otomatis

**Printer Tersimpan**:
Printer Bluetooth yang sudah dipilih kasir. Statusnya hanya berarti "sudah
dipilih", bukan "sedang tersambung".

## Pembayaran

**Notifikasi Suara QRIS**:
Suara lisan dari perangkat kasir yang membacakan nominal pembayaran QRIS yang
baru masuk ke aplikasi merchant di perangkat yang sama.
_Hindari_: notifikasi voice, voice over, suara bawaan (untuk bunyi sistem biasa)
