# ProjectPBO_LabTrack

# 🧪 LAB-TRACK (Laboratory Tool & Resource Access Control Kit)

> **LAB-TRACK** adalah aplikasi manajemen laboratorium berbasis **Object-Oriented Programming (PBO)** menggunakan bahasa Pemrograman Java. Aplikasi ini dirancang untuk menyelesaikan permasalahan pencatatan manual peminjaman alat laboratorium di perguruan tinggi secara digital, transparan, dan terintegrasi.

---

## 📌 Pendahuluan & Latar Belakang

Pengelolaan laboratorium komputer, informatika, maupun laboratorium teknik di perguruan tinggi membutuhkan efisiensi tinggi dalam hal manajemen inventaris dan aset. Pencatatan manual menggunakan buku besar sering kali menimbulkan berbagai kendala operasional:
- ❌ **Informasi Stok Tidak Real-Time:** Peminjam harus datang langsung ke lab hanya untuk mengecek ketersediaan alat.
- ❌ **Keterlambatan Pengembalian:** Tidak adanya pengingat otomatis jatuh tempo.
- ❌ **Kerusakan & Kehilangan Aset:** Penelusuran penanggung jawab terakhir atas alat yang rusak/hilang sulit dilakukan.
- ❌ **Beban Administrasi Laboran:** Pembuatan rekapitulasi penggunaan dan komputasi denda memakan waktu lama.

**LAB-TRACK** hadir sebagai solusi berbasis objek (*Object-Oriented*) yang mengotomatisasi seluruh alur peminjaman, pemeriksaan ketersediaan stok, verifikasi kondisi fisik pengembalian, hingga komputasi denda polimorfik.

---

## 🎯 Kriteria & Pilar PBO dalam Rancangan

Aplikasi ini dirancang dengan memenuhi 4 Pilar Utama Pemrograman Berorientasi Objek:

1. **🔒 Enkapsulasi (*Encapsulation*):** Atribut sensitif seperti `stok`, `password`, dan `hargaSewa` diset sebagai `private`. Pengubahan stok hanya dapat dilakukan melalui method resmi (`tambahStok()`, `kurangiStok()`) yang memvalidasi aturan bisnis (misal: stok tidak boleh negatif).
2. **🧬 Pewarisan (*Inheritance*):** 
   - Hierarchy Pengguna: Class `Mahasiswa`, `Dosen`, dan `AdminLab` mewarisi `abstract class Pengguna`.
   - Hierarchy Aset: Class `BarangElektronik` dan `BarangKonsumabel` mewarisi `abstract class BarangLab`.
3. **🎭 Polimorfisme (*Polymorphism*):** Penanganan denda dinamis menggunakan interface `HitungDenda` yang diimplementasikan secara terpisah oleh class `DendaTerlambat` (denda harian) dan `DendaKerusakan` (persentase fisik barang).
4. **📦 Abstraksi (*Abstraction*):** Menyembunyikan kompleksitas detail teknis melalui `abstract class` (`Pengguna`, `BarangLab`) dan `interface` (`HitungDenda`).

---

## 🏗️ Struktur Diagram Kelas (Class Diagram)

```text
+---------------------------------------------------------------------------------------------------+
|                                     DIAGRAM KELAS LAB-TRACK                                       |
+---------------------------------------------------------------------------------------------------+

 1. HIERARKI PENGGUNA (Inheritance):
    [Abstract Class] Pengguna (#idUser, #nama, #email, #password) <--- [Inherits]
         |---> Mahasiswa (+nim, +prodi | +buatPeminjaman())
         |---> Dosen (+nidn, +departemen | +buatPeminjamanPrioritas())
         |---> AdminLab (+nip, +jabatan | +approvePeminjaman(), +prosesPengembalian())

 2. HIERARKI INVENTARIS BARANG (Inheritance):
    [Abstract Class] BarangLab (#kodeBarang, #namaBarang, #stok) <--- [Inherits]
         |---> BarangElektronik (+dayaListrik, +statusKalibrasi)
         |---> BarangKonsumabel (+tglKedaluwarsa, +isHabisPakai)

 3. STRUKTUR TRANSAKSI & KOMPOSISI (Composition & Association):
    [TransaksiPeminjaman] 1 ---- * [ItemPeminjaman] * ---- 1 [BarangLab]
    [TransaksiPeminjaman] 1 ---- 0..1 [PengembalianLab]

 4. POLIMORFISME DENDA (Interface & Realization):
    <<Interface>> HitungDenda (+hitungDenda(hari, nilaiBarang): double)
         ^                             ^
         | (implements)                | (implements)
    [DendaTerlambat]              [DendaKerusakan]

+---------------------------------------------------------------------------------------------------+

```
<img width="1932" height="1142" alt="LAB TRACK V3 REVISI drawio" src="https://github.com/user-attachments/assets/4ae4bba5-0a6c-4651-b28c-831d32b495ed" />

## ✨ Fitur Utama Sistem

- **Dashboard Berbasis Peran (Role-Based Access Control)**:
  - 🎓 **Mahasiswa**: Peminjaman praktikum (Maksimal 3 item/transaksi, durasi pinjam maksimal 7 hari).
  - 👨‍🏫 **Dosen**: Peminjaman prioritas riset (Dapat meminjam lebih dari 3 item, durasi pinjam maksimal 30 hari).
  - 🛠️ **Admin Lab / Laboran**: Manajemen master inventaris, verifikasi pengajuan (*Approve/Reject*), pemrosesan pengembalian, dan pencetakan rekapitulasi laporan bulanan.
- **Katalog Alat Real-Time:** Menampilkan data inventaris, ketersediaan stok, serta detail spesifikasi alat.
- **Manajemen Peminjaman & Pengembalian:** Pencatatan transaksi peminjaman lengkap dengan tanggal jatuh tempo dan verifikasi kondisi fisik barang saat dikembalikan (Baik / Rusak Ringan / Rusak Berat / Hilang).
- **Kalkulasi Denda Otomatis:** Perhitungan denda otomatis berbasis keterlambatan waktu maupun denda persentase kerusakan fisik.
- **Rekapitulasi Laporan:** Fitur pembuatan rekap laporan bulanan untuk Admin Lab.

---

## 🚀 Panduan Penggunaan Aplikasi

### 1. Memulai Aplikasi & Login
1. Jalankan aplikasi melalui kelas `App.java` dan `LabTrackGUI.java` pada package `id.ac.untidar.labtrack.ui`.
2. Pada layar utama **Login**, dapat:
   - Memasukkan **Email Kampus** dan **Password** terdaftar.
   - Menggunakan tombol **Uji Coba Cepat** (`Akun Mhs`, `Akun Dosen`, `Akun Admin`) untuk masuk instan.
   - Mengklik **Daftar Akun Baru (Registrasi)** untuk mendaftarkan akun baru sesuai perannya.

---

### 2. Panduan Pengguna: Mahasiswa
1. **Melihat Katalog Alat**: Masuk ke **Tab 1 (Katalog Alat Laboratorium)** untuk mengecek kode, lokasi rak, dan stok barang yang tersedia.
2. **Mengajukan Peminjaman**:
   - Pindah ke **Tab 2 (Ajukan & Riwayat Peminjaman Saya)**.
   - Pilih barang dari *dropdown*, tentukan jumlah (maks. 3 item), dan isi durasi (maks. 7 hari).
   - Klik **Ajukan Peminjaman**. Status transaksi awal adalah **`DIAJUKAN`** (Pending).
3. **Membatalkan Pengajuan**: Pilih transaksi yang masih berstatus **`DIAJUKAN`** di tabel riwayat, lalu klik **Batalkan Pengajuan Terpilih**.

---

### 3. Panduan Pengguna: Dosen
1. **Mengajukan Peminjaman Prioritas Riset**:
   - Masuk ke **Tab 2 (Ajukan & Riwayat Peminjaman Saya)**.
   - Dosen dapat memilih alat laboratorium dengan kuota **lebih dari 3 item** dan durasi pinjam **hingga 30 hari**.
2. **Monitoring Status**: Pantau status verifikasi dari Admin Lab langsung melalui tabel riwayat transaksi peminjaman.

---

### 4. Panduan Pengguna: Admin Lab / Laboran
1. **Kelola Inventaris Barang (Tab 1)**:
   - Isi form data barang (Kode, Nama, Kategori, Stok, Lokasi, Harga Estimasi).
   - Klik **Simpan Barang** untuk menambah barang baru ke katalog laboratorium.
2. **Verifikasi Pengajuan (Tab 2)**:
   - Pilih transaksi pengguna di tabel verifikasi.
   - Klik **Setujui Peminjaman (Approve)** untuk menyetujui (stok fisik barang akan otomatis dipotong).
   - Klik **Tolak Peminjaman (Reject)** untuk menolak pengajuan.
3. **Memproses Pengembalian Alat & Kalkulasi Denda (Tab 2)**:
   - Pilih transaksi peminjaman berstatus **`DISETUJUI`**.
   - Masukkan durasi **Keterlambatan (hari)** dan pilih **Kondisi Alat** (`BAIK`, `RUSAK_RINGAN`, `RUSAK_BERAT`, atau `HILANG`).
   - Klik **Proses Pengembalian & Hitung Denda**.
   - Pop-up ringkasan denda akan muncul dan stok alat fisik yang berkondisi baik akan dikembalikan ke katalog.
4. **Mencetak Laporan Bulanan (Tab 3)**:
   - Klik **Generate Rekap Laporan Bulanan** untuk mencetak rekapitulasi total transaksi, akumulasi pendapatan denda, serta tanggal cetak laporan.

---

### 🛠️ Prasyarat & Cara Menjalankan

#### Prasyarat System
- **Java Development Kit (JDK)** 17 atau lebih baru.
- **IDE**: Apache NetBeans (REKOMENDASI), IntelliJ IDEA, VS Code, atau Git Bash/Terminal.

---

## 📂 Struktur Repositori

```text
Struktur package Java untuk proyek LAB-TRACK (id.ac.untidar.labtrack):
labtrack/
└── src/main/java/id/ac/untidar/labtrack/
    ├── model/
    │   Pengguna, Mahasiswa, Dosen, AdminLab,
    │   AksiPeminjam, AksiAdmin,
    │   BarangLab, BarangElektronik, BarangKonsumabel, KatalogInventaris,
    │   TransaksiPeminjaman, ItemPeminjaman, PengembalianLab,
    │   LaporanPeminjaman
    ├── strategy/
    │   HitungDenda, DendaTerlambat, DendaKerusakan
    ├── notification/	
    │   Notifikasi, NotifikasiKonsol, NotifikasiEmail
    ├── repository/
    │   BarangRepository, TransaksiRepository,
    │   └── memory/
    │       MemoryBarangRepository, MemoryTransaksiRepository
    ├── service/
    │   PeminjamanService, PengembalianService,
    │   InventarisService, LaporanService
    ├── ui/
    │   App.java, LabTrackGUI.java       // merakit semua objek (CLI & GUI)
    └── Labtrack.java

