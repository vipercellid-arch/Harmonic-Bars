<div align="center">

<img src="assets/brand/harmonic-bars-banner.png" alt="Harmonic Bars Banner" width="100%" />

<br />
<br />

<img src="assets/brand/harmonic-bars-192.png" alt="Harmonic Bars Icon" width="84" height="84" />

# Harmonic Bars

Pemutar musik lintas platform yang tenang, cepat, dan bebas *paywall* untuk **Android Phone/Tablet**, **Android TV / Google TV**, **Windows Desktop**, dan **iOS**.

![Version](https://img.shields.io/badge/version-V0.3.1-D4A359?style=for-the-badge&labelColor=151413)
![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20TV%20%7C%20Windows%20%7C%20iOS-F2EFE9?style=for-the-badge&labelColor=191B1F)
![Architecture](https://img.shields.io/badge/arch-Deep%20Module%20Core-9CA3AF?style=for-the-badge&labelColor=191B1F)
![Build](https://img.shields.io/github/actions/workflow/status/vipercellid-arch/Harmonic-Bars/build-apk.yml?style=for-the-badge&label=APK%20Build&labelColor=151413&color=4ADE80)

</div>

## Mengapa Harmonic Bars

Harmonic Bars mengambil kekuatan fungsional terbaik dari ekosistem pemutar musik *open-source* modern (**BitChord** dan **Mochy Music**) lalu membungkusnya dalam bahasa visual perangkat audio studio: *graphite* tenang, **Studio Amber** tunggal sebagai aksen, **nol** gradien ungu-biru berlebihan, dan **nol** iklan atau dinding langganan.

## Platform & Status Rilis

| Platform | Target Teknologi | Pengalaman Utama | Status |
| --- | --- | --- | --- |
| **Android (Phone & Tablet)** | Kotlin + Jetpack Compose | OLED `#0A0A0C`, *floating pill*, dual gaya `Glass`/`Classic`, `PopupSheet` *zoom-out* | Build APK otomatis |
| **Android TV / Google TV** | Compose Foundation 10-foot | *Overscan* 48 dp, `focusRestorer()`, fokus D-pad Studio Amber `#D4A359`, ringan GPU | Build APK otomatis |
| **Windows Desktop** | Compose Desktop (JVM) | *Sidebar* + *now playing bar*, toggle Terang/Gelap & `Glass`/`Classic`, *seam* SMTC | Scaffold v0.2.0+ |
| **iOS** | SwiftUI shell + KMP core | Tema Terang/Gelap adaptif, *seam* `AVAudioEngine` & kartu Replay | Scaffold v0.2.0+ |

## Fitur Utama

### 1. Dual Gaya Pemutar: `Glass` & `Classic`
- **Glass (inspirasi BitChord):** Latar warna lembut dari konteks pemutar, panel kaca transparan tipis (*top sheen* + *hairline border* 1 dp), otomatis turun ke solid bersih di mode Hemat GPU / TV.
- **Classic (inspirasi Mochy):** Kontras datar solid tanpa blur berat, responsif dan hemat daya di semua perangkat.

### 2. Sistem Tema Terang, Gelap Graphite & OLED
| Token | Terang | Gelap Graphite | OLED Hitam Pekat |
| --- | --- | --- | --- |
| Kanvas utama | `#F6F5F2` | `#111214` | `#0A0A0C` |
| Surface panel | `#FFFFFF` | `#191B1F` | `#141416` |
| Surface aktif | `#ECEAE4` | `#22252A` | `#1E2024` |
| Teks utama | `#141413` | `#F2EFE9` | `#F2EFE9` |
| Aksen tunggal | `#A67527` | `#D4A359` | `#D4A359` |

### 3. Pop-Up *Zoom-Out* Native (`PopupSheetHost`)
Semua menu dan panel memakai satu *engine* native — latar belakang aplikasi mengecil halus (`1.0f → 0.94f`) dan sudut atas membulat, mendukung *stack* bertingkat (*receding stack*), *drag-to-dismiss* dengan garis *grabber* melengkung, serta tombol perbesar layar penuh.

### 4. `CatalogSource` Matang (`core/catalog/`)
Arsitektur *deep module* menyembunyikan seluruh kerumitan pencarian dan resolusi stream di balik satu *interface* `CatalogSource`:

```text
resolveStream(trackId, tier)
  ├─ 1. LocalCatalogSource      (file offline langsung jalan, hemat kuota)
  ├─ 2. Stream Cache (TTL)      (mencegah link kadaluarsa dipakai ulang)
  ├─ 3. AddonCatalogSource      (plugin FLAC / ALAC eksternal + healthCheck)
  └─ 4. InnerTubeCatalogSource  (WEB_REMIX + sticky retry IPv4 otomatis)
```

Dilengkapi **LRU search cache**, **deduplikasi** `title + artist`, kebijakan kualitas **Wi-Fi vs Seluler**, serta **`CatalogDiagnostics`** untuk pelacakan error terstruktur.

### 5. Harmonic Replay (Privacy-First)
Dihitung 100% secara lokal di perangkat (menghitung putar valid saat >= 30 detik atau >= 50% durasi):
- Filter periode **7 Hari**, **Bulan Ini**, **Tahun Ini**, dan **Semua**.
- Total menit mendengar, jumlah putar valid, *streak* harian terpanjang, dan jam paling aktif.
- **Top 10 Lagu**, **Top 5 Artis**, **Top 5 Album**, dan **Kartu Bagikan** bergaya Harmonic Bars.

## Struktur Monorepo

```text
Harmonic-Bars/
├── core/                  # Model, DesignTokens, Contracts, LrcParser, ReplayEngine, catalog/
├── android-phone/         # Jetpack Compose UI, PopupSheetHost, PlayerScreen, ReplayScreen
├── android-tv/            # Leanback / Google TV 10-foot UI dengan focusRestorer()
├── windows-desktop/       # Compose Desktop JVM shell
├── ios-app/               # SwiftUI shell & IosAudioAdapter
├── assets/brand/          # Banner, SVG master/mono, PNG 1024/512/192, Windows .ico
└── .github/workflows/     # Build APK cepat otomatis (Phone & TV) + Release tag
```

## Unduh APK & Build

Unduh APK terbaru dari halaman **Releases** atau tab **Actions** (nama workflow mengikuti versi, misalnya **`V0.3.1`**):
- `Harmonic-Bars-Phone-V0.3.1.apk`
- `Harmonic-Bars-TV-V0.3.1.apk`

### Build Lokal (Gradle)
```bash
gradle :android-phone:assembleDebug :android-tv:assembleDebug --parallel --build-cache
```

## Roadmap
- [x] **V0.1.0** — Fondasi monorepo, ikon Harmonic Bars, dan *interface* `core/`
- [x] **V0.2.0** — Tema Terang/Gelap/OLED, dual gaya `Glass`/`Classic`, pop-up *zoom-out*, dan **Harmonic Replay**
- [x] **V0.3.1** — **CatalogSource** matang, perbaikan build & caching CI cepat, nama Action per versi, dan README estetik
- [ ] **V0.4.0** — Adapter `AudioEngine` (`Media3` Android + `libmpv`/`vlcj` Windows) & `LyricsEngine` multi-provider
- [ ] **V1.0.0** — Unduhan offline + editor metadata, impor Spotify/YouTube, Android TV & Windows stabil, beta iOS TestFlight

## Kredit & Lisensi

Inspirasi fitur dan pendekatan teknis berasal dari ekosistem *open-source* **BitChord** (`kushagrasinghx/BitChord`) dan **Mochy Music** (`realidkroo/Mochy-Music`). Harmonic Bars adalah proyek independen dan tidak berafiliasi dengan Google, YouTube, Apple, atau Spotify.
