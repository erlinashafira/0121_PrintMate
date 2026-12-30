# PrintMate

> **Aplikasi Manajemen Pesanan Percetakan Merchandise**

PrintMate membantu vendor percetakan merchandise (misalnya stiker, pin, gantungan, dan art print) mencatat pesanan pelanggan secara digital. Aplikasi dibangun dengan **Kotlin Jetpack Compose** dan terhubung ke **REST API** dengan database **MySQL**

## Status Fitur

- Autentikasi: Selesai
- Kategori: Selesai (untukk Model, API Service, Repository, ViewModel, dan Screen)
- Bahan Baku: Selesai
- Produk: Selesaii
- Pelanggan:Selesai
- Pesanan: Selesai
## Progress Mingguan

#### Minggu 1
- Penyusunan SRS (Software Requirement Specification)
- Membuat repository, push README

#### Minggu 2 (26 november 2026)
- Inisialisasi project Android Studio
- Penambahan dependensi dan izin akses
- Pembuatan SessionManager untuk penyimpanan token sesi
- Pembuatan kerangka navigasi awal dengan Navigation Compose

#### Minggu 3 (2 Desember 2026)
- Menambahkan izin internet dan konfigurasi
- Melengkapi SessionManager untuk pengelolaan sesi access token dann refresh token
- Membuat model request/response JSON dan interfacee
- Mengimplementasikan AuthInterceptor, TokenAuthenticator, dan RetrofitClient

#### Minggu 4 (12 Desember 2026)
- Menambahkan dependensi Material Icons Extended
- Mengimplementasikan modul Kategori pada Android Model, ApiService, KategoriRepository, KategoriViewModel, serta halaman daftar dan form KategoriScreen

#### Minggu 5 (16 Desember 2026)
- Menyempurnakan konfigurasi JWT client dan mengimplementasikan tampilan LoginScreen, RegisterScreen, serta HomeScreen
- Menyempurnakan validasi input dan form ubah pada modul Kategori
- Mengimplementasikan modul Bahan Baku
- Mengimplementasikan modul Produk
- Menghubungkan navigasi modul Autentikasi, Kategori, Bahan Baku, dan Produk pada `Screen` dan `PrintMateNavGraph`

#### Minggu 6 (23-29 Desember 2026)
- Mengimplementasikan modul CRUD Pelanggan
- Mengimplementasikan modul Pesanan dan detail pesanan
- Mengintegrasikan API dan navigasi modul Pelanggan serta Pesanan
- Penyesuaian validasi produk, pelanggan, dan relasi penghapusan pada backend
- Penambahan endpoint pembaruan pesanan
- Uji coba alur aplikasi di emulator/perangkat dan perapian riwayat commit
