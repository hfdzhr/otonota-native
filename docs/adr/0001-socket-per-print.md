---
status: accepted
supersedes: ../otonota/docs/adr/0001-printer-disconnect-before-reconnect.md
---

# Buka socket printer baru untuk setiap pencetakan

Aplikasi Flutter memakai `print_bluetooth_thermal`, yang menyimpan socket
printer di variabel selama proses aplikasi hidup. Kalau koneksi mati diam-diam
(printer dimatikan, HP menganggur lama), variabelnya tetap terisi sehingga
`connect()` berikutnya langsung gagal, dan aplikasi hanya bisa pulih setelah
prosesnya dibunuh. Tambalannya adalah `disconnect()` sebelum setiap `connect()`.

Versi Compose membuang lapisan itu: printer dibicarakan lewat `BluetoothSocket`
RFCOMM langsung, dan socket diperlakukan sebagai benda sekali pakai — buka,
tulis byte ESC/POS, tutup di blok `finally`. Setiap percobaan dibatasi
`withTimeout(10 detik)` dan diulang maksimal tiga kali dengan jeda 700 ms.

Konsekuensinya: tidak ada state koneksi yang bisa basi, dan error asli Android
(`SecurityException`, `IOException`) bisa diterjemahkan menjadi pesan yang
spesifik. Status printer di layar utama berubah makna menjadi "printer sudah
dipilih", bukan "sedang tersambung". Masalah cetak di Samsung A56 yang tercatat
belum terverifikasi di ADR lama masih mungkin muncul; kalau iya, kandidat
berikutnya adalah UUID layanan SPP printer, yang sekarang bisa diperiksa
langsung karena kode koneksinya milik kita sendiri.
