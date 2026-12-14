# QA: Izin Bluetooth di Android 11 dan Android 12+

Dokumen ini menjelaskan dua jalur izin Bluetooth OtoNota dan cara mengujinya
secara manual. Aturan izinnya ada di `docs/adr/0002-bluetooth-permissions.md`,
kodenya di `app/src/main/java/id/otonota/nativeapp/permission/`.

## Dua jalur izin

`minSdk` aplikasi ini 30, jadi ada dua model izin yang harus dilayani.

### Android 11 (API 30) ke bawah

- Manifest mendeklarasikan `BLUETOOTH`, `BLUETOOTH_ADMIN`, dan
  `ACCESS_FINE_LOCATION`, semuanya dengan `android:maxSdkVersion="30"`.
- Tidak ada izin yang diminta saat runtime. Ketiganya normal permission yang
  diberikan saat aplikasi dipasang, dan `BluetoothPermissionPolicy`
  mengembalikan daftar kosong untuk API 30 ke bawah.
- Aplikasi tidak pernah memindai perangkat sendiri: kasir memilih Printer
  Tersimpan, lalu aplikasi hanya membuka socket RFCOMM ke printer itu.
- Karena tidak ada izin runtime, tidak ada dialog izin yang muncul dan tidak ada
  pesan penolakan yang bisa tampil. Status yang dilaporkan adalah
  `BluetoothPermissionStatus.NOT_REQUIRED`.

### Android 12 (API 31) ke atas

- Manifest mendeklarasikan `BLUETOOTH_CONNECT` dan `BLUETOOTH_SCAN`;
  `BLUETOOTH_SCAN` memakai `android:usesPermissionFlags="neverForLocation"`.
- Keduanya runtime permission, jadi harus diminta lewat dialog sistem.
- `BLUETOOTH_SCAN` tetap diminta walaupun aplikasi tidak pernah discovery, karena
  membuka socket RFCOMM membatalkan discovery yang sedang berjalan dan itu tetap
  butuh izin scan.
- Izin diminta saat dibutuhkan, bukan saat aplikasi dibuka: komposisi layar tidak
  pernah memanggil launcher, hanya `request()` dari `BluetoothPermissionState`
  yang memunculkan dialog.

## Perilaku saat izin ditolak

- Kasir menolak salah satu izin: hasil launcher dibaca sebagai
  `BluetoothPermissionStatus.DENIED`, dan `messageRes()` mengembalikan
  `R.string.bluetooth_permission_denied`. Alur cetak berhenti dengan pesan itu,
  bukan menggantung menunggu socket.
- Kasir menolak permanen ("Jangan tanya lagi"): hasilnya tetap `DENIED`, dengan
  pesan yang sama. Sistem tidak akan menampilkan dialog lagi, jadi kasir harus
  membuka Pengaturan > Aplikasi > OtoNota > Izin dan mengaktifkan izin Bluetooth
  secara manual.
- Kasir mengizinkan sebagian (misalnya connect disetujui, scan ditolak): status
  tetap `DENIED`, karena kedua izin dibutuhkan jalur cetak.
- Aplikasi tidak menutup diri dan tidak memaksa dialog berulang; kasir masih bisa
  memakai layar kasir untuk hal lain, hanya Cetak yang terhalang.

## Langkah reproduksi manual

Ini belum pernah dijalankan di device atau emulator sungguhan, jadi hasil di
bawah ini adalah ekspektasi, bukan catatan hasil uji.

### Android 11 (API 30)

1. Pasang aplikasi di emulator atau device Android 11.
2. Buka aplikasi dan tunggu layar kasir tampil.
3. Buka layar pengaturan printer.
4. Ekspektasi: tidak ada dialog izin Bluetooth sama sekali, dan
   `adb shell dumpsys package id.otonota.native | grep BLUETOOTH` hanya
   menampilkan izin `BLUETOOTH`/`BLUETOOTH_ADMIN` yang sudah diberikan saat
   install.
5. Tekan Cetak dengan printer sudah dipilih.
6. Ekspektasi: alur cetak lanjut sampai penyusunan byte ESC/POS, tanpa pernah
   meminta izin runtime.

### Android 12 (API 31) ke atas

1. Pasang aplikasi di emulator atau device Android 12 ke atas.
2. Jalankan aplikasi dan tunggu layar kasir tampil.
3. Ekspektasi: tidak ada dialog izin Bluetooth saat aplikasi dibuka.
4. Cabut izin lewat `adb shell pm revoke id.otonota.native android.permission.BLUETOOTH_CONNECT`
   dan `android.permission.BLUETOOTH_SCAN`.
5. Buka layar printer, pilih printer, lalu tekan Cetak.
6. Ekspektasi: dialog izin muncul untuk `BLUETOOTH_CONNECT` dan `BLUETOOTH_SCAN`
   saja, tidak pernah untuk izin lokasi.
7. Izinkan keduanya. Ekspektasi: status berubah menjadi
   `BluetoothPermissionStatus.GRANTED` dan alur cetak lanjut.
8. Ulangi langkah 4, lalu tolak dialognya. Ekspektasi: status `DENIED` dan pesan
   "OtoNota butuh izin Bluetooth untuk mencetak struk..." tampil.
9. Ulangi langkah 4, tolak dengan "Jangan tanya lagi", lalu tekan Cetak lagi.
   Ekspektasi: dialog tidak muncul lagi dan pesan yang sama langsung tampil.
