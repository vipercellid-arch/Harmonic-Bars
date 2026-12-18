# Changelog

## V0.3.1 (2026-12-18)
- **Perbaikan Build APK GitHub Actions:**
  - Menambahkan `import androidx.compose.runtime.mutableStateOf` yang hilang di `PopupSheetHost.kt`.
  - Memperbaiki literal `Regex` di `InnerTubeCatalogSource.kt`, `AddonCatalogSource.kt`, dan `LrcParser.kt` agar aman di Kotlin 2.1.
  - Menambahkan pengecekan ketersediaan Android SDK 35 dan menonaktifkan *configuration-cache* yang tidak stabil pada AGP.
- **Performa Build Cepat & Penamaan Action Bersih:**
  - Mengaktifkan `org.gradle.parallel=true`, `org.gradle.caching=true`, `--build-cache`, dan `concurrency.cancel-in-progress: true`.
  - Menghapus duplikasi workflow `ci.yml` sehingga build hanya berjalan sekali per push.
  - Menetapkan nama workflow & run-name GitHub Actions langsung ke nomor versi (**`V0.3.1`**).
- **README Estetik & Banner Resmi:** Menambahkan banner `assets/brand/harmonic-bars-banner.png`, ikon aplikasi, *badges*, tabel token desain, diagram *pipeline* `CatalogSource`, dan panduan build lengkap.

## v0.3.0 (2026-12-18)
- Implementasi modul `core/catalog/` (`CatalogConfig`, `CatalogResult`, `HttpTransport`, `InnerTubeCatalogSource`, `AddonCatalogSource`, `LocalCatalogSource`, `CompositeCatalogSource`) & `AndroidHttpTransport.kt`.
- Penambahan `android-tv/src/main/AndroidManifest.xml` dan workflow build APK awal.

## v0.2.0 (2026-12-18)
- Sistem tema penuh Terang/Gelap/OLED, dual gaya `Glass` & `Classic`, pop-up *zoom-out* (`PopupSheetHost` + `HarmonicSheetSurface`), dan **Harmonic Replay**.

## v0.1.0 (2026-12-18)
- Inisialisasi monorepo **Harmonic-Bars** dan aset merek **Harmonic Bars**.
