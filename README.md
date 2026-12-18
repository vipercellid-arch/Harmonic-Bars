# Harmonic-Bars

Pemutar musik lintas platform (**Android Phone/Tablet, iOS, Android TV / Google TV, dan Windows**) dengan antarmuka tenang berbasis *anodized graphite* / OLED (`#0A0A0C` / `#111214`), ikon **Harmonic Bars**, dan arsitektur *deep module* di atas Kotlin Multiplatform.

## Status Rilis
- **Versi:** `v0.1.0` (Fondasi monorepo, token desain, *interface/seam* inti, dan kerangka aplikasi lintas platform)
- **Repositori:** `https://github.com/vipercellid-arch/Harmonic-Bars`

## Struktur Modul
- `core/` — Modul inti KMP (`AudioEngine`, `CatalogSource`, `LyricsEngine`, `LibraryStore`, `SessionSync`, `DesignTokens`, `LrcParser`)
- `android-phone/` — Shell HP & Tablet (Jetpack Compose, OLED UI, *floating pill* & *navigation rail*, `PopupSheet`)
- `android-tv/` — Shell 10-foot Android TV / Google TV (`LazyRow`, `focusRestorer`, *overscan* 48 dp, fokus D-pad Studio Amber `#D4A359`)
- `windows-desktop/` — Shell Desktop Windows (Compose Desktop JVM, *sidebar* + *now playing bar*, *seam* SMTC/libmpv)
- `ios-app/` — Shell SwiftUI iOS (`HarmonicBarsApp.swift`, `ContentView.swift`, `IosAudioAdapter.swift`)
- `assets/brand/` — Master SVG & raster ikon **Harmonic Bars** (`1024px`, `512px`, `192px`, `.ico`)
- `.github/workflows/ci.yml` — Guardrail otomatis CI (audit leksikal Kotlin & validasi struktur paket)

## Sistem Desain (Harmonic Bars)
| Token | Hex | Peran |
| --- | --- | --- |
| OLED Base | `#0A0A0C` | Kanvas utama (Android Phone/TV hemat daya) |
| Graphite Canvas | `#111214` | Latar jendela Windows & iOS |
| Charcoal Surface | `#151413` | Latar ikon utama |
| Slate Step 1 | `#191B1F` | Panel / kartu / sidebar |
| Slate Step 2 | `#22252A` | Baris aktif / elevasi permukaan |
| Warm Ivory | `#F2EFE9` | Teks utama & bilah ikon primer |
| Muted Ash | `#9CA3AF` | Teks sekunder & metadata |
| Studio Amber | `#D4A359` | Aksen tunggal (fokus aktif, bilah fokal, D-pad ring TV) |
