# P11 - Lokasi Saya (Titik Pengambilan Buku)

Alzena Azalia - 0102523012 - Pemrograman Bergerak

## Package
`com.alzena.p11` (minSdk 24, compileSdk 35)

## Dependency utama
- Jetpack Compose (BOM 2024.12.01), Material 3
- Navigation Compose 2.8.5
- Lifecycle runtime/viewmodel compose 2.8.7
- Google Play services Location 21.3.0
- AGP 8.7.3, Kotlin 2.0.21, Gradle 8.10.2, JDK 17

## Cara menjalankan
1. Buka folder ini di Android Studio, tunggu Gradle Sync.
2. Gunakan emulator dengan image **Google Play**.
3. Atur lokasi dummy di Extended Controls > Location.
4. Run konfigurasi `app`.
5. Masuk dengan nama apa saja, pilih buku, tekan **Lihat Lokasi Saya**.

## Skenario uji
| No | Skenario | Langkah | Hasil yang diharapkan |
|----|----------|---------|-----------------------|
| 1 | Grant | Tekan tombol, pilih izinkan | Loading, lalu latitude/longitude |
| 2 | Deny | Hapus data aplikasi, tekan tombol, pilih tolak | Pesan izin ditolak, tidak crash |
| 3 | Lokasi mati | Izinkan, matikan Location di perangkat, tekan tombol | Pesan lokasi tidak tersedia |
| 4 | Izin berubah | Cabut izin di Pengaturan, buka aplikasi lagi | Koordinat hilang, status idle |

## Privasi
Hanya `ACCESS_COARSE_LOCATION`. Tidak ada background location, log koordinat, atau pengiriman ke server.
