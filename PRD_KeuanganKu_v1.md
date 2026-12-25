PRD — KeuanganKu (v1)
​1. Ringkasan & Prinsip
​Nama Produk (sementara): KeuanganKu
​Tujuan: Aplikasi pencatat keuangan Android yang mendukung multi-dompet, transfer antar dompet, anggaran bulanan, peringatan dini pengeluaran, tabungan otomatis dari pemasukan, serta ekspor/backup lokal.
​Prinsip Utama:
​100% lokal / offline-first tanpa login, akun, atau backend.
​Fokus v1: Cukup lengkap untuk dipakai harian dan diuji di Antigravity Android tanpa membengkak.
​2. Pengguna & Skenario Pakai
​Pengguna individu yang mengelola uang di beberapa dompet (Bank, E-Wallet, Tunai) dan ingin menjaga agar pengeluaran tidak habis sebelum jadwal pemasukan berikutnya.
​3. Fitur v1
​1. Multi-Dompet: Kelola dompet (Bank, E-Wallet, Tunai, plus dompet/pos khusus Tabungan). Saldo dihitung dari saldo awal + riwayat transaksi.
​2. Pencatatan Transaksi: Mendukung Income, Expense, dan Transfer antar dompet (transfer tidak dihitung sebagai pengeluaran).
​3. Kategori & Filter: Kategori pemasukan/pengeluaran yang dapat dikustomisasi; filter riwayat berdasarkan dompet, tipe, kategori, dan rentang tanggal.
​4. Budget Bulanan: Batas anggaran per kategori/periode bulanan dengan indikator progres.
​5. Tabungan Otomatis dari Pemasukan: Saat input Income, aplikasi menyarankan/memotong persentase ke pos/dompet Tabungan sesuai input pengguna; pengguna dapat mengubah atau membatalkan pemotongan sebelum menyimpan.
​6. Rekomendasi Persentase Tabungan: Prioritas perhitungan/heuristik lokal ringan di perangkat berdasarkan budget dan pemasukan; jika berat/tidak tersedia, sediakan tombol Copy Prompt untuk ditempel ke AI eksternal.
​7. Peringatan Dini Pengeluaran: Banner/indikator di dalam aplikasi (tanpa notifikasi latar belakang wajib di v1) saat pengeluaran mendekati batas budget + pemasukan, dengan eskalasi level jika sisa hari menuju tanggal pemasukan berikutnya masih panjang.
​8. Ekspor & Backup Lokal: Ekspor transaksi ke CSV dan backup/restore data ke JSON lokal.
​4. Aturan Bisnis Inti
​Transfer vs Pengeluaran: Transfer memindahkan saldo antar dompet tanpa menambah total pengeluaran kategori.
​Kontrol Tabungan: Pemotongan otomatis bersifat opt-out / editable sebelum commit transaksi.
​Ambang Peringatan (awal): Pengguna dapat mengatur tanggal pemasukan berikutnya; ambang batas (mis. 80% kuning, 95–100%+ merah) diperhitungkan bersama sisa hari menuju pemasukan berikutnya.
​Fallback AI: Heuristik lokal selalu menjadi jalur utama di v1; copy prompt dipakai sebagai fallback ringan.
​5. Skema Data Lokal (Konseptual)
​accounts: id, name, type (cash | bank | ewallet | savings), initial_balance
​categories: id, name, type (income | expense)
​transactions: id, type (income | expense | transfer), amount, from_account_id, to_account_id, category_id, note, timestamp
​budgets: id, category_id, monthly_limit, month_key
​settings: next_income_date, default_savings_pct, warn_threshold_pct
​6. Out of Scope (v2)
​Baca otomatis notifikasi SMS/aplikasi transaksi.
​Transaksi berulang / penagihan otomatis latar belakang.
​Sinkronisasi cloud, multi-perangkat, dan autentikasi akun.
​7. Metrik Sukses v1
​Pengguna dapat membuat dompet, mencatat Income (dengan opsi potong tabungan), Expense, dan Transfer, lalu saldo semua dompet tetap konsisten.
​Banner peringatan muncul sesuai ambang budget + pemasukan dan sisa hari ke pemasukan berikutnya.
​File CSV hasil ekspor dan JSON hasil backup dapat dipulihkan tanpa kehilangan transaksi inti.