# Harmonic-Bars

Pemutar musik lintas platform (**Android Phone/Tablet, iOS, Android TV / Google TV, dan Windows**) dengan dukungan **Tema Terang, Gelap Graphite, dan OLED Hitam Pekat**, dual gaya pemutar (**Glass** & **Classic**), pop-up **Zoom-Out**, serta statistik **Harmonic Replay**.

## Status Rilis
- **Versi:** `v0.2.0`
- **Repositori:** `https://github.com/vipercellid-arch/Harmonic-Bars`

## Sorotan v0.2.0
- **Dual Gaya UI:** `Glass` (permukaan kaca buram + pantulan tipis) dan `Classic` (datar solid kontras tinggi).
- **Tema Adaptif:** Ikuti Sistem, Terang (`#F6F5F2`), Gelap Graphite (`#111214`), dan OLED Hitam Pekat (`#0A0A0C`) dengan aksen Studio Amber (`#D4A359` gelap / `#A67527` terang).
- **PopupSheet Zoom-Out:** Latar mengecil halus (`1.0f → 0.94f`), *stacking* bertingkat, *drag-to-dismiss*, dan adaptif HP/Tablet.
- **Harmonic Replay:** Perhitungan lokal (*play* valid >= 30 dtk atau >= 50% durasi), filter `7 Hari`, `Bulan Ini`, `Tahun Ini`, dan `Sepanjang Waktu`, *streak* harian, jam aktif puncak, serta *Shareable Replay Card*.

## Struktur Modul
- `core/` — Token tema/animasi, model, *interface* audio/katalog/lirik, `LrcParser`, `ReplayEngine`
- `android-phone/` — `HarmonicTheme`, `PopupSheetHost`, `HarmonicSheetSurface`, `PlayerScreen`, `ReplayScreen`, `AppearanceSettingsSheet`
- `android-tv/` — Shell 10-foot OLED dengan `focusRestorer()` dan D-pad ring `#D4A359`
- `windows-desktop/` — Shell Compose Desktop dengan toggle Tema/Gaya & tampilan Replay
- `ios-app/` — Shell SwiftUI dengan palet Terang/Gelap & kartu Replay
- `assets/brand/` — Aset ikon resmi **Harmonic Bars** (`SVG`, `PNG`, `.ico`)
