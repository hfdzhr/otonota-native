---
status: accepted
---

# Notifikasi Suara QRIS lewat pembaca notifikasi lokal, terpisah dari Struk

Bengkel menerima pembayaran QRIS statis di dinding maupun dinamis lewat aplikasi
**balé merchant BTN** (`com.btnto.merchant`), yang secara bawaan hanya
membunyikan nada notifikasi sistem tanpa menyebut nominal. Akibatnya kasir
dengan tangan kotor oleh oli harus mengecek layar HP untuk memastikan dana
benar-benar masuk.

Karena `com.btnto.merchant` adalah aplikasi pihak ketiga dan OtoNota tidak
memiliki integrasi API/webhook bank maupun server perantara, **Notifikasi Suara
QRIS** dibangun di dalam OtoNota dengan membaca notifikasi sistem Android
(`NotificationListenerService`) dari `com.btnto.merchant` di perangkat yang
sama, menyaringnya secara ketat agar notifikasi promo atau non-pembayaran tidak
ikut terbaca, lalu menyuarakan nominalnya dalam terbilang bahasa Indonesia lewat
*Text-to-Speech* lokal secara berurutan.

Fitur ini sengaja dibuat berdiri sendiri dan tidak otomatis membuat, mengubah,
atau mengunci alur **Struk** maupun **Riwayat Struk** di OtoNota, karena banyak
pembayaran QRIS statis terjadi tanpa mencetak struk. Konsekuensinya:
- Aplikasi OtoNota dan `balé merchant` harus terpasang di perangkat Android yang
  sama, dan pengguna perlu memberi izin *Notification Access* secara manual
  (termasuk membuka *Pengaturan Terbatas* untuk APK sideload Android 13+).
- Pembacaan notifikasi bergantung pada format teks notifikasi `com.btnto.merchant`,
  sehingga panel diagnosa lokal di Pengaturan menyimpan beberapa teks notifikasi
  mentah terakhir untuk verifikasi lapangan tanpa mengirim data tersebut ke cloud.
- Perubahan ini tetap menjaga prinsip *local-first*: tidak ada integrasi
  *payment gateway* ataupun autentikasi bank di dalam OtoNota.
