DESIGN.md — KeuanganKu (v1)
​1. Arah Visual & Prinsip Anti-Slop
​Tema: Light-first dengan aksen biru bersih dan permukaan putih/abu-abu muda, terinspirasi dari tata letak segmented tab, daftar transaksi berkategori, dan pie chart laporan.
​Aturan Anti-Slop:
​Jangan pakai gradient ungu/neon, glassmorphism, atau drop shadow tebal.
​Gunakan flat surface + hairline border (1dp) dan tipografi angka sejajar (tabular numerals) untuk nominal Rupiah.
​Batasi warna semantik hanya untuk status keuangan (peringatan dini, pemasukan, pengeluaran, transfer).
​2. Token Warna (Konseptual / Adaptasi Referensi)
​Primary Blue: Biru cerah untuk header ringkasan, segmented control aktif, dan tombol aksi utama (Simpan Transaksi).
​Background / Canvas: Putih bersih (#FFFFFF) untuk daftar dan latar utama.
​Surface / Field: Abu-abu sangat muda (#F2F4F7 / #F5F6F8) untuk kotak nominal besar, input field, dan chip kategori non-aktif.
​Border / Divider: Garis tipis netral untuk memisahkan baris transaksi dan input.
​Text Primary / Secondary: Gelap netral untuk judul & nominal utama; abu-abu sedang untuk label, tanggal, dan catatan.
​Semantic Status:
​Pemasukan / Positif: Hijau/Teal lembut.
​Pengeluaran / Negatif: Oranye-Merah lembut.
​Peringatan Dini (80%): Amber.
​Peringatan Kritis (95–100%+ / sisa hari masih panjang): Merah.
​3. Tipografi & Hierarki
​Nominal Input Besar: Tampil menonjol di atas form (contoh pola Rp ...).
​Daftar Transaksi: Baris ringkas 2 tingkat — kiri: ikon kategori + judul & tanggal; kanan: nominal (+ / - / Transfer).
​Angka Keuangan: Selalu gunakan tabular lining figures agar titik/koma ribuan rata vertikal.
​4. Navigasi & Struktur Layar v1
​Bottom Navigation Bar (5 slot):
​1. Beranda (ringkasan saldo, strip dompet, banner peringatan dini, transaksi terakhir)
​2. Riwayat / Jadwal (filter kategori, bulan, dompet, tipe transaksi)
​3. + (aksi cepat input transaksi di tengah)
​4. Laporan (pie chart pemasukan/pengeluaran, progres budget, ekspor CSV/JSON)
​5. Dompet & Pengaturan (Bank, E-Wallet, Tunai, Tabungan, tanggal pemasukan berikutnya)
​5. Adaptasi Komponen Khusus KeuanganKu v1
​Halaman Beranda:
​Header biru: total saldo aktif, ringkasan Pemasukan & Pengeluaran, serta Banner Peringatan Dini (muncul saat mendekati budget + pemasukan, menaikkan level jika sisa hari ke pemasukan berikutnya masih panjang).
​Strip Multi-Dompet: kartu/chip ringkas untuk Bank, E-Wallet, Tunai, dan Tabungan.
​Anggaran Pengeluaran & Transaksi Terakhir (dengan tautan Lihat semua).
​Halaman Input Transaksi:
​Segmented tab di atas: Pemasukan | Pengeluaran | Transfer.
​Saat Pemasukan: tampilkan baris Potong ke Tabungan (%) yang bisa diubah atau dimatikan (opt-out) sebelum simpan, plus tombol kecil Rekomendasi Lokal (dengan fallback Copy Prompt).
​Saat Transfer: pilih Dari Dompet dan Ke Dompet (tidak dihitung sebagai pengeluaran).
​Halaman Laporan:
​Toggle periode/bulan + pie chart kategori + daftar transaksi terfilter + tombol Ekspor CSV & Backup/Restore JSON.
​6. Tech Stack & Seed Data Singkat (Guardrail Teknis)
​Stack: Kotlin, Jetpack Compose (Material 3), Room (SQLite), MVVM (ViewModel + StateFlow), Storage Access Framework (SAF) untuk ekspor CSV / backup JSON.
​Seed Data Awal:
​Dompet: Tunai, Bank, E-Wallet, Tabungan.
​Kategori Pemasukan: Gaji, Uang Saku, Bonus, Lainnya.
​Kategori Pengeluaran: Makan & Minum, Transportasi, Belanja, Hiburan, Tagihan, Lainnya.
​7. Larangan Visual (Guardrail)
​Jangan menambah fitur/layar di luar PRD v1 (tidak ada login, cloud sync, baca SMS otomatis, atau notifikasi latar belakang wajib).