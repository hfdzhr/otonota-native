---
status: accepted
---

# Riwayat struk di Firestore tanpa autentikasi

Riwayat struk dan ringkasan bulanan disimpan di Cloud Firestore project
`bengkel-struk`, koleksi `receipts`, memakai persistence offline bawaan SDK
Android. Tidak ada Firebase Authentication dan security rules dibiarkan terbuka
untuk baca-tulis.

Alasan: aplikasi ini dipakai satu kasir di satu perangkat, tidak ada peran
pengguna, dan tidak ada backend yang ingin dirawat. Membuka database tanpa auth
berarti keamanan bergantung pada kerahasiaan konfigurasi project; itu diterima
untuk data omzet bengkel perorangan, dan bisa dinaikkan nanti dengan App Check
atau auth kalau kebutuhan berubah.

Bentuk dokumen disamakan persis dengan versi Flutter: `createdAt` berupa string
ISO, `items` array of map, `totalAmount` number, dan `id` disimpan di dalam
dokumen. Ini supaya struk lama terbaca oleh aplikasi baru dan struk baru tetap
terbaca kalau aplikasi lama masih dipakai.

Menghapus struk adalah hard delete lewat dialog konfirmasi di layar riwayat.
ADR versi Flutter menyebut soft delete, tetapi kode yang berjalan selalu hard
delete; dokumen ini mengikuti perilaku yang benar-benar dipakai.
