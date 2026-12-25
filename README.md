# KeuanganKu (v1)

Aplikasi pencatat keuangan pribadi untuk Android yang **100% lokal (*offline-first*)** tanpa login, akun, atau backend. Dibangun dengan Kotlin, Jetpack Compose (Material 3), dan Room.

---

## Fitur Utama (v1)

- **Multi-Dompet:** Kelola dompet `Tunai`, `Bank`, `E-Wallet`, dan `Tabungan`. Saldo dihitung otomatis dari saldo awal + riwayat transaksi.
- **Pencatatan Transaksi:** Mendukung **Pemasukan**, **Pengeluaran**, dan **Transfer** antar dompet (transfer tidak dihitung sebagai pengeluaran).
- **Tabungan Otomatis:** Saat mencatat pemasukan, aplikasi menyarankan pemotongan persentase ke dompet `Tabungan` (dapat diubah atau dimatikan sebelum simpan), dilengkapi **Rekomendasi Lokal** dan tombol **Copy Prompt** untuk AI eksternal.
- **Peringatan Dini Pengeluaran:** Banner di halaman Beranda saat pengeluaran mendekati batas `budget + pemasukan`, dengan eskalasi level (Amber `80%` → Merah `95%+` atau lebih cepat jika sisa hari menuju pemasukan berikutnya masih panjang).
- **Kategori & Filter Riwayat:** Kategori pemasukan/pengeluaran kustom serta filter riwayat berdasarkan bulan, tipe, dompet, dan kategori.
- **Laporan & Anggaran Bulanan:** *Pie chart* pemasukan/pengeluaran per kategori dan progres batas anggaran bulanan per kategori.
- **Ekspor & Backup Lokal:** Ekspor transaksi ke **CSV** serta backup/restore seluruh data ke **JSON** melalui Storage Access Framework (SAF) bawaan Android.

---

## Tech Stack

- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3, *light-first* dengan *tabular numerals*)
- **Database Lokal:** Room (SQLite)
- **Arsitektur:** MVVM (`ViewModel` + `StateFlow`)
- **Ekspor / Backup:** Android Storage Access Framework (SAF)

---

## Download & Instalasi (Android)

1. Unduh file APK langsung dari repositori ini: [`release/KeuanganKu-v1.apk`](release/KeuanganKu-v1.apk)
2. Buka file `.apk` di perangkat Android Anda, izinkan pemasangan dari sumber tidak dikenal (*Install unknown apps*) jika diminta, lalu ketuk **Instal**.

---

## Build dari Source

Pastikan Android SDK terpasang dan `local.properties` menunjuk ke lokasi SDK Anda (`sdk.dir=...`).

```bash
# Jalankan unit test dan build APK debug
gradle test assembleDebug --no-daemon

# Build APK release (R8 minify)
gradle assembleRelease --no-daemon
```

---

## Struktur Singkat

```text
app/src/main/java/com/keuanganku/
├── MainActivity.kt              # Host Compose + 5-slot Bottom Navigation & SAF
├── data/
│   ├── Entities.kt              # Room entities (Account, Category, Transaction, Budget, Settings)
│   ├── Dao.kt                   # Query Flow & transaksi atomik
│   ├── AppDatabase.kt           # Konfigurasi Room & seed data awal
│   └── BackupManager.kt         # Ekspor CSV & backup/restore JSON
├── domain/
│   └── FinanceLogic.kt          # Kalkulasi saldo, tabungan, peringatan dini, rekomendasi lokal
└── ui/
    ├── Theme.kt & Components.kt # Token warna DESIGN.md & komponen flat-surface
    ├── MainViewModel.kt         # StateFlow & aksi CRUD
    ├── HomeScreen.kt            # Beranda
    ├── HistoryScreen.kt         # Riwayat & filter
    ├── AddTransactionScreen.kt  # Input Pemasukan / Pengeluaran / Transfer
    ├── ReportScreen.kt          # Laporan, pie chart, budget, & ekspor/backup
    └── WalletsSettingsScreen.kt # Kelola dompet, kategori, & pengaturan
```