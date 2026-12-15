# ServisTrack

Aplikasi Android untuk layanan servis elektronik lokal: pelanggan mencari teknisi, mengajukan servis, memantau status pengerjaan, memberi komentar & rating, dan berchat; teknisi mengelola layanan, menerima order, menetapkan estimasi selesai, dan menyelesaikan servis.

> Repo: `ServisTask` · Nama aplikasi: **ServisTrack** · Paket: `com.servistrack.app`

## Unduh APK

APK siap pasang tersedia di halaman **Releases**:

- Unduh langsung: [ServisTrack-debug.apk (versi terbaru)](https://github.com/zaqiabdillah123/ServisTask/releases/latest/download/ServisTrack-debug.apk)
- Semua rilis: [github.com/zaqiabdillah123/ServisTask/releases](https://github.com/zaqiabdillah123/ServisTask/releases)

Persyaratan: Android 7.0 (API 24) atau lebih baru. Setelah file APK diunduh, buka filenya dan izinkan **"Install unknown apps"** untuk aplikasi yang membukanya (Files/Chrome), lalu tekan **Install**.

## Akun Default

Akun dibuat otomatis saat aplikasi pertama kali dijalankan (lihat `AkunDefault.kt`). Semua kata sandi: `123123`.

| Peran | Nama | Email |
|-------|------|-------|
| Pelanggan | user | user@gmail.com |
| Teknisi | Dhiny anandhya rasti | dhiny@gmail.com |
| Teknisi | Rehan Alfarizi | rehan@gmail.com |
| Teknisi | Fabil Ghani | fabil@gmail.com |

## Logika Aplikasi

### 1. Autentikasi & peran
- Login memakai email + kata sandi; kata sandi dicocokkan dengan hash **BCrypt** (cost 12) di tabel `pengguna`.
- Ada dua peran: `Role.PELANGGAN` (pelanggan) dan `Role.ADMIN` (teknisi). Setelah login, aplikasi membuka rute `home/pelanggan/{id}` atau `home/teknisi/{id}` sesuai peran.
- Pendaftaran pelanggan memakai dropdown wilayah bertingkat **Provinsi → Kabupaten/Kota → Kecamatan** (kecamatan boleh diketik manual), lalu alamat jalan disimpan ke tabel `pengguna` dan `alamat` (utama).
- Pendaftaran teknisi menambah kategori keahlian, pengalaman, sertifikat, area jangkauan, dan deskripsi toko; layanan servis dibuat otomatis dari kategori yang dipilih.

### 2. Sisi pelanggan
1. Beranda menampilkan daftar teknisi dari Room (`observeTeknisi`) digabung rating rata-rata (`observeRingkasan`) lewat `combine`.
2. Filter pencarian, kategori keahlian, dan jenis layanan (On-Site / Drop-Off) berjalan reaktif tanpa mereset pilihan pengguna.
3. Kartu teknisi → detail → **Pesan Servis** membuka form pengajuan (nama barang, merek, model, kategori, keluhan).
4. `PesananRepository.buatPengajuan()` menyimpan semuanya dalam satu transaksi: barang, pesanan (dengan `teknisiId` sejak awal), dan riwayat status awal `MENUNGGU`.
5. Detail pesanan memantau progres secara real-time: status, estimasi siap dari teknisi, nama pemilik, nomor HP, alamat pengerjaan.
6. Setelah selesai pelanggan bisa mengirim **komentar** dan **rating bintang 1–5**; rating teknisi langsung diperbarui karena dihitung dari tabel `ulasan`.
7. **Chat internal dua arah** dengan teknisi; satu percakapan per pasangan pengguna (`conversationId = "min-max"` id kedua pihak).

### 3. Sisi teknisi
1. Dashboard dengan toggle **Online/Offline** dan statistik order.
2. Kelola layanan servis: aktif/nonaktif tanpa menghapus kartu (`setAktif`).
3. Order yang tampil hanya pesanan dengan `teknisiId` miliknya - query Room `WHERE teknisiId = :teknisiId` mencegah kebocoran data antar-teknisi.
4. **Terima order** → tentukan tanggal/jam estimasi siap → status berubah menjadi `DIPERBAIKI` dan riwayat tercatat.
5. Alur 3 tahap: Menunggu Konfirmasi → Sedang Diperbaiki → Selesai (`ubahStatus` menulis riwayat dan tanggal selesai).
6. Balas chat pelanggan, edit profil (wilayah, kategori, sertifikat, metode layanan), atau hapus akun permanen (transaksi hapus semua data terkait).

### 4. Status pesanan
`MENUNGGU`, `DIPERIKSA`, `MENUNGGU_PERSETUJUAN`, `DISETUJUI`, `DITOLAK`, `DIPERBAIKI`, `SELESAI`, `DIBATALKAN`.

## Arsitektur

MVVM + Reactive Flow:

```
Jetpack Compose UI  ->  ViewModel (StateFlow/combine/flatMapLatest)
                    ->  Repository (logika bisnis, withTransaction)
                    ->  Room DAO (Flow, @Transaction)
                    ->  SQLite (servistrack.db, Room v13)
```

- **Bahasa:** Kotlin · **UI:** Jetpack Compose + Material 3 · **Navigasi:** Navigation Compose
- **Database:** Room 13 (10 tabel: `pengguna`, `alamat`, `barang`, `pesanan_servis`, `riwayat_status`, `pembayaran`, `layanan_servis`, `tempat_servis`, `ulasan`, `chat_messages`)
- **State:** Coroutines + Flow / StateFlow
- **Keamanan sandi:** BCrypt (`at.favre.lib`, cost 12)
- **Data:** lokal di perangkat (offline-first), tanpa server eksternal

Struktur utama:

```
app/src/main/java/com/servistrack/app/
├── MainActivity.kt          # NavHost & seluruh rute
├── ServisTrackApplication.kt# database + seeder akun default
├── data/
│   ├── AkunDefault.kt       # seeder 3 teknisi + 1 pelanggan
│   ├── local/{entity,dao,database,relation}
│   └── repository/
├── domain/model/            # Role, ServisStatus, dll.
└── ui/{auth,components,home,theme}
```

## Build dari Source

```bash
# butuh JDK 11+ dan Android SDK (Android Studio)
git clone https://github.com/zaqiabdillah123/ServisTask.git
cd ServisTask
./gradlew assembleDebug
```

APK hasil build ada di `app/build/outputs/apk/debug/app-debug.apk`.

Dokumentasi teknis lengkap (arsitektur, diagram, penjelasan baris kode) ada di file `Dokumentasi_Aplikasi_ServisTrack.docx`.
