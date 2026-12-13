---
status: accepted
---

# applicationId terpisah dari aplikasi Flutter

Aplikasi baru memakai `id.otonota.native`, berbeda dari `id.otonota.app` milik
versi Flutter, sementara namespace Kotlin-nya `id.otonota.nativeapp` karena
`native` adalah kata kunci di Java dan tidak aman dipakai sebagai nama paket
sumber.

Alternatifnya — memakai `id.otonota.app` yang sama — berarti Android akan
menganggap build baru sebagai pembaruan aplikasi lama. Itu hanya bisa dipasang
kalau ditandatangani dengan keystore yang sama, dan efeknya aplikasi Flutter yang
sedang dipakai di lapak tertimpa oleh versi yang belum selesai.

Konsekuensinya dua aplikasi bisa terpasang berdampingan selama masa transisi,
keduanya memakai database Firestore yang sama sehingga riwayat langsung sinkron,
dan aplikasi Android untuk `id.otonota.native` perlu didaftarkan di Firebase
Console sebelum Firebase bisa dipakai. Nama paket ini sulit diubah setelah
dipasang di perangkat, jadi keputusan ini sengaja dicatat.
