# Changelog

## v0.2.0 (2026-12-18)
- Sistem tema penuh **Terang (Light)**, **Gelap (Graphite)**, dan **OLED Hitam Pekat** di `core/DesignTokens.kt`.
- Dual gaya pemutar tanpa restart: **Glass** (inspirasi BitChord) dan **Classic** (inspirasi Mochy).
- Sistem pop-up native **Zoom-Out Backdrop** (`PopupSheetHost.kt` + `HarmonicSheetSurface.kt`) dengan *receding stack*, *drag-to-dismiss*, *grabber bar* melengkung, serta adaptasi otomatis HP (`24 dp`) dan tablet (`28 dp`).
- Fitur **Harmonic Replay** (`core/ReplayModels.kt`, `core/ReplayEngine.kt`, `ReplayScreen.kt`) dengan filter periode (`7 Hari`, `Bulan Ini`, `Tahun Ini`, `Sepanjang Waktu`), total menit, *streak*, jam paling aktif, Top Lagu/Artis/Album, dan **Shareable Replay Card**.
- Sheet **Tampilan & Animasi** (`AppearanceSettingsSheet.kt`) untuk mengganti tema, mode OLED, gaya pemutar, dan saklar hemat GPU (*Reduce Blur*).
- Sinkronisasi token warna dan *preview* UI pada `android-tv/`, `windows-desktop/`, dan `ios-app/`.

## v0.1.0 (2026-12-18)
- Inisialisasi repositori lintas platform **Harmonic-Bars**.
- Penambahan aset merek **Harmonic Bars** (`SVG`, `SVG mono`, `PNG`, `.ico`).
- Definisi *deep-module* KMP di `core/` (`DesignTokens`, `Models`, `Contracts`, `LrcParser`).
