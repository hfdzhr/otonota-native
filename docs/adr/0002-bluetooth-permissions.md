---
status: accepted
---

# Izin Bluetooth: dua jalur, diminta saat dibutuhkan

`minSdk` aplikasi ini 30, jadi ada dua model izin yang harus didukung:
Android 11 memakai `BLUETOOTH`, `BLUETOOTH_ADMIN`, dan izin lokasi; Android 12
ke atas memakai `BLUETOOTH_CONNECT` dan `BLUETOOTH_SCAN`.

`BLUETOOTH_SCAN` tetap dideklarasikan walaupun aplikasi tidak pernah memindai
perangkat sendiri, karena membuka koneksi RFCOMM membatalkan discovery yang
sedang berjalan, dan itu tetap butuh izin scan.

Izin diminta saat pertama kali dibutuhkan — ketika kasir membuka layar printer
atau menekan Cetak — bukan saat aplikasi dibuka. Penolakan izin harus berujung
pada pesan yang bisa dimengerti kasir, bukan pada proses yang menggantung.
