# Changelog

## v0.3.0 (2026-12-18)
- **CatalogSource Matang (`core/catalog/`):**
  - `CatalogConfig.kt` — kebijakan kualitas per jaringan (Wi-Fi vs Seluler), *addon* lossless modular, timeout, dan flag retry IPv4.
  - `CatalogResult.kt` — model hasil terstruktur (`Success` / `Failure` dengan alasan error `NETWORK`, `RATE_LIMITED`, `GEO_BLOCKED`, `EXPIRED_STREAM`, `NO_ADDON_MATCH`).
  - `HttpTransport.kt` — *seam* HTTP murni lintas platform + `InnerTubeCatalogSource.kt` (`WEB_REMIX` payload builder, parser aman, dan deteksi kedaluwarsa link stream).
  - `AddonCatalogSource.kt` — manajer plugin sumber FLAC/ALAC eksternal dengan `healthCheck()` mandiri.
  - `LocalCatalogSource.kt` — indeks file audio lokal offline (`FLAC`, `MP3`, `M4A`, `OPUS`, `WAV`) dengan pencarian instan.
  - `CompositeCatalogSource.kt` — orkestrator *deep module* dengan LRU cache, cek TTL link stream, deduplikasi `title + artist`, *fallback cascade* (Addon Lossless -> InnerTube -> IPv4 retry -> Lokal), dan log diagnostik (`CatalogDiagnostics`).
- **Build APK Otomatis di GitHub Actions (`.github/workflows/build-apk.yml`):**
  - Membangun APK **Android Phone/Tablet** dan **Android TV** menggunakan JDK 17 + Gradle 8.10.2.
  - Mengunggah artefak `.apk` dan otomatis melampirkannya ke GitHub Releases saat push tag `v*`.
- Menambahkan `android-tv/src/main/AndroidManifest.xml` (Leanback + non-touchscreen) agar build `:android-tv:assembleDebug` siap jalan.
- Menambahkan `AndroidHttpTransport.kt` berbasis `HttpURLConnection` (zero bloat) dan integrasi tab **Cari / Katalog** + sheet diagnostik `PopupSheet` di `android-phone/`.

## v0.2.0 (2026-12-18)
- Sistem tema penuh Terang, Gelap Graphite, dan OLED Hitam Pekat, dual gaya `Glass` & `Classic`, engine pop-up Zoom-Out (`PopupSheetHost` + `HarmonicSheetSurface`), dan **Harmonic Replay**.

## v0.1.0 (2026-12-18)
- Inisialisasi repositori lintas platform **Harmonic-Bars** dan aset ikon **Harmonic Bars**.
