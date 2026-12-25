# DESIGN.md — KeuanganKu (v1)

## 1. Arah Visual & Prinsip Anti-Slop
- **Tema:** Light-first dengan aksen biru bersih dan permukaan putih/abu-abu muda, terinspirasi dari tata letak *segmented tab*, daftar transaksi berkategori, dan *pie chart* laporan.
- **Aturan Anti-Slop:**
  - Hindari *gradient* ungu/neon, *glassmorphism*, atau *drop shadow* tebal.
  - Gunakan *flat surface* + *hairline border* (`1dp`) dan tipografi angka sejajar (*tabular numerals*) untuk nominal Rupiah.
  - Batasi warna semantik hanya untuk status keuangan (peringatan dini, pemasukan, pengeluaran, transfer).

## 2. Token Warna (Adaptasi Referensi)
- **Primary Blue:** `#1E88E5` (biru cerah untuk *header* ringkasan, *segmented control* aktif, dan tombol aksi utama).
- **Background / Canvas:** `#FFFFFF` (putih bersih untuk daftar dan latar utama).
- **Surface / Field:** `#F2F4F7` (abu-abu sangat muda untuk kotak nominal besar, *input field*, dan *chip* kategori non-aktif).
- **Border / Divider:** `#E4E7EC` (garis tipis netral untuk memisahkan baris transaksi dan *input*).
- **Text Primary / Secondary:** `#101828` untuk judul & nominal utama; `#667085` untuk label, tanggal, dan catatan.
- **Semantic Status:**
  - Pemasukan / Positif: `#12B76A` (hijau lembut).
  - Pengeluaran / Negatif: `#F04438` (merah-oranye lembut).
  - Peringatan Dini (80%): `#F79009` (amber).
  - Peringatan Kritis (95–100%+ / sisa hari masih panjang): `#D92D20` (merah).

## 3. Tipografi & Hierarki
- **Nominal Input Besar:** Tampil menonjol di atas form (contoh pola `Rp 1.245.452`).
- **Daftar Transaksi:** Baris ringkas 2 tingkat — kiri: ikon kategori + judul & tanggal; kanan: nominal (`+` / `-` / `Transfer`).
- **Angka Keuangan:** Selalu gunakan *tabular lining figures* agar titik/koma ribuan rata vertikal.

## 4. Navigasi & Struktur Layar v1
- **Bottom Navigation Bar (5 slot):**
  1. Beranda (ringkasan saldo, *strip* dompet, banner peringatan dini, transaksi terakhir)
  2. Riwayat (filter kategori, bulan, dompet, tipe transaksi)
  3. **+** (aksi cepat input transaksi di tengah)
  4. Laporan (*pie chart* pemasukan/pengeluaran, progres budget, ekspor CSV/JSON)
  5. Dompet & Pengaturan (Bank, E-Wallet, Tunai, Tabungan, tanggal pemasukan berikutnya)

## 5. Adaptasi Komponen Khusus KeuanganKu v1
- **Halaman Beranda:**
  - *Header* biru: total saldo aktif, ringkasan Pemasukan & Pengeluaran, serta **Banner Peringatan Dini** (muncul saat mendekati `budget + pemasukan`, menaikkan level jika sisa hari ke pemasukan berikutnya masih panjang).
  - *Strip* Multi-Dompet: kartu/chip ringkas untuk `Bank`, `E-Wallet`, `Tunai`, dan `Tabungan`.
  - *Anggaran Pengeluaran* & *Transaksi Terakhir* (dengan tautan `Lihat semua`).
- **Halaman Input Transaksi:**
  - *Segmented tab* di atas: `Pemasukan` | `Pengeluaran` | `Transfer`.
  - Saat `Pemasukan`: tampilkan baris **Potong ke Tabungan (%)** yang bisa diubah atau dimatikan (*opt-out*) sebelum simpan, plus tombol kecil **Rekomendasi Lokal** (dengan *fallback* **Copy Prompt**).
  - Saat `Transfer`: pilih `Dari Dompet` dan `Ke Dompet` (tidak dihitung sebagai pengeluaran).
- **Halaman Laporan:**
  - *Toggle* periode/bulan + *pie chart* kategori + daftar transaksi terfilter + tombol **Ekspor CSV** & **Backup/Restore JSON**.

## 6. Tech Stack & Arsitektur Lokal
- **Bahasa & UI:** Kotlin + Jetpack Compose (Material 3)
- **Database Lokal:** Room (SQLite)
- **State Management:** MVVM (ViewModel + StateFlow)
- **Export / Backup:** Storage Access Framework (SAF) bawaan Android (tanpa izin penyimpanan rumit)

## 7. Data Awal (Seed Data)
- **Dompet awal:** `Tunai`, `Bank`, `E-Wallet`, `Tabungan`.
- **Kategori Pemasukan:** `Gaji`, `Uang Saku`, `Bonus`, `Lainnya`.
- **Kategori Pengeluaran:** `Makan & Minum`, `Transportasi`, `Belanja`, `Hiburan`, `Tagihan`, `Lainnya`.

## 8. Larangan Visual & Cakupan (Guardrail v1)
- Jangan menambah fitur/layar di luar PRD v1 (tidak ada login, *cloud sync*, baca SMS otomatis, atau notifikasi latar belakang wajib).
