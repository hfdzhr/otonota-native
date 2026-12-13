---
status: accepted
---

# Cetak ulang menampilkan waktu transaksi asli plus stempel cetak ulang

Versi Flutter menyusun teks struk dengan `DateTime.now()` di dalam builder,
termasuk saat dipanggil dari layar riwayat. Akibatnya struk cetak ulang terlihat
seperti transaksi baru pada jam cetak ulang.

Versi Compose meneruskan waktu transaksi ke builder. Cetak pertama memakai waktu
sekarang (sama seperti sebelumnya), sedangkan cetak ulang memakai `createdAt`
struk asli dan menambahkan satu baris tepat di bawah tanggal transaksi:

```
13/12/2026 09:14
Cetak Ulang: 13/12/2026 15:02
```

Label dan tanggal itu berjumlah 29 karakter, masih di bawah batas 32 kolom.
Cetak pertama tidak menampilkan baris tersebut, jadi hasil cetak pertama tetap
identik dengan versi Flutter. Cetak ulang berulang kali hanya mengubah stempel
waktunya, bukan tanggal transaksinya.
