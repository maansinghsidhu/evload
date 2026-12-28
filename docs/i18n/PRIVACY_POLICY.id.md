# Kebijakan Privasi — EVLoad

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**URL Kebijakan yang Diinangi:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#evload

## 1. Survei Kelistrikan Berbasis Lokal
EVLoad beroperasi secara offline secara default. Survei panel listrik, pengukuran jalur kabel, dan estimasi bid Anda disimpan secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Tidak diperlukan masuk akun untuk menghitung beban NEC 220.82, menentukan ukuran konduktor, atau mengekspor ringkasan teks/CSV.

## 2. Izin Kamera &amp; Analisis Panel AI (Opsional)
EVLoad meminta `android.permission.CAMERA` semata-mata agar Anda dapat mengambil foto direktori panel pemutus atau tagihan permintaan utilitas di dalam HUD CameraX. Foto hanya diproses saat Anda memicu pemindaian. Ketika analisis AI Pro dipanggil secara online, gambar yang dipilih dikirim langsung ke Google Firebase AI Logic (`gemini-2.5-flash`) untuk mengekstrak peringkat pemutus dan beban; EVLoad tidak menjual atau membagikan gambar dengan pengiklan pihak ketiga.

## 3. Masuk Google Opsional &amp; Sinkronisasi Cloud
Jika Anda secara opsional masuk dengan Google di Pengaturan untuk menyinkronkan survei di seluruh perangkat, autentikasi ditangani oleh Google Credential Manager dan Firebase Authentication (`evload-3fokw`), dan survei yang disinkronkan disimpan dalam catatan Cloud Firestore pribadi yang terisolasi penyewa (`evload`). Anda dapat keluar atau menghapus survei kapan saja.

## 4. Google Play Billing
Langganan dalam aplikasi dan pembelian seumur hidup diproses secara eksklusif oleh Google Play Billing. EVLoad tidak pernah mengumpulkan atau menyimpan nomor kartu pembayaran.

## 5. Kontak
Untuk pertanyaan privasi atau permintaan penghapusan data, hubungi `maanindersinghsidhu@gmail.com`.