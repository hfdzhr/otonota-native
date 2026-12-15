# Keputusan preview — pemilihan Katalog Layanan

Status: disepakati dalam diskusi UX; **belum diterapkan di Android**. Dokumen ini tidak menyetujui palet oranye sebagai tema produksi. Preview interaktif ada di [`brand-orange-preview.html`](brand-orange-preview.html).

## Konteks dan alasan

Kasir terutama memakai HP. Pelanggan bisa meminta jasa atau sparepart yang tidak ada di beberapa pilihan awal. Pengguna yang lebih tua perlu nama utuh, harga jelas, tombol besar, dan posisi pilihan yang tidak berubah sendiri. Card dua kolom cocok untuk sedikit pilihan yang sering dipakai, tetapi kurang cocok untuk membaca seluruh katalog.

## Alur yang disepakati

- Formulir Nomor Polisi tetap berada di atas Pilihan Kasir, walaupun sebagian card perlu di-scroll pada HP.
- Pemilik menandai dan mengurutkan **maksimal enam Pilihan Kasir** secara manual lewat pengelolaan katalog. Card dua kolom menampilkan icon, nama, harga satuan, dan tombol **Tambah**. Setelah dipilih, hanya tombol **− / jumlah / +** yang mengubah jumlah; menyentuh nama atau harga tidak menambah transaksi.
- Tombol **Semua layanan** membuka halaman khusus berisi Katalog Layanan lengkap sebagai list satu kolom. Daftar langsung terlihat; pencarian nama opsional. Kasir bisa menambah beberapa entri sambil melihat jumlah dan Total Tagihan, lalu kembali dengan **Selesai**.
- Jika entri belum ada, kasir bisa membuatnya dari halaman katalog. Nama dan harga tersimpan untuk transaksi berikutnya, dan entri langsung masuk ke Rincian Layanan saat ini; halaman katalog tetap terbuka. Entri baru tidak otomatis menjadi Pilihan Kasir.
- Varian barang dengan harga berbeda adalah entri katalog berbeda, misalnya “Rantai tipe A” dan “Rantai tipe B”. Harga satuan katalog tidak diubah khusus untuk satu transaksi.
- Menghapus Pilihan Kasir hanya menghapusnya dari pilihan depan, bukan dari Katalog Layanan. Alur Cetak, struk, dan riwayat tidak berubah.

## Yang perlu diuji di perangkat

Cek keterbacaan nama panjang pada lebar HP dan font besar; apakah enam card mudah dijangkau setelah Nomor Polisi; apakah kasir menemukan entri yang belum ada tanpa salah menambah; dan apakah jumlah, harga satuan, serta Total Tagihan tetap jelas saat memilih beberapa entri. Preview web bukan bukti render Compose, Bluetooth, atau Firestore.
