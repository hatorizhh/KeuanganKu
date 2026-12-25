# DESIGN.md — KeuanganKu (v1)

## 1. Arah Visual & Prinsip Anti-Slop
- **Tema:** Light-first dengan aksen biru bersih dan permukaan putih/abu-abu muda, terinspirasi dari tata letak *segmented tab*, daftar transaksi berkategori, dan *pie chart* laporan pada referensi[span_2](start_span)[span_2](end_span)[span_3](start_span)[span_3](end_span).
- **Aturan Anti-Slop:**
  - Jangan pakai *gradient* ungu/neon, *glassmorphism*, atau *drop shadow* tebal.
  - Gunakan *flat surface* + *hairline border* (`1dp`) dan tipografi angka sejajar (*tabular numerals*) untuk nominal Rupiah.
  - Batasi warna semantik hanya untuk status keuangan (peringatan dini, pemasukan, pengeluaran, transfer).

## 2. Token Warna (Konseptual / Adaptasi Referensi)
- **Primary Blue:** Biru cerah untuk *header* ringkasan, *segmented control* aktif, dan tombol aksi utama (`Simpan Transaksi`)[span_4](start_span)[span_4](end_span)[span_5](start_span)[span_5](end_span).
- **Background / Canvas:** Putih bersih (`#FFFFFF`) untuk daftar dan latar utama.
- **Surface / Field:** Abu-abu sangat muda (`#F2F4F7` / `#F5F6F8`) untuk kotak nominal besar, *input field*, dan *chip* kategori non-aktif[span_6](start_span)[span_6](end_span)[span_7](start_span)[span_7](end_span).
- **Border / Divider:** Garis tipis netral untuk memisahkan baris transaksi dan *input*.
- **Text Primary / Secondary:** Gelap netral untuk judul & nominal utama; abu-abu sedang untuk label, tanggal, dan catatan[span_8](start_span)[span_8](end_span)[span_9](start_span)[span_9](end_span).
- **Semantic Status:**
  - Pemasukan / Positif: Hijau/Teal lembut.
  - Pengeluaran / Negatif: Oranye-Merah lembut.
  - Peringatan Dini (80%): Amber.
  - Peringatan Kritis (95–100%+ / sisa hari masih panjang): Merah.

## 3. Tipografi & Hierarki
- **Nominal Input Besar:** Tampil menonjol di atas form (contoh pola `Rp ...`)[span_10](start_span)[span_10](end_span)[span_11](start_span)[span_11](end_span).
- **Daftar Transaksi:** Baris ringkas 2 tingkat — kiri: ikon kategori + judul & tanggal; kanan: nominal (`+` / `-` / `Transfer`)[span_12](start_span)[span_12](end_span)[span_13](start_span)[span_13](end_span).
- **Angka Keuangan:** Selalu gunakan *tabular lining figures* agar titik/koma ribuan rata vertikal.

## 4. Navigasi & Struktur Layar v1
- **Bottom Navigation Bar (5 slot):**
  1. Beranda (ringkasan saldo, *strip* dompet, banner peringatan dini, transaksi terakhir)[span_14](start_span)[span_14](end_span)
  2. Riwayat / Jadwal (filter kategori, bulan, dompet, tipe transaksi)[span_15](start_span)[span_15](end_span)[span_16](start_span)[span_16](end_span)
  3. **+** (aksi cepat input transaksi di tengah)[span_17](start_span)[span_17](end_span)[span_18](start_span)[span_18](end_span)
  4. Laporan (pie chart pemasukan/pengeluaran, progres budget, ekspor CSV/JSON)[span_19](start_span)[span_19](end_span)
  5. Dompet & Pengaturan (Bank, E-Wallet, Tunai, Tabungan, tanggal pemasukan berikutnya)

## 5. Adaptasi Komponen Khusus KeuanganKu v1
- **Halaman Beranda:**
  - *Header* biru: total saldo aktif, ringkasan Pemasukan & Pengeluaran, serta **Banner Peringatan Dini** (muncul saat mendekati `budget + pemasukan`, menaikkan level jika sisa hari ke pemasukan berikutnya masih panjang).
  - *Strip* Multi-Dompet: kartu/chip ringkas untuk `Bank`, `E-Wallet`, `Tunai`, dan `Tabungan`.
  - *Anggaran Pengeluaran* & *Transaksi Terakhir* (dengan tautan `Lihat semua`)[span_20](start_span)[span_20](end_span).
- **Halaman Input Transaksi:**
  - *Segmented tab* di atas: `Pemasukan` | `Pengeluaran` | `Transfer` (adaptasi dari tab Pemasukan/Pengeluaran di referensi)[span_21](start_span)[span_21](end_span)[span_22](start_span)[span_22](end_span).
  - Saat `Pemasukan`: tampilkan baris **Potong ke Tabungan (%)** yang bisa diubah atau dimatikan (*opt-out*) sebelum simpan, plus tombol kecil **Rekomendasi Lokal** (dengan *fallback* **Copy Prompt**).
  - Saat `Transfer`: pilih `Dari Dompet` dan `Ke Dompet` (tidak dihitung sebagai pengeluaran).
- **Halaman Laporan:**
  - *Toggle* periode/bulan + *pie chart* kategori + daftar transaksi terfilter + tombol **Ekspor CSV** & **Backup/Restore JSON**[span_23](start_span)[span_23](end_span).

## 6. Larangan Visual (Guardrail)
- Jangan menambah fitur/layar di luar PRD v1 (tidak ada login, *cloud sync*, baca SMS otomatis, atau notifikasi latar belakang wajib).
